#!/usr/bin/env python3
import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RUTA = "docs/planilla-estructura.md"


def git(*args):
    return subprocess.run(
        ["git", *args],
        cwd=ROOT,
        capture_output=True,
        text=True,
    )


def entra(linea):
    partes = linea.split("\t")
    if len(partes) < 2:
        return False
    codigo = partes[0]
    if codigo.startswith("D"):
        return False
    ruta = partes[-1] if codigo.startswith(("R", "C")) else partes[1]
    return ruta == RUTA


def diff_del_pr():
    ordenes = []
    base = os.environ.get("BASE_SHA", "").strip()
    if not base:
        base_local = git("merge-base", "HEAD", "origin/main")
        if base_local.returncode == 0:
            base = base_local.stdout.strip()
    if base:
        diff = git("diff", "--name-status", f"{base}...HEAD")
        if diff.returncode != 0:
            diff = git("diff", "--name-status", base, "HEAD")
        ordenes.append(diff)
    ordenes.append(git("diff", "--name-status", "HEAD"))
    for resultado in ordenes:
        if resultado.returncode != 0:
            continue
        for linea in resultado.stdout.splitlines():
            if entra(linea.strip()):
                return True
    return False


def main():
    hallazgos = []
    gitignore = ROOT / ".gitignore"
    lineas = gitignore.read_text(encoding="utf-8").splitlines() if gitignore.exists() else []
    if not any(linea.strip() == RUTA for linea in lineas):
        hallazgos.append(
            f"{RUTA} no está en .gitignore. "
            f"Agregá una línea que sea exactamente {RUTA}."
        )
    tracked = git("ls-files", "--", RUTA)
    if tracked.returncode == 0 and tracked.stdout.strip():
        hallazgos.append(
            f"{RUTA} está en el repo. "
            f"Sacalo con git rm --cached -- {RUTA} y no lo vuelvas a agregar."
        )
    if diff_del_pr():
        hallazgos.append(
            f"{RUTA} aparece en el diff del PR. "
            "Quitá ese archivo del branch. La estructura real de la planilla se queda en tu máquina."
        )
    if hallazgos:
        print("\n".join(hallazgos), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
