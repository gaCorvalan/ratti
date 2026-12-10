#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

fail() {
  echo "$1" >&2
  exit 1
}

if [[ $# -gt 1 ]]; then
  fail "Uso: ./scripts/crear-keystore.sh [ruta-del-keystore]"
fi

salida="${1:-$ROOT/ratti-release.keystore}"
if [[ -e "$salida" ]]; then
  fail "Ya existe $salida. El script no lo pisa. Si querés otra clave, pasá otra ruta."
fi

keytool_bin() {
  if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/keytool" ]]; then
    echo "$JAVA_HOME/bin/keytool"
    return
  fi
  if command -v keytool >/dev/null 2>&1; then
    command -v keytool
    return
  fi
  fail "No encuentro keytool. Instalá Temurin 17 y exportá JAVA_HOME, o abrí una terminal donde keytool esté en PATH."
}

if [[ -z "${RATTI_KEYSTORE_PASSWORD:-}" ]]; then
  if [[ ! -t 0 ]]; then
    fail "Falta RATTI_KEYSTORE_PASSWORD."
  fi
  read -r -s -p "Contraseña del keystore: " RATTI_KEYSTORE_PASSWORD
  echo
  read -r -s -p "Repetí la contraseña: " otra
  echo
  if [[ "$RATTI_KEYSTORE_PASSWORD" != "$otra" ]]; then
    fail "Las contraseñas no coinciden."
  fi
fi

if [[ -z "$RATTI_KEYSTORE_PASSWORD" ]]; then
  fail "La contraseña está vacía."
fi

export RATTI_KEYSTORE_PASSWORD
if [[ -z "${RATTI_KEY_PASSWORD:-}" ]]; then
  export RATTI_KEY_PASSWORD="$RATTI_KEYSTORE_PASSWORD"
fi

keytool="$(keytool_bin)"
"$keytool" -genkeypair -v \
  -keystore "$salida" \
  -storetype PKCS12 \
  -alias ratti \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass:env RATTI_KEYSTORE_PASSWORD \
  -keypass:env RATTI_KEY_PASSWORD \
  -dname "CN=Ratti, O=gaCorvalan, C=AR"

sha1="$("$keytool" -list -v \
  -keystore "$salida" \
  -alias ratti \
  -storepass:env RATTI_KEYSTORE_PASSWORD \
  | sed -n 's/^[[:space:]]*SHA1: //p')"

if [[ -z "$sha1" ]]; then
  fail "keytool no imprimió la línea SHA1."
fi

b64="$(base64 < "$salida" | tr -d '\n')"

echo
echo "Listo. Guardá este archivo y la contraseña fuera del repo."
echo "Si perdés la clave, el celular no acepta actualizaciones. Hay que desinstalar Ratti y volver a entrar con Google."
echo
echo "Archivo: $salida"
echo "Alias: ratti"
echo "SHA1: $sha1"
echo
echo "Base64 para el secret RATTI_KEYSTORE_BASE64:"
echo "$b64"
echo
echo "La contraseña va en RATTI_KEYSTORE_PASSWORD y en RATTI_KEY_PASSWORD."
echo "Los pasos para cargarla están en docs/releases.md."
