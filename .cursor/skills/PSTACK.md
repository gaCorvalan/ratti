# pstack en este repo

Estas skills salen del plugin público [pstack](https://github.com/cursor/plugins/tree/main/pstack), commit `aa9d1dfec8a1e0a24e6cd71fb4f85d8ce66e75cb` de `cursor/plugins` (versión 0.15.51). La licencia MIT está en [`.cursor/LICENSE`](../LICENSE).

El README del plugin y la guía quedaron en [`.cursor/README.md`](../README.md) y [`.cursor/docs/guide/`](../docs/guide/README.md), al lado de las skills, para que los links relativos sigan andando. El README de Ratti sigue en la raíz del repo. Los agentes `poteto-agent` y `comment-sicko` están en `.cursor/agents/`.

## Cómo actualizar

1. Mirá el último commit de `cursor/plugins` que toque `pstack/`.
2. Reemplazá lo que vino del plugin (skills, agents, docs, automations, assets, README, LICENSE y los `plugin.json`) por esa versión. No pises este archivo ni el `AGENTS.md` de Ratti.
3. Anotá el commit nuevo acá.

## setup-pstack

`/setup-pstack` está copiada con el resto, pero no configura este repo. Escribe una regla personal en `~/.cursor/rules/pstack-models.mdc`: los modelos y el presupuesto de razonamiento de quien la corre. No la uses para cambiar Ratti.

En este repo pstack usa solo modelos Grok, según `.cursor/rules/pstack-models.mdc`. No cambiar a otros proveedores. No hace falta correr `/setup-pstack` en la máquina local.

## Benny

`automations/benny` también vino con el plugin y queda dormido. No es una skill de la app y no hay que activarlo para trabajar en Ratti.
