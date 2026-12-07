#!/usr/bin/env python3
import os
import re
import sys

MAIL = re.compile(r"[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}")
MONTO = re.compile(r"\$\s*\d{1,3}(?:\.\d{3})+(?:,\d{1,2})?")


def problemas(titulo, cuerpo):
    hallazgos = []
    for donde, texto in (("título", titulo or ""), ("cuerpo", cuerpo or "")):
        hay_mail = False
        hay_monto = False
        for linea in texto.splitlines():
            if MAIL.search(linea):
                hay_mail = True
            if "EJEMPLO" not in linea and MONTO.search(linea):
                hay_monto = True
        if hay_mail:
            hallazgos.append(
                f"El {donde} del PR tiene una dirección de mail. Borrala."
            )
        if hay_monto:
            hallazgos.append(
                f"El {donde} del PR tiene un monto en pesos. "
                "Sacalo, o marcalo en la misma línea con la palabra EJEMPLO si es ficticio."
            )
    return hallazgos


def main():
    hallazgos = problemas(os.environ.get("PR_TITLE", ""), os.environ.get("PR_BODY") or "")
    if hallazgos:
        print("\n".join(hallazgos), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
