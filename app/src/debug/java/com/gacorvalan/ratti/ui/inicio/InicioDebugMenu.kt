package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import com.gacorvalan.ratti.ui.sobra.ColorPuntoSobra
import com.gacorvalan.ratti.ui.sobra.ConceptoSobra
import com.gacorvalan.ratti.ui.sobra.EstadoSobraSueldo
import com.gacorvalan.ratti.ui.sobra.LineaSobra
import com.gacorvalan.ratti.ui.sobra.SobraSueldoVista
import com.gacorvalan.ratti.ui.sobra.TipoImporteSobra
import kotlin.math.roundToLong

@Composable
internal fun InicioDebugMenu(
    estado: EstadoInicio,
    sobra: SobraSueldoVista?,
    onEstadoForzado: (EstadoInicio?) -> Unit,
    onSobraForzada: (SobraSueldoVista?) -> Unit,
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
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OpcionDebug(stringResource(R.string.debug_inicio_real)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_verde)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(35))
                        onSobraForzada(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_naranja)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(21))
                        onSobraForzada(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_rojo)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.enBandaDebug(10))
                        onSobraForzada(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_pasado)) {
                        onForzarCarga(false)
                        onEstadoForzado(estado.pasadoDebug())
                        onSobraForzada(null)
                        abierto = false
                    }
                    Text(
                        text = stringResource(R.string.debug_sobra_titulo),
                        modifier = Modifier.padding(top = 8.dp, start = 12.dp),
                        style = RattiType.meta,
                        color = RattiColor.Cobalt,
                    )
                    OpcionDebug(stringResource(R.string.debug_sobra_real)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(null)
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_normal)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.Normal))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_ciclo)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.CambioDeCiclo))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_cobro)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.DiaDeCobro))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_rojo)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.EnRojo))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_sueldo)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.SinSueldo))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_sobra_cargando)) {
                        onForzarCarga(false)
                        onEstadoForzado(null)
                        onSobraForzada(sobra?.estadoDebug(EstadoSobraSueldo.Cargando))
                        abierto = false
                    }
                    OpcionDebug(stringResource(R.string.debug_inicio_cargando)) {
                        onEstadoForzado(null)
                        onSobraForzada(null)
                        onForzarCarga(true)
                        abierto = false
                    }
                }
            },
            confirmButton = {},
        )
    }
}

private fun SobraSueldoVista.estadoDebug(estado: EstadoSobraSueldo): SobraSueldoVista {
    val sueldo = 2_623_722L
    val vivienda = 497_935L
    val visaActual = when (estado) {
        EstadoSobraSueldo.CambioDeCiclo -> 400_000L
        EstadoSobraSueldo.EnRojo -> 1_000_000L
        else -> 485_682L
    }
    val amexActual = when (estado) {
        EstadoSobraSueldo.CambioDeCiclo -> 123_722L
        EstadoSobraSueldo.EnRojo -> 1_243_722L
        else -> 123_363L
    }
    val gastosDelCiclo = if (estado == EstadoSobraSueldo.EnRojo) 500_000L else 0L
    val reintegro = 0L
    val main = sueldo - visaActual - amexActual - vivienda
    val anterior = sueldo - 729_564L - 692_819L - vivienda - gastosDelCiclo + reintegro
    val sueldoFila = LineaSobra(
        ConceptoSobra.Sueldo,
        "Estimado según el último recibo",
        if (estado == EstadoSobraSueldo.SinSueldo) null else sueldo,
        TipoImporteSobra.Ingreso,
        ColorPuntoSobra.Cobalto,
    )
    val visaFilaActual = LineaSobra(
        ConceptoSobra.Visa,
        "Lo que llevás en este resumen · cierra el ${fechaCorta(cierre)}",
        visaActual,
        TipoImporteSobra.Gasto,
        ColorPuntoSobra.Rosa,
    )
    val amexFilaActual = LineaSobra(
        ConceptoSobra.Amex,
        "Lo que llevás en este resumen · cierra el ${fechaCorta(cierre)}",
        amexActual,
        TipoImporteSobra.Gasto,
        ColorPuntoSobra.Naranja,
    )
    val casaFila = LineaSobra(
        ConceptoSobra.Vivienda,
        "Alquiler y servicios",
        vivienda,
        TipoImporteSobra.Gasto,
        ColorPuntoSobra.Teal,
    )
    val cerrados = listOf(
        sueldoFila,
        LineaSobra(
            ConceptoSobra.Visa,
            "Resumen cerrado · vence el 11/12",
            729_564L,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Rosa,
        ),
        LineaSobra(
            ConceptoSobra.Amex,
            "Resumen cerrado · vence el 12/12",
            692_819L,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Naranja,
        ),
        casaFila,
        LineaSobra(
            ConceptoSobra.GastosNoTarjeta,
            inicioCiclo?.let { "Desde el ${fechaCorta(it)} · por ahora" }
                ?: "En este ciclo · por ahora",
            gastosDelCiclo,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Tinta,
        ),
        LineaSobra(
            ConceptoSobra.Reintegros,
            inicioCiclo?.let { "Lo que te devuelven desde el ${fechaCorta(it)}" }
                ?: "Lo que te devuelven en este ciclo",
            reintegro,
            TipoImporteSobra.Reintegro,
            ColorPuntoSobra.Lima,
        ),
    )
    return copy(
        estado = estado,
        hoy = if (estado == EstadoSobraSueldo.CambioDeCiclo) inicioCiclo ?: hoy else hoy,
        fechaCobro = if (estado == EstadoSobraSueldo.DiaDeCobro) hoy else null,
        sueldo = if (estado == EstadoSobraSueldo.SinSueldo) null else sueldo,
        vivienda = vivienda,
        lineasActuales = listOf(sueldoFila, visaFilaActual, amexFilaActual, casaFila),
        lineasCicloCerrado = cerrados,
        sobraSiguiente = when (estado) {
            EstadoSobraSueldo.SinSueldo -> null
            else -> main
        },
        sobraAnterior = if (estado == EstadoSobraSueldo.SinSueldo) null else anterior,
        gastosConocidos = 485_682L + 123_363L + vivienda,
    )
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

private fun fechaCorta(fecha: java.time.LocalDate): String =
    "${fecha.dayOfMonth.toString().padStart(2, '0')}/${fecha.monthValue.toString().padStart(2, '0')}"
