package com.gacorvalan.ratti.ui.inicio

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Suppress("UNUSED_PARAMETER")
@Composable
internal fun InicioDebugMenu(
    estado: EstadoInicio,
    onEstadoForzado: (EstadoInicio?) -> Unit,
    onForzarCarga: (Boolean) -> Unit,
    contenido: @Composable (Modifier) -> Unit,
) {
    contenido(Modifier)
}
