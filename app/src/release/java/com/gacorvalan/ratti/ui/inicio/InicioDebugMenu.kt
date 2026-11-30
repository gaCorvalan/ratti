package com.gacorvalan.ratti.ui.inicio

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gacorvalan.ratti.ui.sobra.SobraSueldoVista

@Suppress("UNUSED_PARAMETER")
@Composable
internal fun InicioDebugMenu(
    estado: EstadoInicio,
    sobra: SobraSueldoVista?,
    onEstadoForzado: (EstadoInicio?) -> Unit,
    onSobraForzada: (SobraSueldoVista?) -> Unit,
    onForzarCarga: (Boolean) -> Unit,
    contenido: @Composable (Modifier) -> Unit,
) {
    contenido(Modifier)
}
