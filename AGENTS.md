# Ratti

Ratti es una app Android **solo para mirar** las finanzas de Gabriel. Lee la planilla de Google Sheets de Finni, nunca escribe en ella, y no se publica en tiendas.

## Convenciones

- PRs chicos.
- Una línea por PR en `CHANGELOG.md`.
- Textos de UI en español rioplatense.
- El "mes" es el ciclo de tarjeta y se muestra como "Noviembre, cierra el 26/11", nunca AAAA-MM.
- Todo cambio de UI sigue `docs/diseno-figma.md`. Si el servidor MCP de Figma está disponible, hay que leer el archivo con los node ids de esa spec. Si Figma y la spec no coinciden, manda Figma.
- Cada PR que termina, agrega o cambia un paso del producto actualiza `ROADMAP.md` en el mismo PR (estado del paso y referencia al issue o PR), además de su línea en `CHANGELOG.md`. Si el PR no cambia el roadmap, no hace falta tocarlo.

## Proceso de diseño

Toda idea arranca como issue, con la plantilla `.github/ISSUE_TEMPLATE/idea.md` y la etiqueta `1 · idea`. Las etiquetas de estado son `1 · idea`, `2 · laboratorio`, `3 · diseño final`, `4 · en PR` y `5 · en la app`.

La exploración va en [Ratti — Laboratorio](https://www.figma.com/design/6cvz2YK2IvMIhFhmyVIIFM). Una página por issue, llamada `#N · título`, con las secciones Opciones, Elegido y Descartado. Cada opción descartada dice por qué. Gabriel valida el diseño ahí.

El diseño elegido pasa a [Ratti — UX v1](https://www.figma.com/design/ioUTuMmVUtinp0KFdqDQh9) antes de escribir código. UX v1 es la fuente de verdad y puede ir un paso adelante de la app. Los frames que todavía no están programados llevan la anotación `Pendiente en la app · #N`; se saca cuando el PR se mergea. Gabriel valida el diseño final ahí.

Recién entonces un cloud agent lo implementa. Lee los nodos de UX v1 con el MCP de Figma. Nunca lee el archivo del Laboratorio.

Paridad: si al programar aparece algo que no está en Figma (un estado, un texto, un caso borde), no lo inventes en el código. Parás y lo reportás. O el diseño se agrega primero a UX v1, o el código sigue a Figma al 100 %. La app nunca muestra nada que no esté en UX v1.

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

## Regla → qué la hace cumplir

| Regla | Qué la hace cumplir |
| --- | --- |
| Sin modelos fast ni un slug que termine en `-fast` | `scripts/chequeos/modelos.py` en `.github/workflows/reglas.yml` |
| `docs/planilla-estructura.md` no entra al repo | `scripts/chequeos/planilla.py` en el mismo workflow, y la línea en `.gitignore` |
| El título y el cuerpo del PR no llevan un mail ni un monto en pesos | `scripts/chequeos/privacidad.py` en el mismo workflow. Un monto ficticio pasa si la misma línea dice EJEMPLO |
