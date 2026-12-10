package com.gacorvalan.ratti.ui.ahorros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTheme
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun AhorrosScreen(
    resumen: ResumenAhorros,
    onColchon: () -> Unit,
    onCasa: () -> Unit,
    onDolares: () -> Unit,
    onFondo: (String) -> Unit,
    festejo: ClaveHito? = null,
    aviso: String? = null,
) {
    MarcoAhorros {
        if (aviso != null) {
            Text(text = aviso, style = RattiType.meta, color = RattiColor.DangerDark)
        }
        HeroTotalNuevo(resumen)
        festejo?.let { hito ->
            val nombre = resumen.metas.firstOrNull { it.id == hito.metaId }?.nombre ?: hito.metaId
            BannerAhorros(
                fondo = RattiColor.Pink,
                icono = "!",
                titulo = stringResource(R.string.ahorros_hito_titulo, nombre, hito.porcentaje),
                detalle = stringResource(R.string.ahorros_hito_detalle),
            )
        }
        if (resumen.dolares.sinAsignar > 0.0) {
            BannerAhorros(
                fondo = RattiColor.Lime,
                icono = "?",
                titulo = stringResource(
                    R.string.ahorros_sin_fondo_titulo,
                    dolaresCortos(resumen.dolares.sinAsignar),
                ),
                detalle = stringResource(R.string.ahorros_sin_fondo_detalle),
                onClick = onDolares,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
            EncabezadoSeccion(
                titulo = stringResource(R.string.ahorros_tus_metas),
                detalle = stringResource(R.string.ahorros_en_marcha, resumen.metas.size),
            )
            GrillaMetas(resumen.metas) { meta ->
                when (meta.clase) {
                    ClaseMeta.Colchon -> onColchon()
                    ClaseMeta.Casa -> onCasa()
                    ClaseMeta.Fondo, ClaseMeta.Gustos -> onFondo(meta.id)
                }
            }
        }
    }
}

@Composable
internal fun EncabezadoSeccion(titulo: String, detalle: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = titulo, style = RattiType.overline, color = RattiColor.Ink)
        Text(
            text = detalle,
            modifier = Modifier.weight(1f),
            style = RattiType.heroSubtitle,
            color = RattiColor.Ink72,
            textAlign = TextAlign.End,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun AhorrosPreview() {
    RattiTheme {
        AhorrosScreen(
            resumen = ejemploDiseno(),
            onColchon = {},
            onCasa = {},
            onDolares = {},
            onFondo = {},
            festejo = ClaveHito("MUELAS", 25),
        )
    }
}
