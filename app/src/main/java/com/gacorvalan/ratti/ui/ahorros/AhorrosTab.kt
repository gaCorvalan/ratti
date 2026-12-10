package com.gacorvalan.ratti.ui.ahorros

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.inicio.CargaInicio
import com.gacorvalan.ratti.ui.inicio.InicioViewModel
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTabMetrics
import com.gacorvalan.ratti.ui.theme.RattiType

private const val RESUMEN = "resumen"
private const val COLCHON = "colchon"
private const val CASA = "casa"
private const val DOLARES = "dolares"

/**
 * Lee el [InicioViewModel] que arma [com.gacorvalan.ratti.RattiApp].
 * Cambiar a esta pestaña no vuelve a pedir la planilla.
 */
@Composable
internal fun AhorrosTab(
    inicio: InicioViewModel,
    email: String?,
) {
    val context = LocalContext.current
    var lugar by rememberSaveable { mutableStateOf(RESUMEN) }
    var volverA by rememberSaveable { mutableStateOf(RESUMEN) }
    LaunchedEffect(email) {
        if (email.isNullOrBlank()) {
            lugar = RESUMEN
            volverA = RESUMEN
        }
    }
    val carga = inicio.carga
    val enDetalle = carga is CargaInicio.Listo && lugar != RESUMEN
    BackHandler(enabled = enDetalle) {
        lugar = volverA
        volverA = RESUMEN
    }

    when (carga) {
        CargaInicio.SinSesion -> MarcoAhorros {
            TextoEstado(stringResource(R.string.ahorros_entrar))
        }
        CargaInicio.Cargando -> MarcoAhorros {
            Cargando()
        }
        is CargaInicio.Error -> MarcoAhorros {
            ErrorAhorros(carga.mensaje, onReintentar = { inicio.refrescar(context) })
        }
        is CargaInicio.Listo -> AhorrosListo(
            carga = carga,
            lugar = lugar,
            onAbrir = { destino, desde ->
                volverA = desde
                lugar = destino
            },
            onVolver = {
                lugar = volverA
                volverA = RESUMEN
            },
        )
    }
}

@Composable
private fun AhorrosListo(
    carga: CargaInicio.Listo,
    lugar: String,
    onAbrir: (String, String) -> Unit,
    onVolver: () -> Unit,
) {
    val resumen = resumenDe(carga.finanzas.ahorros, carga.finanzas.tipoCambio)
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    var memoria by remember { mutableStateOf(MemoriaHitos()) }
    var lista by remember { mutableStateOf(false) }
    var anuncio by remember { mutableStateOf<ClaveHito?>(null) }
    LaunchedEffect(Unit) {
        memoria = leerMemoriaHitos(appContext)
        lista = true
    }
    val claves = resumen.hitosAlcanzados
    LaunchedEffect(lista, claves) {
        if (!lista) return@LaunchedEffect
        val decision = decidirFestejo(memoria, claves)
        if (decision.mostrar != null) anuncio = decision.mostrar
        if (decision.memoria != memoria) {
            memoria = decision.memoria
            guardarMemoriaHitos(appContext, decision.memoria)
        }
    }
    when (lugar) {
        COLCHON -> DetalleColchon(resumen, onVolver)
        CASA -> DetalleCasa(resumen, onVolver)
        DOLARES -> DetalleDolares(
            resumen = resumen,
            onFondo = { onAbrir("fondo:$it", DOLARES) },
            onVolver = onVolver,
        )
        else -> if (lugar.startsWith("fondo:")) {
            DetalleFondo(resumen, lugar.removePrefix("fondo:"), onVolver)
        } else {
            AhorrosScreen(
                resumen = resumen,
                onColchon = { onAbrir(COLCHON, RESUMEN) },
                onCasa = { onAbrir(CASA, RESUMEN) },
                onDolares = { onAbrir(DOLARES, RESUMEN) },
                onFondo = { onAbrir("fondo:$it", RESUMEN) },
                festejo = anuncio,
                aviso = carga.aviso,
            )
        }
    }
}

@Composable
private fun Cargando() {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        CircularProgressIndicator(
            modifier = Modifier.size(RattiTabMetrics.icon),
            color = RattiColor.Cobalt,
            strokeWidth = RattiRadius.track,
        )
        TextoEstado(stringResource(R.string.leyendo_planilla))
    }
}

@Composable
private fun ErrorAhorros(
    mensaje: String,
    onReintentar: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        TextoEstado(mensaje)
        Text(
            text = stringResource(R.string.reintentar),
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onReintentar,
            ),
            style = RattiType.link,
            color = RattiColor.Cobalt,
        )
    }
}

@Composable
private fun TextoEstado(texto: String) {
    Text(
        text = texto,
        style = RattiType.pocketCaption,
        color = RattiColor.Ink,
    )
}
