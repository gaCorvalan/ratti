#!/usr/bin/env python3
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MENSAJE = "Solo grok-4.7 con fast: false"

FAST_TRUE = re.compile(
    r"""(?ix)
    (?:["']fast["']|\bfast\b)
    \s*[:=]\s*
    ["']?true["']?
    (?![A-Za-z0-9_])
    """
)
SLUG_FAST = re.compile(
    r"(?<![A-Za-z0-9._-])[A-Za-z][A-Za-z0-9._-]*-fast(?![A-Za-z0-9._-])"
)
LINEA_MODELO = re.compile(r"""(?i)^\s*["']?model["']?\s*:""")
BINARIOS = {".png", ".jpg", ".jpeg", ".webp", ".gif", ".apk", ".jar", ".so", ".ttf", ".otf"}


def archivos():
    salida = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT)
    for crudo in salida.split(b"\0"):
        if not crudo:
            continue
        ruta = crudo.decode()
        if ruta.startswith("scripts/chequeos/"):
            continue
        yield ruta


def es_configuracion(ruta):
    nombre = Path(ruta).name
    return (
        ruta.endswith(".mdc")
        or ruta.startswith(".cursor/rules/")
        or ruta.startswith(".cursor/agents/")
        or "pstack-models" in nombre
    )


def revisar(ruta, texto):
    config = es_configuracion(ruta)
    hallazgos = []
    for numero, linea in enumerate(texto.splitlines(), 1):
        if FAST_TRUE.search(linea):
            hallazgos.append(
                f"{ruta}:{numero}: hay fast en true. {MENSAJE}. "
                "Dejá esa opción en false."
            )
        if SLUG_FAST.search(linea) and (config or LINEA_MODELO.search(linea)):
            hallazgos.append(
                f"{ruta}:{numero}: hay un slug que termina en -fast. {MENSAJE}. "
                "Cambialo por grok-4.7-low, grok-4.7-medium, grok-4.7-high o grok-4.7-xhigh."
            )
    return hallazgos


def main():
    hallazgos = []
    for ruta in archivos():
        path = ROOT / ruta
        if path.suffix.lower() in BINARIOS or not path.is_file():
            continue
        try:
            texto = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        hallazgos.extend(revisar(ruta, texto))
    if hallazgos:
        print("\n".join(hallazgos), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
