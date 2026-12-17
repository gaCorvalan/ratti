#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

ONLY=""
SKIP_SCREENS=0
while [[ $# -gt 0 ]]; do
  case "$1" in
    --skip-screens)
      SKIP_SCREENS=1
      shift
      ;;
    --only)
      if [[ $# -lt 2 ]]; then
        echo "Falta el valor de --only. Usá tests, lint, build o screens." >&2
        exit 1
      fi
      ONLY="$2"
      shift 2
      ;;
    --only=*)
      ONLY="${1#--only=}"
      shift
      ;;
    *)
      echo "Flag desconocida: $1. Usá --skip-screens o --only tests|lint|build|screens." >&2
      exit 1
      ;;
  esac
done

case "$ONLY" in
  ""|tests|lint|build|screens) ;;
  *)
    echo "--only acepta tests, lint, build o screens. Recibí: $ONLY" >&2
    exit 1
    ;;
esac

if [[ -n "$ONLY" && "$SKIP_SCREENS" -eq 1 && "$ONLY" == "screens" ]]; then
  echo "--only screens y --skip-screens no van juntos. Dejá uno solo." >&2
  exit 1
fi

r_jdk="SKIP"
r_planilla="SKIP"
r_tests="SKIP"
r_lint="SKIP"
r_build="SKIP"
r_screens="SKIP"
t_jdk=0
t_planilla=0
t_tests=0
t_lint=0
t_build=0
t_screens=0
apk_path=""
inicio_epoch="$(date +%s)"
cerrado=0

fmt_tiempo() {
  local s="$1"
  if (( s < 60 )); then
    echo "${s}s"
  else
    echo "$((s / 60))m $((s % 60))s"
  fi
}

resumen() {
  local ahora total
  ahora="$(date +%s)"
  total="$((ahora - inicio_epoch))"
  echo
  echo "======== Resumen verify.sh ========"
  printf '%-10s %-4s  %s\n' "jdk" "$r_jdk" "$(fmt_tiempo "$t_jdk")"
  printf '%-10s %-4s  %s\n' "planilla" "$r_planilla" "$(fmt_tiempo "$t_planilla")"
  printf '%-10s %-4s  %s\n' "tests" "$r_tests" "$(fmt_tiempo "$t_tests")"
  printf '%-10s %-4s  %s\n' "lint" "$r_lint" "$(fmt_tiempo "$t_lint")"
  printf '%-10s %-4s  %s\n' "build" "$r_build" "$(fmt_tiempo "$t_build")"
  printf '%-10s %-4s  %s\n' "screens" "$r_screens" "$(fmt_tiempo "$t_screens")"
  if [[ -n "$apk_path" ]]; then
    echo "APK: $apk_path"
  fi
  if [[ "$r_screens" == "PASS" ]]; then
    echo "Capturas:"
    echo "  verify-output/inicio.png"
    echo "  verify-output/tarjeta.png"
    echo "  verify-output/tarjeta-tipo-abierto.png"
    echo "  verify-output/tarjeta-tipo-plegado.png"
    echo "  verify-output/ahorros.png"
    echo "  verify-output/ahorros-colchon.png"
    echo "  verify-output/ahorros-casa.png"
    echo "  verify-output/ahorros-dolares.png"
    echo "  verify-output/ahorros-fondo.png"
    echo "  verify-output/historial.png"
  fi
  echo "Tiempo total: $(fmt_tiempo "$total")"
}

fallar() {
  local paso="$1"
  local mensaje="$2"
  printf -v "r_${paso}" '%s' "FAIL"
  echo
  echo "FAIL ${paso}: ${mensaje}"
  resumen
  cerrado=1
  exit 1
}

trap 'if [[ "$cerrado" -eq 0 ]]; then resumen; fi' EXIT

quiere() {
  local paso="$1"
  if [[ "$paso" == "screens" && "$SKIP_SCREENS" -eq 1 ]]; then
    return 1
  fi
  if [[ -z "$ONLY" ]]; then
    return 0
  fi
  [[ "$ONLY" == "$paso" ]]
}

java_major() {
  local bin="$1"
  local line major
  line="$("$bin" -version 2>&1 | head -n 1)"
  if [[ "$line" =~ version\ \"([0-9]+) ]]; then
    major="${BASH_REMATCH[1]}"
    echo "$major"
    return 0
  fi
  return 1
}

buscar_jdk17() {
  local candidatos=() extra c
  if [[ -n "${JAVA_HOME:-}" ]]; then
    candidatos+=("$JAVA_HOME")
  fi
  for extra in /usr/lib/jvm/java-17* /usr/lib/jvm/*-17-* /opt/hostedtoolcache/Java_Temurin-Hotspot_jdk/17*; do
    [[ -d "$extra" ]] || continue
    candidatos+=("$extra")
  done
  for c in "${candidatos[@]}"; do
    [[ -x "$c/bin/java" ]] || continue
    if [[ "$(java_major "$c/bin/java" || true)" == "17" ]]; then
      echo "$c"
      return 0
    fi
  done
  return 1
}

paso_jdk() {
  local inicio home actual
  inicio="$(date +%s)"
  if home="$(buscar_jdk17)"; then
    export JAVA_HOME="$home"
    export PATH="$JAVA_HOME/bin:$PATH"
    r_jdk="PASS"
  else
    actual="$(java -version 2>&1 | head -n 1 || true)"
    t_jdk="$(( $(date +%s) - inicio ))"
    fallar jdk "No hay JDK 17. Gradle y el CI de Ratti usan Java 17. Instalalo (Temurin 17 u OpenJDK 17) y exportá JAVA_HOME a esa carpeta. Java en PATH: ${actual:-ninguno}."
  fi
  t_jdk="$(( $(date +%s) - inicio ))"
}

asegurar_gitignore() {
  local planilla="docs/planilla-estructura.md"
  if [[ ! -f .gitignore ]] || ! grep -qxF "$planilla" .gitignore; then
    printf '\n%s\n' "$planilla" >> .gitignore
  fi
}

base_main() {
  if git rev-parse --verify --quiet main >/dev/null; then
    echo main
    return 0
  fi
  if git rev-parse --verify --quiet origin/main >/dev/null; then
    echo origin/main
    return 0
  fi
  if ! git fetch --depth=1 origin main; then
    return 1
  fi
  if git rev-parse --verify --quiet origin/main >/dev/null; then
    echo origin/main
    return 0
  fi
  if git rev-parse --verify --quiet FETCH_HEAD >/dev/null; then
    echo FETCH_HEAD
    return 0
  fi
  return 1
}

planilla_en_diff() {
  local base="$1"
  local planilla="docs/planilla-estructura.md"
  local estado
  estado="$(git diff --name-status "$base" -- "$planilla")"
  if [[ "$estado" == A* || "$estado" == M* ]]; then
    return 0
  fi
  estado="$(git diff --cached --name-status "$base" -- "$planilla")"
  if [[ "$estado" == A* || "$estado" == M* ]]; then
    return 0
  fi
  return 1
}

paso_planilla() {
  local inicio base planilla="docs/planilla-estructura.md"
  inicio="$(date +%s)"
  asegurar_gitignore
  if git ls-files --error-unmatch -- "$planilla" >/dev/null 2>&1; then
    t_planilla="$(( $(date +%s) - inicio ))"
    fallar planilla "docs/planilla-estructura.md está trackeado. Tiene datos reales y no se commitea. Sacalo del índice con: git rm --cached -- docs/planilla-estructura.md. Si ya está en un commit de la rama, borralo en un commit nuevo y no lo vuelvas a agregar."
  fi
  if ! base="$(base_main)"; then
    t_planilla="$(( $(date +%s) - inicio ))"
    fallar planilla "No encuentro main para comparar. Corré git fetch origin main y después scripts/verify.sh de nuevo."
  fi
  if planilla_en_diff "$base"; then
    t_planilla="$(( $(date +%s) - inicio ))"
    fallar planilla "docs/planilla-estructura.md aparece en el diff contra ${base}. Tiene datos reales y no se commitea. Sacalo del índice con: git rm --cached -- docs/planilla-estructura.md"
  fi
  r_planilla="PASS"
  t_planilla="$(( $(date +%s) - inicio ))"
}

paso_gradle() {
  local nombre="$1"
  local arreglo="$2"
  shift 2
  local inicio
  inicio="$(date +%s)"
  if "$@"; then
    printf -v "r_${nombre}" '%s' "PASS"
  else
    printf -v "t_${nombre}" '%s' "$(( $(date +%s) - inicio ))"
    fallar "$nombre" "$arreglo"
  fi
  printf -v "t_${nombre}" '%s' "$(( $(date +%s) - inicio ))"
}

paso_jdk
paso_planilla

if quiere tests; then
  paso_gradle tests \
    "Falló ./gradlew :app:testDebugUnitTest. El test que falló está arriba. Corregilo y volvé a correr scripts/verify.sh." \
    ./gradlew :app:testDebugUnitTest
fi

if quiere lint; then
  paso_gradle lint \
    "Falló ./gradlew :app:lintDebug. Corregí el aviso nuevo. app/lint-baseline.xml solo tapa lo que ya estaba. No lo agrandes para esconder un aviso de este cambio." \
    ./gradlew :app:lintDebug
fi

if quiere build; then
  paso_gradle build \
    "Falló ./gradlew :app:assembleDebug. El error de Gradle está arriba." \
    ./gradlew :app:assembleDebug
  apk_path="${ROOT}/app/build/outputs/apk/debug/app-debug.apk"
  if [[ ! -f "$apk_path" ]]; then
    fallar build "assembleDebug terminó y no está app/build/outputs/apk/debug/app-debug.apk. Mirá la salida de Gradle."
  fi
  echo "APK: $apk_path"
fi

if quiere screens; then
  inicio_screens="$(date +%s)"
  rm -rf verify-output
  mkdir -p verify-output
  if ./gradlew :app:testDebugUnitTest -Pratti.capturas=true --tests com.gacorvalan.ratti.verify.CapturasPantallasTest; then
    faltan=()
    for nombre in inicio tarjeta tarjeta-tipo-abierto tarjeta-tipo-plegado ahorros ahorros-colchon ahorros-casa ahorros-dolares ahorros-fondo historial; do
      archivo="verify-output/${nombre}.png"
      if [[ ! -s "$archivo" ]]; then
        faltan+=("$archivo")
      fi
    done
    if [[ ${#faltan[@]} -gt 0 ]]; then
      t_screens="$(( $(date +%s) - inicio_screens ))"
      fallar screens "No quedaron estas capturas: ${faltan[*]}. Corré ./gradlew :app:testDebugUnitTest -Pratti.capturas=true --tests com.gacorvalan.ratti.verify.CapturasPantallasTest y mirá por qué el test no escribió el PNG."
    fi
    r_screens="PASS"
  else
    t_screens="$(( $(date +%s) - inicio_screens ))"
    fallar screens "Falló la captura con Roborazzi. Corré ./gradlew :app:testDebugUnitTest -Pratti.capturas=true --tests com.gacorvalan.ratti.verify.CapturasPantallasTest y corregí el test que falló. Las pantallas tienen que usar datos de ejemplo, nunca la planilla real."
  fi
  t_screens="$(( $(date +%s) - inicio_screens ))"
fi

cerrado=1
resumen
exit 0
