#!/usr/bin/env bash
# Mueve las etiquetas de estado del issue que un PR nombra en el cuerpo.
# Uso:
#   scripts/ciclo.sh --pr 35 --dry-run
#   scripts/ciclo.sh --pr 35 --dry-run --evento opened
#   scripts/ciclo.sh --self-test
set -euo pipefail

L1='1 · idea'
L2='2 · laboratorio'
L3='3 · diseño final'
L4='4 · en PR'
L5='5 · en la app'

# GitHub cierra con close/fix/resolve. Resuelve es la variante que usa este repo.
RE_MENCION='(?<![A-Za-z0-9_])(?:close[sd]?|fix(?:es|ed)?|resolve[sd]?|resuelve|resuelto):?[ \t]+#[0-9]+(?:[ \t]*,[ \t]*#[0-9]+)*'

PR=""
EVENTO=""
DRY=0
SELF=0
REPO="${REPO:-${GITHUB_REPOSITORY:-}}"

fallo() {
  echo "ciclo: $*" >&2
  exit 1
}

uso() {
  cat <<'EOF'
Uso:
  scripts/ciclo.sh --pr N [--dry-run] [--evento opened|ready_for_review|closed] [--repo owner/nombre]
  scripts/ciclo.sh --self-test

Sin --dry-run mira el estado real del PR. --evento solo simula, y solo con --dry-run.
EOF
}

tiene() {
  local buscado="$1"
  shift
  local item
  for item in "$@"; do
    [[ "$item" == "$buscado" ]] && return 0
  done
  return 1
}

# Imprime "sacar<TAB>etiqueta" y "poner<TAB>etiqueta". No toca etiquetas ajenas al ciclo.
# 5 se queda si el PR sigue abierto: un PR nuevo no saca de la app lo ya publicado.
# Si el PR se cierra sin merge y el issue ya está en la app, solo se saca «4 · en PR».
diff_etiquetas() {
  local modo="$1"
  shift
  local -a actuales=("$@")
  local etiqueta
  case "$modo" in
    en_pr)
      for etiqueta in "$L1" "$L2" "$L3"; do
        if tiene "$etiqueta" "${actuales[@]}"; then
          printf 'sacar\t%s\n' "$etiqueta"
        fi
      done
      if ! tiene "$L4" "${actuales[@]}"; then
        printf 'poner\t%s\n' "$L4"
      fi
      ;;
    en_app)
      for etiqueta in "$L1" "$L2" "$L3" "$L4"; do
        if tiene "$etiqueta" "${actuales[@]}"; then
          printf 'sacar\t%s\n' "$etiqueta"
        fi
      done
      if ! tiene "$L5" "${actuales[@]}"; then
        printf 'poner\t%s\n' "$L5"
      fi
      ;;
    diseno)
      if tiene "$L5" "${actuales[@]}"; then
        for etiqueta in "$L1" "$L2" "$L3" "$L4"; do
          if tiene "$etiqueta" "${actuales[@]}"; then
            printf 'sacar\t%s\n' "$etiqueta"
          fi
        done
      else
        for etiqueta in "$L1" "$L2" "$L4"; do
          if tiene "$etiqueta" "${actuales[@]}"; then
            printf 'sacar\t%s\n' "$etiqueta"
          fi
        done
        if ! tiene "$L3" "${actuales[@]}"; then
          printf 'poner\t%s\n' "$L3"
        fi
      fi
      ;;
    *)
      fallo "Modo desconocido: $modo"
      ;;
  esac
}

issues_del_cuerpo() {
  local cuerpo="$1"
  [[ -n "$cuerpo" ]] || return 0
  printf '%s\n' "$cuerpo" \
    | grep -oiP "$RE_MENCION" \
    | grep -oE '[0-9]+' \
    | sort -n \
    | uniq || true
}

texto_comentario() {
  local pr="$1" issue="$2" toco_log="$3" toco_mapa="$4"
  local linea_log linea_mapa
  if [[ "$toco_log" == si ]]; then
    linea_log='El PR tocó CHANGELOG.md.'
  else
    linea_log='El PR no tocó CHANGELOG.md. Cada PR lleva una línea ahí.'
  fi
  if [[ "$toco_mapa" == si ]]; then
    linea_mapa='El PR tocó ROADMAP.md.'
  else
    linea_mapa='El PR no tocó ROADMAP.md. Si cambió un paso del producto, hay que actualizarlo.'
  fi
  cat <<EOF
<!-- ciclo:pr-${pr} -->
Queda a mano, por el PR #${pr}, sacar la anotación «Pendiente en la app · #${issue}» de los frames de Figma (UX v1).

${linea_log}
${linea_mapa}
EOF
}

modo_del_pr() {
  local state="$1" merged="$2" evento="$3"
  if [[ -n "$evento" ]]; then
    case "$evento" in
      opened|ready_for_review)
        printf '%s\n' en_pr
        ;;
      closed)
        if [[ "$merged" == true ]]; then
          printf '%s\n' en_app
        else
          printf '%s\n' diseno
        fi
        ;;
      *)
        fallo "Evento desconocido: $evento. Usá opened, ready_for_review o closed."
        ;;
    esac
    return 0
  fi
  if [[ "$merged" == true || "$state" == MERGED ]]; then
    printf '%s\n' en_app
  elif [[ "$state" == CLOSED ]]; then
    printf '%s\n' diseno
  else
    printf '%s\n' en_pr
  fi
}

nombre_modo() {
  case "$1" in
    en_pr) printf '%s\n' 'en PR' ;;
    en_app) printf '%s\n' 'en la app' ;;
    diseno) printf '%s\n' 'diseño final' ;;
    *) fallo "Modo desconocido: $1" ;;
  esac
}

leer_lineas() {
  local texto="$1"
  if [[ -n "$texto" ]]; then
    mapfile -t LINEAS <<<"$texto"
  else
    LINEAS=()
  fi
}

escribir() {
  if [[ "$DRY" -eq 1 ]]; then
    fallo "dry-run intentó escribir: $*"
  fi
  "$@"
}

self_test() {
  local casos=0

  esperar_issues() {
    local esperado="$1" cuerpo="$2" got
    got="$(issues_del_cuerpo "$cuerpo" | tr '\n' ' ' | sed 's/ *$//')"
    if [[ "$got" != "$esperado" ]]; then
      fallo "parser: esperaba [${esperado}] y salió [${got}] para: ${cuerpo}"
    fi
    casos=$((casos + 1))
  }

  esperar_issues '34' 'Closes #34'
  esperar_issues '34' 'Closes #34.'
  esperar_issues '34' 'Las tarjetas se usan seguido. Closes #34.'
  esperar_issues '34' 'Fixes #34'
  esperar_issues '2' 'Fixed #2'
  esperar_issues '3' 'Fix #3'
  esperar_issues '4' 'Resolve #4'
  esperar_issues '5' 'Resolves #5'
  esperar_issues '6' 'Resolved #6'
  esperar_issues '7' 'Resuelve #7'
  esperar_issues '8' 'resuelto #8'
  esperar_issues '9' 'Closes: #9'
  esperar_issues '10 11' 'Closes #10, #11'
  esperar_issues '1 34' $'Fixes #34\nCloses #1'
  esperar_issues '14 15' 'Closes #14 y Fixes #15'
  esperar_issues '20' 'prefix Closes #20'
  esperar_issues '21' 'CLOSED #21'
  esperar_issues '' 'See #12'
  esperar_issues '' 'unclose #11'
  esperar_issues '' 'prefixclose #13'
  esperar_issues '' 'Closes:#9'
  esperar_issues '' 'Fixes the #16 bug'
  esperar_issues '' ''

  conjunto_despues() {
    local modo="$1"
    shift
    local -a actuales=("$@")
    local -a quedar=() poner=()
    local linea accion nombre actual
    declare -A quitar=()
    while IFS=$'\t' read -r accion nombre; do
      [[ -n "$accion" ]] || continue
      if [[ "$accion" == sacar ]]; then
        quitar["$nombre"]=1
      elif [[ "$accion" == poner ]]; then
        poner+=("$nombre")
      fi
    done < <(diff_etiquetas "$modo" "${actuales[@]}")
    for actual in "${actuales[@]}"; do
      [[ -n "${quitar[$actual]:-}" ]] || quedar+=("$actual")
    done
    if [[ ${#poner[@]} -gt 0 ]]; then
      quedar+=("${poner[@]}")
    fi
    if [[ ${#quedar[@]} -gt 0 ]]; then
      printf '%s\n' "${quedar[@]}"
    fi
  }

  esperar_conjunto() {
    local modo="$1" esperado="$2"
    shift 2
    local got segunda
    got="$(conjunto_despues "$modo" "$@" | sort | tr '\n' '|')"
    if [[ "$got" != "$esperado" ]]; then
      fallo "modo ${modo}: esperaba [${esperado}] y salió [${got}]"
    fi
    segunda="$(conjunto_despues "$modo" "$@")"
    local -a despues=()
    if [[ -n "$segunda" ]]; then
      mapfile -t despues <<<"$segunda"
    fi
    local otra
    otra="$(diff_etiquetas "$modo" "${despues[@]}")"
    if [[ -n "$otra" ]]; then
      fallo "modo ${modo} no es idempotente: ${otra}"
    fi
    casos=$((casos + 1))
  }

  esperar_conjunto en_pr '4 · en PR|' "$L1" "$L2" "$L3"
  esperar_conjunto en_pr '4 · en PR|' "$L4"
  esperar_conjunto en_pr $'4 · en PR|5 · en la app|' "$L5"
  esperar_conjunto en_pr $'4 · en PR|5 · en la app|' "$L4" "$L5"
  esperar_conjunto en_pr '4 · en PR|'
  esperar_conjunto en_pr '4 · en PR|' "$L1" "$L4"
  esperar_conjunto en_pr $'4 · en PR|bug|' 'bug' "$L1"
  esperar_conjunto en_app '5 · en la app|' "$L4"
  esperar_conjunto en_app '5 · en la app|' "$L1" "$L2" "$L3" "$L4"
  esperar_conjunto en_app '5 · en la app|' "$L5"
  esperar_conjunto en_app '5 · en la app|' "$L4" "$L5"
  esperar_conjunto diseno '3 · diseño final|' "$L4"
  esperar_conjunto diseno '3 · diseño final|' "$L1" "$L2" "$L4"
  esperar_conjunto diseno '3 · diseño final|' "$L3"
  esperar_conjunto diseno '5 · en la app|' "$L5" "$L4"
  esperar_conjunto diseno '5 · en la app|' "$L5"
  esperar_conjunto diseno '5 · en la app|' "$L5" "$L1" "$L3" "$L4"
  esperar_conjunto diseno '3 · diseño final|'

  local comentario
  comentario="$(texto_comentario 35 34 si no)"
  grep -F -q '<!-- ciclo:pr-35 -->' <<<"$comentario" || fallo 'falta el marcador del comentario'
  grep -F -q 'Pendiente en la app · #34' <<<"$comentario" || fallo 'falta la anotación de Figma'
  grep -F -q 'El PR tocó CHANGELOG.md.' <<<"$comentario" || fallo 'CHANGELOG tendría que figurar como tocado'
  grep -F -q 'El PR no tocó ROADMAP.md.' <<<"$comentario" || fallo 'ROADMAP tendría que figurar como no tocado'
  casos=$((casos + 1))
  comentario="$(texto_comentario 35 34 no si)"
  grep -F -q 'El PR no tocó CHANGELOG.md.' <<<"$comentario" || fallo 'CHANGELOG tendría que figurar como no tocado'
  grep -F -q 'El PR tocó ROADMAP.md.' <<<"$comentario" || fallo 'ROADMAP tendría que figurar como tocado'
  casos=$((casos + 1))

  [[ "$(modo_del_pr MERGED true '')" == en_app ]] || fallo 'un PR mergeado va a la app'
  [[ "$(modo_del_pr CLOSED false '')" == diseno ]] || fallo 'un PR cerrado sin merge vuelve a diseño'
  [[ "$(modo_del_pr OPEN false '')" == en_pr ]] || fallo 'un PR abierto va a en PR'
  [[ "$(modo_del_pr MERGED true opened)" == en_pr ]] || fallo 'la simulación opened no mira el merge'
  [[ "$(modo_del_pr CLOSED false closed)" == diseno ]] || fallo 'closed sin merge es diseño'
  [[ "$(modo_del_pr MERGED true closed)" == en_app ]] || fallo 'closed con merge es la app'
  casos=$((casos + 6))

  echo "self-test: ok (${casos} casos)"
}

aplicar_issue() {
  local n="$1" toco_log="$2" toco_mapa="$3"
  local vista etiquetas_txt cuerpos marcador
  local -a etiquetas=() cambios=() args=()
  local linea accion nombre hay_sacar=0 hay_poner=0 ya=0

  [[ "$n" =~ ^[0-9]+$ ]] || fallo "Issue inválido: $n"
  if ! vista="$(gh issue view "$n" --repo "$REPO" --json labels,comments)"; then
    fallo "No pude leer el issue #${n}."
  fi
  etiquetas_txt="$(jq -r '.labels[].name' <<<"$vista")"
  leer_lineas "$etiquetas_txt"
  etiquetas=("${LINEAS[@]}")
  cuerpos="$(jq -r '.comments[].body // empty' <<<"$vista")"
  marcador="<!-- ciclo:pr-${PR} -->"
  if [[ -n "$cuerpos" ]] && grep -F -q -- "$marcador" <<<"$cuerpos"; then
    ya=1
  fi

  leer_lineas "$(diff_etiquetas "$MODO" "${etiquetas[@]}")"
  cambios=("${LINEAS[@]}")

  echo "Issue #${n}"
  if [[ ${#etiquetas[@]} -eq 0 ]]; then
    echo 'Etiquetas ahora: ninguna'
  else
    local etiqueta_actual
    for etiqueta_actual in "${etiquetas[@]}"; do
      echo "Etiqueta ahora: ${etiqueta_actual}"
    done
  fi

  local -a hechas_sacar=() hechas_poner=()
  for linea in "${cambios[@]}"; do
    [[ -n "$linea" ]] || continue
    accion="${linea%%$'\t'*}"
    nombre="${linea#*$'\t'}"
    if [[ "$accion" == sacar ]]; then
      hay_sacar=1
      args+=(--remove-label "$nombre")
      hechas_sacar+=("$nombre")
    elif [[ "$accion" == poner ]]; then
      hay_poner=1
      args+=(--add-label "$nombre")
      hechas_poner+=("$nombre")
    fi
  done

  if [[ ${#args[@]} -gt 0 && "$DRY" -eq 0 ]]; then
    escribir gh issue edit "$n" --repo "$REPO" "${args[@]}" >/dev/null
  fi

  local hecha
  if [[ "$hay_sacar" -eq 0 ]]; then
    echo 'Sacar: ninguna'
  else
    for hecha in "${hechas_sacar[@]}"; do
      if [[ "$DRY" -eq 1 ]]; then
        echo "Sacaría: ${hecha}"
      else
        echo "Saqué: ${hecha}"
      fi
    done
  fi
  if [[ "$hay_poner" -eq 0 ]]; then
    echo 'Poner: ninguna'
  else
    for hecha in "${hechas_poner[@]}"; do
      if [[ "$DRY" -eq 1 ]]; then
        echo "Pondría: ${hecha}"
      else
        echo "Puse: ${hecha}"
      fi
    done
  fi

  if [[ "$MODO" != en_app ]]; then
    return 0
  fi

  local comentario
  comentario="$(texto_comentario "$PR" "$n" "$toco_log" "$toco_mapa")"
  if [[ "$ya" -eq 1 ]]; then
    echo 'Comentario: ya está, no lo repito'
    return 0
  fi
  if [[ "$DRY" -eq 1 ]]; then
    echo 'Comentario: lo publicaría'
  else
    echo 'Comentario: lo publiqué'
  fi
  echo '-----'
  printf '%s\n' "$comentario"
  echo '-----'
  if [[ "$DRY" -eq 0 ]]; then
    local tmp
    tmp="$(mktemp)"
    printf '%s\n' "$comentario" >"$tmp"
    escribir gh issue comment "$n" --repo "$REPO" --body-file "$tmp" >/dev/null
    rm -f "$tmp"
  fi
}

main() {
  while [[ $# -gt 0 ]]; do
    case "$1" in
      --dry-run)
        DRY=1
        shift
        ;;
      --self-test)
        SELF=1
        shift
        ;;
      --pr)
        [[ $# -ge 2 ]] || fallo 'Falta el número después de --pr.'
        PR="$2"
        shift 2
        ;;
      --evento)
        [[ $# -ge 2 ]] || fallo 'Falta el valor después de --evento.'
        EVENTO="$2"
        shift 2
        ;;
      --repo)
        [[ $# -ge 2 ]] || fallo 'Falta el valor después de --repo.'
        REPO="$2"
        shift 2
        ;;
      -h|--help)
        uso
        exit 0
        ;;
      *)
        fallo "Flag desconocida: $1"
        ;;
    esac
  done

  if [[ "$SELF" -eq 1 ]]; then
    self_test
    exit 0
  fi

  [[ -n "$PR" ]] || fallo 'Falta --pr N. Corré con --help para ver el uso.'
  [[ "$PR" =~ ^[0-9]+$ ]] || fallo "El número de PR tiene que ser un entero. Recibí: $PR"
  if [[ -n "$EVENTO" && "$DRY" -eq 0 ]]; then
    fallo '--evento solo se usa con --dry-run. Sin --dry-run el script mira el estado real del PR.'
  fi
  command -v gh >/dev/null 2>&1 || fallo 'Falta el comando gh.'
  command -v jq >/dev/null 2>&1 || fallo 'Falta jq.'
  if [[ -z "$REPO" ]]; then
    REPO="$(gh repo view --json nameWithOwner --jq .nameWithOwner)"
  fi
  [[ "$REPO" =~ ^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$ ]] || fallo "Repo inválido: $REPO"

  local pr_json cuerpo state merged modo issues_txt
  local -a issues=()
  if ! pr_json="$(gh pr view "$PR" --repo "$REPO" --json body,state,mergedAt)"; then
    fallo "No pude leer el PR #${PR}."
  fi
  cuerpo="$(jq -r '.body // ""' <<<"$pr_json")"
  state="$(jq -r '.state' <<<"$pr_json")"
  merged="$(jq -r 'if .mergedAt == null then "false" else "true" end' <<<"$pr_json")"
  modo="$(modo_del_pr "$state" "$merged" "$EVENTO")"
  MODO="$modo"
  issues_txt="$(issues_del_cuerpo "$cuerpo")"
  if [[ -n "$issues_txt" ]]; then
    leer_lineas "$issues_txt"
    issues=("${LINEAS[@]}")
  fi

  echo "======== ciclo PR #${PR} ========"
  echo "Estado: ${state}"
  if [[ -n "$EVENTO" ]]; then
    echo "Simulación: evento ${EVENTO}. El estado de arriba es el real. Esta corrida no lo usa para elegir el modo."
  fi
  echo "Modo: $(nombre_modo "$modo")"
  if [[ ${#issues[@]} -eq 0 ]]; then
    echo 'El PR no menciona ningún issue. No hago nada.'
    if [[ "$DRY" -eq 1 ]]; then
      echo 'No escribí en GitHub.'
    fi
    exit 0
  fi
  local lista="" issue_n
  for issue_n in "${issues[@]}"; do
    if [[ -n "$lista" ]]; then
      lista+=" "
    fi
    lista+="#${issue_n}"
  done
  echo "Issues: ${lista}"

  local toco_log=no toco_mapa=no archivos_txt
  local -a archivos=()
  if [[ "$modo" == en_app ]]; then
    if ! archivos_txt="$(gh api --paginate "repos/${REPO}/pulls/${PR}/files" --jq '.[].filename')"; then
      fallo "No pude leer los archivos del PR #${PR}."
    fi
    if [[ -n "$archivos_txt" ]]; then
      leer_lineas "$archivos_txt"
      archivos=("${LINEAS[@]}")
    fi
    local archivo
    for archivo in "${archivos[@]}"; do
      [[ "$archivo" == CHANGELOG.md ]] && toco_log=si
      [[ "$archivo" == ROADMAP.md ]] && toco_mapa=si
    done
    if [[ "$toco_log" == si ]]; then
      echo 'CHANGELOG.md: lo tocó'
    else
      echo 'CHANGELOG.md: no lo tocó'
    fi
    if [[ "$toco_mapa" == si ]]; then
      echo 'ROADMAP.md: lo tocó'
    else
      echo 'ROADMAP.md: no lo tocó'
    fi
  fi
  if [[ "$DRY" -eq 1 ]]; then
    echo 'Dry-run: sí'
  fi
  echo

  local n
  for n in "${issues[@]}"; do
    aplicar_issue "$n" "$toco_log" "$toco_mapa"
    echo
  done

  if [[ "$DRY" -eq 1 ]]; then
    echo 'No escribí en GitHub.'
  else
    echo 'Listo.'
  fi
}

main "$@"
