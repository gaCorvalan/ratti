package com.gacorvalan.ratti.ui.categoria

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor

/**
 * `Ratti / Icono de categoría` (`1003:125`).
 * Círculo 46 con el glifo de 22 centrado. El genérico suma el borde Ink al 14 %.
 */
@Composable
internal fun IconoCategoria(
    categoria: CategoriaGasto,
    modifier: Modifier = Modifier,
) {
    val apariencia = aparienciaDe(categoria)
    Box(
        modifier = modifier
            .size(46.dp)
            .background(apariencia.fondo, CircleShape)
            .then(
                if (apariencia.borde) {
                    Modifier.border(1.5.dp, RattiColor.Ink14, CircleShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(apariencia.icono),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )
    }
}

private data class Apariencia(
    val fondo: Color,
    val icono: Int,
    val borde: Boolean = false,
)

private fun aparienciaDe(categoria: CategoriaGasto): Apariencia = when (categoria) {
    CategoriaGasto.Super -> Apariencia(RattiColor.Lime, R.drawable.ic_cat_super)
    CategoriaGasto.Transporte -> Apariencia(RattiColor.Tangerine, R.drawable.ic_cat_transporte)
    CategoriaGasto.ComidaFuera -> Apariencia(RattiColor.Pink, R.drawable.ic_cat_comida)
    CategoriaGasto.Suscripciones -> Apariencia(RattiColor.Cobalt, R.drawable.ic_cat_suscripciones)
    CategoriaGasto.Ocio -> Apariencia(RattiColor.Ocio, R.drawable.ic_cat_ocio)
    CategoriaGasto.CasaHogar -> Apariencia(RattiColor.Teal, R.drawable.ic_cat_casa)
    CategoriaGasto.Mascotas -> Apariencia(RattiColor.Mascotas, R.drawable.ic_cat_mascotas)
    CategoriaGasto.Salud -> Apariencia(RattiColor.Salud, R.drawable.ic_cat_salud)
    CategoriaGasto.Fijos -> Apariencia(RattiColor.Ink, R.drawable.ic_cat_fijos)
    CategoriaGasto.Extraordinario -> Apariencia(RattiColor.Extraordinario, R.drawable.ic_cat_extraordinario)
    CategoriaGasto.Otros -> Apariencia(RattiColor.Otros, R.drawable.ic_cat_otros)
    CategoriaGasto.Generico -> Apariencia(RattiColor.White, R.drawable.ic_cat_generico, borde = true)
}
