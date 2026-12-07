#!/usr/bin/env python3
import os
import subprocess
import sys
from pathlib import Path

SCRIPT = Path(__file__).with_name("privacidad.py")

PASA = [
    ("Chequeos de reglas", "El workflow mira el título y el cuerpo."),
    ("Docs", "Monto de EJEMPLO $1.200.000."),
    ("Docs", "Arriba no hay monto.\nEsto es EJEMPLO $ 45.000.\nAbajo tampoco."),
    ("Sin cuerpo", ""),
    ("Versión", "La 1.2.3 y un 12.000 sin signo no son un monto."),
    ("Chico", "Quedan $12 y también $1.20, que no usan el separador de miles."),
]

FALLA_MAIL = [
    ("Escribí a persona@correo.test", "Cuerpo limpio."),
    ("Título limpio", "El contacto es hola@correo.test y nada más."),
    ("Título limpio", "EJEMPLO persona@correo.test sigue siendo un mail."),
]

FALLA_MONTO = [
    ("Título limpio", "El total es $1.200.000."),
    ("Título limpio", "Son $ 45.000."),
    ("Sale $45.000", "Cuerpo limpio."),
    ("Título limpio", "Un ejemplo $1.200.000 en minúscula no alcanza."),
    ("Título limpio", "También $1.200 entra en el formato."),
]


def correr(titulo, cuerpo):
    entorno = os.environ.copy()
    entorno["PR_TITLE"] = titulo
    entorno["PR_BODY"] = cuerpo
    return subprocess.run(
        [sys.executable, str(SCRIPT)],
        env=entorno,
        capture_output=True,
        text=True,
    )


def main():
    errores = []
    for titulo, cuerpo in PASA:
        resultado = correr(titulo, cuerpo)
        if resultado.returncode != 0:
            errores.append(f"tenía que pasar: {titulo!r} / {cuerpo!r}\n{resultado.stderr}")
    for titulo, cuerpo in FALLA_MAIL:
        resultado = correr(titulo, cuerpo)
        if resultado.returncode == 0 or "dirección de mail" not in resultado.stderr:
            errores.append(f"tenía que fallar por mail: {titulo!r} / {cuerpo!r}\n{resultado.stderr}")
    for titulo, cuerpo in FALLA_MONTO:
        resultado = correr(titulo, cuerpo)
        if resultado.returncode == 0 or "monto en pesos" not in resultado.stderr or "EJEMPLO" not in resultado.stderr:
            errores.append(f"tenía que fallar por monto: {titulo!r} / {cuerpo!r}\n{resultado.stderr}")
    if errores:
        print("\n".join(errores), file=sys.stderr)
        return 1
    print(
        f"{len(PASA)} casos pasan y {len(FALLA_MAIL) + len(FALLA_MONTO)} casos fallan, como corresponde"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
