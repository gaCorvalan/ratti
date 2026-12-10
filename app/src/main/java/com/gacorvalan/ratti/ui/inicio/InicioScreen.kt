package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTheme
import com.gacorvalan.ratti.ui.theme.RattiType
import com.gacorvalan.ratti.ui.sobra.SobraSueldoVista
import com.gacorvalan.ratti.ui.sobra.TarjetaSobraSueldo

@Composable
internal fun InicioScreen(
    estado: EstadoInicio,
    modifier: Modifier = Modifier,
    onTarjeta: (TarjetaInicio) -> Unit = {},
    onVerTodos: () -> Unit = {},
    onSobraSueldo: () -> Unit = {},
    onSalir: (() -> Unit)? = null,
    aviso: String? = null,
    sobraSueldo: SobraSueldoVista? = null,
) {
    var estadoForzado by remember(estado) { mutableStateOf<EstadoInicio?>(null) }
    var forzarCarga by remember(estado) { mutableStateOf(false) }
    var sobraForzada by remember(estado, sobraSueldo) { mutableStateOf<SobraSueldoVista?>(null) }
    var mostrarConfirmacion by rememberSaveable { mutableStateOf(false) }

    InicioDebugMenu(
        estado = estado,
        sobra = sobraSueldo,
        onEstadoForzado = {
            estadoForzado = it
            forzarCarga = false
        },
        onSobraForzada = { sobraForzada = it },
        onForzarCarga = {
            forzarCarga = it
            if (it) estadoForzado = null
        },
    ) { modifierDebug ->
        if (forzarCarga) {
            InicioCargandoScreen(modifier = modifier.then(modifierDebug))
        } else {
            ContenidoInicio(
                estado = estadoForzado ?: estado,
                modifier = modifier.then(modifierDebug),
                onTarjeta = onTarjeta,
                onVerTodos = onVerTodos,
                onSobraSueldo = onSobraSueldo,
                onSalir = onSalir?.let { { mostrarConfirmacion = true } },
                aviso = aviso,
                sobraSueldo = sobraForzada ?: sobraSueldo,
            )
        }
    }

    if (mostrarConfirmacion && onSalir != null) {
        ConfirmacionSalir(
            onConfirmar = {
                mostrarConfirmacion = false
                onSalir()
            },
            onCancelar = { mostrarConfirmacion = false },
        )
    }
}

@Composable
internal fun ContenidoInicio(
    estado: EstadoInicio,
    modifier: Modifier,
    onTarjeta: (TarjetaInicio) -> Unit,
    onVerTodos: () -> Unit,
    onSobraSueldo: () -> Unit,
    onSalir: (() -> Unit)?,
    aviso: String?,
    sobraSueldo: SobraSueldoVista?,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RattiColor.Cream)
            .statusBarsPadding()
            .padding(top = 8.dp)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = RattiSpace.contentBottom),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
    ) {
        if (aviso != null) {
            Text(
                text = aviso,
                modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
                style = RattiType.meta,
                color = RattiColor.DangerDark,
            )
        }
        EditorialInicio(estado = estado)
        TarjetaSaldoInicio(estado = estado)
        if (sobraSueldo != null) {
            TarjetaSobraSueldo(
                vista = sobraSueldo,
                modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
                alAbrir = onSobraSueldo,
            )
        }
        CarruselTarjetas(tarjetas = estado.tarjetas, onTarjeta = onTarjeta)
        ConsumosInicio(consumos = estado.consumos, onVerTodos = onVerTodos)
        if (onSalir != null) {
            CuentaInicio(onSalir = onSalir)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, backgroundColor = 0xFFF8F4EB)
@Composable
private fun InicioScreenPreview() {
    RattiTheme {
        InicioScreen(
            estado = DatosEjemplo.inicio,
            onSalir = {},
            sobraSueldo = com.gacorvalan.ratti.ui.sobra.sobraEjemploPreview(),
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 420, backgroundColor = 0xFFF8F4EB)
@Composable
private fun SaldoExcedidoPreview() {
    RattiTheme {
        TarjetaSaldoInicio(
            estado = DatosEjemplo.inicio.copy(usado = 1_342_000L),
        )
    }
}
