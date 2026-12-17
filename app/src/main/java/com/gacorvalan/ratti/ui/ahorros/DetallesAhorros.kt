package com.gacorvalan.ratti.ui.ahorros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTheme
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun DetalleColchon(
    resumen: ResumenAhorros,
    onVolver: () -> Unit,
) {
    val meta = resumen.metas.first { it.id == "COLCHON" }
    MarcoAhorros(encabezado = {
        NavAhorros(stringResource(R.string.ahorros_nav_colchon), onVolver)
    }) {
        HeroDeMeta(meta)
        resumen.historia.ritmo?.let { ritmo ->
            TarjetaClara {
                Text(
                    text = stringResource(R.string.ahorros_a_este_ritmo),
                    style = RattiType.overline,
                    color = RattiColor.Cobalt,
                )
                Text(
                    text = stringResource(R.string.ahorros_llegas, mesDeLlegada(ritmo.llegada)),
                    style = RattiType.sectionTitle,
                    color = RattiColor.Ink,
                )
                Text(
                    text = if (ritmo.meses == 1) {
                        stringResource(R.string.ahorros_ritmo_uno, pesosDe(ritmo.promedio))
                    } else {
                        stringResource(R.string.ahorros_ritmo, ritmo.meses, pesosDe(ritmo.promedio))
                    },
                    style = RattiType.pocketCaption,
                    color = RattiColor.Ink72,
                )
            }
        }
        TarjetaClara {
            Text(text = stringResource(R.string.ahorros_donde), style = RattiType.overline, color = RattiColor.Ink)
            Text(
                text = resumen.colchon.donde ?: stringResource(R.string.ahorros_donde_vacio),
                style = RattiType.sectionTitle,
                color = RattiColor.Ink,
            )
        }
        if (resumen.historia.aportes.isNotEmpty()) {
            TarjetaClara(separacion = 4.dp) {
                EncabezadoSeccion(
                    titulo = stringResource(R.string.ahorros_aportes),
                    detalle = stringResource(R.string.ahorros_mes_a_mes),
                )
                resumen.historia.aportes.forEach { FilaAporte(it) }
            }
        }
    }
}

@Composable
internal fun DetalleCasa(
    resumen: ResumenAhorros,
    onVolver: () -> Unit,
) {
    val meta = resumen.metas.first { it.id == "CASA" }
    val casa = resumen.casa
    MarcoAhorros(encabezado = {
        NavAhorros(stringResource(R.string.ahorros_nav_casa), onVolver)
    }) {
        HeroDeMeta(meta)
        TarjetaClara {
            Text(
                text = stringResource(R.string.ahorros_costo_y_resultado),
                style = RattiType.overline,
                color = RattiColor.Ink,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = stringResource(R.string.ahorros_costo), style = RattiType.overline, color = RattiColor.Ink)
                    Text(
                        text = casa.costo?.let(::dolares) ?: stringResource(R.string.ahorros_no_disponible),
                        style = RattiType.rowTitle,
                        color = RattiColor.Ink,
                    )
                }
                val enRojo = (casa.resultado ?: 0.0) < 0.0 && casa.porcentaje != null
                val color = if (enRojo) RattiColor.DangerDark else RattiColor.Ink
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = stringResource(R.string.ahorros_resultado), style = RattiType.overline, color = color)
                    Text(
                        text = casa.resultado?.let(::dolares) ?: stringResource(R.string.ahorros_no_disponible),
                        style = RattiType.rowTitle,
                        color = color,
                    )
                    casa.porcentaje?.let { vs ->
                        Text(
                            text = stringResource(R.string.ahorros_vs_costo_corto, porcentajeFirmado(vs)),
                            style = RattiType.pocketCaption,
                            color = color,
                        )
                    }
                }
            }
        }
        TarjetaClara(separacion = 4.dp) {
            val papeles = casa.cuotapartes?.let { papeles(it) }
            Text(
                text = if (papeles != null) {
                    stringResource(R.string.ahorros_papeles, papeles)
                } else {
                    stringResource(R.string.ahorros_sin_papeles)
                },
                style = RattiType.sobraLineaTitle,
                color = RattiColor.Ink,
            )
            Text(
                text = casa.metaUsd?.let { stringResource(R.string.ahorros_meta_casa, dolares(it)) }
                    ?: stringResource(R.string.ahorros_sin_meta_fija),
                style = RattiType.pocketCaption,
                color = RattiColor.Ink72,
            )
        }
        Text(
            text = stringResource(R.string.ahorros_sin_lotes),
            style = RattiType.meta,
            color = RattiColor.Ink72,
        )
    }
}

@Composable
internal fun DetalleDolares(
    resumen: ResumenAhorros,
    onFondo: (String) -> Unit,
    onVolver: () -> Unit,
) {
    val fondos = resumen.metas.filter { it.clase == ClaseMeta.Fondo || it.clase == ClaseMeta.Gustos }
    MarcoAhorros(encabezado = {
        NavAhorros(stringResource(R.string.ahorros_nav_dolares), onVolver)
    }) {
        HeroDolares(resumen.dolares)
        Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
            EncabezadoSeccion(
                titulo = stringResource(R.string.ahorros_tus_fondos),
                detalle = stringResource(R.string.ahorros_en_marcha, fondos.size),
            )
            GrillaMetas(fondos) { onFondo(it.id) }
        }
        Text(
            text = resumen.tipoCambio?.let { stringResource(R.string.ahorros_tc, tipoCambioTexto(it)) }
                ?: stringResource(R.string.ahorros_sin_tc),
            style = RattiType.meta,
            color = RattiColor.Ink72,
        )
    }
}

@Composable
internal fun DetalleFondo(
    resumen: ResumenAhorros,
    id: String,
    onVolver: () -> Unit,
) {
    val meta = resumen.metas.firstOrNull { it.id == id } ?: return
    MarcoAhorros(encabezado = {
        NavAhorros(meta.nombre, onVolver)
    }) {
        HeroDeMeta(meta)
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ColchonPreview() {
    RattiTheme {
        DetalleColchon(ejemploDiseno(), onVolver = {})
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CasaPreview() {
    RattiTheme {
        DetalleCasa(ejemploDiseno(), onVolver = {})
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun DolaresPreview() {
    RattiTheme {
        DetalleDolares(ejemploDiseno(), onFondo = {}, onVolver = {})
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun FondoPreview() {
    RattiTheme {
        DetalleFondo(ejemploDiseno(), id = "MUELAS", onVolver = {})
    }
}
