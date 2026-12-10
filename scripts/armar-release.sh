#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

fail() {
  echo "$1" >&2
  exit 1
}

if [[ $# -ne 0 ]]; then
  fail "Uso: ./scripts/armar-release.sh. La versión y la clave entran por variables de entorno."
fi

version_desde_tag() {
  local tag="$1"
  local nombre="${tag#v}"
  if [[ "$nombre" == "$tag" || -z "$nombre" ]]; then
    fail "El tag tiene que empezar con v y traer una versión. Llegó: $tag"
  fi
  if [[ ! "$nombre" =~ ^[0-9][0-9A-Za-z._+-]*$ ]]; then
    fail "Versión inválida: $nombre"
  fi
  printf '%s' "$nombre"
}

nombre=""
if [[ -n "${RATTI_VERSION_NAME:-}" ]]; then
  if [[ "$RATTI_VERSION_NAME" == v* ]]; then
    nombre="$(version_desde_tag "$RATTI_VERSION_NAME")"
  else
    nombre="$RATTI_VERSION_NAME"
  fi
elif [[ "${GITHUB_REF:-}" == refs/tags/v* ]]; then
  nombre="$(version_desde_tag "${GITHUB_REF#refs/tags/}")"
elif [[ -n "${RATTI_VERSION_INPUT:-}" ]]; then
  if [[ "$RATTI_VERSION_INPUT" == v* ]]; then
    nombre="$(version_desde_tag "$RATTI_VERSION_INPUT")"
  else
    nombre="$RATTI_VERSION_INPUT"
  fi
else
  exacto="$(git describe --exact-match --tags HEAD 2>/dev/null || true)"
  if [[ "$exacto" == v* ]]; then
    nombre="$(version_desde_tag "$exacto")"
  fi
fi

if [[ -z "$nombre" ]]; then
  fail "Falta la versión. Pusheá un tag v*, o pasá RATTI_VERSION_NAME."
fi

if [[ ! "$nombre" =~ ^[0-9][0-9A-Za-z._+-]*$ ]]; then
  fail "Versión inválida: $nombre"
fi

export RATTI_VERSION_NAME="$nombre"

if [[ -z "${RATTI_VERSION_CODE:-}" ]]; then
  if [[ "$(git rev-parse --is-shallow-repository)" == "true" ]]; then
    fail "El clon es shallow. versionCode saldría en 1. Hacé checkout con el historial completo."
  fi
  export RATTI_VERSION_CODE="$(git rev-list --count HEAD)"
fi

if [[ ! "$RATTI_VERSION_CODE" =~ ^[1-9][0-9]*$ ]]; then
  fail "RATTI_VERSION_CODE tiene que ser un entero mayor a 0. Llegó: $RATTI_VERSION_CODE"
fi

tmp_ks=""
limpiar() {
  if [[ -n "$tmp_ks" && -f "$tmp_ks" ]]; then
    rm -f "$tmp_ks"
  fi
}
trap limpiar EXIT

if [[ -z "${RATTI_KEYSTORE_FILE:-}" && -n "${RATTI_KEYSTORE_BASE64:-}" ]]; then
  if ! command -v python3 >/dev/null 2>&1; then
    fail "Falta python3 para decodificar RATTI_KEYSTORE_BASE64."
  fi
  tmp_ks="$(mktemp)"
  python3 - "$tmp_ks" <<'PY'
import base64, os, pathlib, sys
raw = os.environ.get("RATTI_KEYSTORE_BASE64", "")
try:
    data = base64.b64decode(raw, validate=False)
except Exception:
    sys.exit("RATTI_KEYSTORE_BASE64 no es base64 válido.")
if not data:
    sys.exit("RATTI_KEYSTORE_BASE64 está vacío.")
pathlib.Path(sys.argv[1]).write_bytes(data)
PY
  export RATTI_KEYSTORE_FILE="$tmp_ks"
fi

if [[ -z "${RATTI_KEYSTORE_FILE:-}" ]]; then
  fail "Falta RATTI_KEYSTORE_FILE o RATTI_KEYSTORE_BASE64."
fi
if [[ ! -f "$RATTI_KEYSTORE_FILE" ]]; then
  fail "No existe el keystore: $RATTI_KEYSTORE_FILE"
fi
if [[ -z "${RATTI_KEYSTORE_PASSWORD:-}" ]]; then
  fail "Falta RATTI_KEYSTORE_PASSWORD."
fi
if [[ -z "${RATTI_KEY_ALIAS:-}" ]]; then
  fail "Falta RATTI_KEY_ALIAS."
fi
if [[ -z "${RATTI_KEY_PASSWORD:-}" ]]; then
  fail "Falta RATTI_KEY_PASSWORD."
fi
if [[ -z "${GOOGLE_WEB_CLIENT_ID:-}" ]]; then
  fail "Falta GOOGLE_WEB_CLIENT_ID."
fi

./gradlew :app:assembleRelease

src="app/build/outputs/apk/release/app-release.apk"
if [[ ! -f "$src" ]]; then
  fail "Gradle no dejó $src"
fi

metadata="app/build/outputs/apk/release/output-metadata.json"
python3 - "$metadata" <<'PY'
import json, os, sys
meta = json.load(open(sys.argv[1], encoding="utf-8"))
elementos = meta.get("elements") or []
if not elementos:
    sys.exit("output-metadata.json no tiene elements.")
el = elementos[0]
nombre = os.environ["RATTI_VERSION_NAME"]
code = int(os.environ["RATTI_VERSION_CODE"])
if el.get("versionName") != nombre or int(el.get("versionCode")) != code:
    sys.exit(
        "El APK salió con versionName {0} y versionCode {1}. Esperaba {2} y {3}.".format(
            el.get("versionName"), el.get("versionCode"), nombre, code
        )
    )
print("versionName: {0}".format(nombre))
print("versionCode: {0}".format(code))
PY

mkdir -p dist
apk="dist/ratti-v${RATTI_VERSION_NAME}.apk"
cp "$src" "$apk"

verificar_firma() {
  local archivo="$1"
  local sdk="" candidato="" apksigner=""
  local candidatos=()
  if [[ -n "${ANDROID_HOME:-}" ]]; then
    candidatos+=("$ANDROID_HOME")
  fi
  if [[ -n "${ANDROID_SDK_ROOT:-}" ]]; then
    candidatos+=("$ANDROID_SDK_ROOT")
  fi
  if [[ -f local.properties ]]; then
    candidato="$(sed -n 's/^sdk.dir=//p' local.properties | head -n 1)"
    candidato="${candidato//\\:/:}"
    candidato="${candidato//\\\\/\\}"
    if [[ -n "$candidato" ]]; then
      candidatos+=("$candidato")
    fi
  fi
  candidatos+=("$HOME/Android/Sdk" "$HOME/.android/sdk" "/usr/lib/android-sdk" "/opt/android-sdk")
  for sdk in "${candidatos[@]}"; do
    [[ -d "$sdk/build-tools" ]] || continue
    apksigner="$(find "$sdk/build-tools" -type f -name apksigner | sort | tail -n 1 || true)"
    if [[ -n "$apksigner" ]]; then
      "$apksigner" verify --print-certs "$archivo"
      return $?
    fi
  done
  if jarsigner -verify "$archivo" >/dev/null 2>&1; then
    jarsigner -verify -certs "$archivo"
    return $?
  fi
  return 1
}

if ! verificar_firma "$apk"; then
  fail "El APK no está firmado: $apk"
fi

build_config="$(find app/build/generated -path '*release*' -name BuildConfig.java -print -quit)"
if [[ -z "$build_config" ]]; then
  fail "No encontré el BuildConfig de release."
fi
python3 - "$build_config" <<'PY'
import os, pathlib, sys
texto = pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")
cliente = os.environ["GOOGLE_WEB_CLIENT_ID"].splitlines()[0].strip()
cliente = cliente.replace("\\", "\\\\").replace('"', '\\"')
if 'GOOGLE_WEB_CLIENT_ID = "{0}"'.format(cliente) not in texto:
    sys.exit("BuildConfig de release no tiene el GOOGLE_WEB_CLIENT_ID del entorno.")
print("GOOGLE_WEB_CLIENT_ID: presente en el APK")
PY

bytes="$(wc -c < "$apk" | tr -d ' ')"
echo "APK: $apk ($bytes bytes)"

if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
  {
    echo "name=${RATTI_VERSION_NAME}"
    echo "code=${RATTI_VERSION_CODE}"
    echo "apk=${apk}"
  } >> "$GITHUB_OUTPUT"
fi
