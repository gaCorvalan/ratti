package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType
import kotlin.math.roundToLong

@Composable
internal fun InicioDebugMenu(
    estado: EstadoInicio,
    onEstadoForzado: (EstadoInicio?) -> Unit,
    onForzarCarga: (Boolean) -> Unit,
    contenido: @Composable (Modifier) -> Unit,
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    val descripcionMenu = stringResource(R.string.debug_inicio_titulo)
    Box(Modifier.fillMaxSize()) {
        contenido(Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 52.dp, end = RattiSpace.screenMargin)
                .size(40.dp)
                .clip(CircleShape)
                .background(RattiColor.White)
                .semantics { contentDescription = descripcionMenu }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = { abierto = true },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "⋯",
                style = RattiType.balanceAmount.copy(fontSize = 24.sp, lineHeight = 28.sp),
                color = RattiColor.Cobalt,
            )
        }
    }
    if (abierto) {
        AlertDialog(
            onDismissRequest = { abierto = false },
            title = { Text(stringResource(R.string.debug_inicio_titulo)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OpcionDebug(stringResource(R.string.debug_inicio_real)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_verde)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(35))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_naranja)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(21))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_rojo)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(10))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_pasado)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.pasadoDebug())
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_cargando)) {
                        onEstadoForzado(null)
                        onForzarCarga(true)
                        abierto = false
                    }
                }
            },
            confirmButton = {},
        )
    }
}

@Composable
private fun OpcionDebug(
    texto: String,
    onClick: () -> Unit,
) {
    Text(
        text = texto,
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        style = RattiType.pocketCaption,
        color = RattiColor.Ink,
    )
}

private fun EstadoInicio.enBandaDebug(porcentajeQueda: Int): EstadoInicio {
    val limite = tope.takeIf { it > 0L } ?: 1_300_000L
    val quedaDebug = (limite * porcentajeQueda / 100.0).roundToLong()
    return copy(
        usado = limite - quedaDebug,
        tope = limite,
        porDia = porDia.takeIf { it > 0L } ?: (limite / 30L).coerceAtLeast(1L),
        teQuedan = quedaDebug,
        pasadoDeTope = false,
    )
}

private fun EstadoInicio.pasadoDebug(): EstadoInicio {
    val limite = tope.takeIf { it > 0L } ?: 1_300_000L
    val exceso = (limite * 0.032).roundToLong().coerceAtLeast(1L)
    return copy(
        usado = limite + exceso,
        tope = limite,
        porDia = 0L,
        teQuedan = -exceso,
        pasadoDeTope = true,
    )
}
