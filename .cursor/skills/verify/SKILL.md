---
name: verify
description: Antes de dar un cambio de Ratti por listo, corré scripts/verify.sh, leé el resumen y, si el cambio es visual, compará las capturas con los nodos de Figma.
---

# Verificar Ratti

Corré `scripts/verify.sh` desde la raíz del repo antes de reportar cualquier cambio como listo. Que compile no alcanza.

El script imprime un resumen. Cada paso dice `PASS`, `FAIL` o `SKIP`. El proceso termina con código 0 solo si no hay ningún `FAIL`. Si hay un `FAIL`, el mensaje de ese paso dice cómo arreglarlo. Pegá el resumen completo en el PR.

`jdk` y `planilla` corren siempre. El resto:

- sin flags, corre tests, lint, el APK y las capturas;
- `--skip-screens` salta las capturas (lo usa el CI);
- `--only tests`, `--only lint`, `--only build` o `--only screens` corre ese paso.

Las capturas salen en `verify-output/` a 390x844 dp, con datos de ejemplo. `docs/planilla-estructura.md` no se commitea. Si el paso `planilla` falla, seguí el mensaje y no lo agregues al commit.

## Diseño

Si el cambio se ve en pantalla, compará cada PNG de `verify-output/` con el nodo de Figma que le corresponde. Los node ids están en `docs/diseno-figma.md`. Leé ese nodo con el MCP de Figma, en UX v1. Figma es la fuente de verdad. En el PR, poné la captura de `verify-output/` al lado de la captura de Figma.

Si no podés acceder a Figma, frená y avisá. No des el cambio por listo y no inventes la comparación.
