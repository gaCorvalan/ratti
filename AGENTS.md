# Ratti

Ratti es una app Android **solo para mirar** las finanzas de Gabriel. Lee la planilla de Google Sheets de Finni, nunca escribe en ella, y no se publica en tiendas.

## Convenciones

- PRs chicos.
- Una línea por PR en `CHANGELOG.md`.
- Textos de UI en español rioplatense.
- El "mes" es el ciclo de tarjeta y se muestra como "Noviembre, cierra el 26/11", nunca AAAA-MM.
- Todo cambio de UI sigue `docs/diseno-figma.md`. Si el servidor MCP de Figma está disponible, hay que leer el archivo con los node ids de esa spec. Si Figma y la spec no coinciden, manda Figma.
- Cada PR que termina, agrega o cambia un paso del producto actualiza `ROADMAP.md` en el mismo PR (estado del paso y referencia al issue o PR), además de su línea en `CHANGELOG.md`. Si el PR no cambia el roadmap, no hace falta tocarlo.

## Cómo trabajamos (pstack)

Toda tarea no trivial se hace con `/poteto-mode`: elige un playbook y sigue sus pasos.

Los principios de pstack aplican siempre: cambios chicos, probar que anda contra la app real, y arreglar la causa raíz.

En este repo pstack usa solo modelos Grok, según `.cursor/rules/pstack-models.mdc`. No cambiar a otros proveedores. No hace falta correr `/setup-pstack` en la máquina local. Nunca uses modelos fast ni la opción fast: el esfuerzo va según la complejidad (low para texto o docs triviales, medium para cambios chicos de código, high para features normales, xhigh solo para arquitectura o diseño difíciles).

Skills útiles en este repo:

- `/how` — explica cómo funciona una parte del código antes de tocarla.
- `/blast-radius` — dice qué más se puede romper con un cambio chico, y lo prueba corriendo código.
- `/create-verification-skill` — arma una forma de manejar la app de verdad y demostrar que un cambio anda.
- `/interrogate` — hace que otros modelos intenten romper el cambio; solo cuenta lo que se puede reproducir.

Siguen valiendo las convenciones de arriba: Figma manda sobre el diseño, la planilla es solo lectura, y la app no se publica en tiendas. De dónde salió pstack y cómo actualizarlo: `.cursor/skills/PSTACK.md`.
