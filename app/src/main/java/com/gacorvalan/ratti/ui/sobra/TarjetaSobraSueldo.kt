package com.gacorvalan.ratti.ui.sobra

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun TarjetaSobraSueldo(
    vista: SobraSueldoVista,
    modifier: Modifier = Modifier,
    estadoForzado: EstadoSobraSueldo? = null,
    alAbrir: (() -> Unit)? = null,
    mostrarPie: Boolean = true,
) {
    val estado = estadoForzado ?: vista.estado
    val descripcionAccion = if (alAbrir != null) {
        stringResource(R.string.sobra_detalle_abrir)
    } else {
        null
    }
    if (estado == EstadoSobraSueldo.Cargando) {
        EsqueletoSobraSueldo(modifier)
        return
    }

    val sinSueldo = estado == EstadoSobraSueldo.SinSueldo
    val datoIncompleto = estado == EstadoSobraSueldo.DatoIncompleto
    val enRojo = estado == EstadoSobraSueldo.EnRojo
    val alCobrar = estado == EstadoSobraSueldo.DiaDeCobro
    val montoPrincipal = vista.sobraSiguiente
    val chips = when (estado) {
        EstadoSobraSueldo.CambioDeCiclo, EstadoSobraSueldo.EnRojo -> R.string.sobra_chip_ejemplo
        EstadoSobraSueldo.SinSueldo, EstadoSobraSueldo.DatoIncompleto -> R.string.sobra_chip_falta_dato
        else -> R.string.sobra_chip_estimado
    }
    val etiqueta = if (enRojo) {
        R.string.sobra_titulo_falta
    } else {
        R.string.sobra_titulo
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.balance))
            .background(RattiColor.Ink)
            .then(
                if (alAbrir != null) {
                    Modifier
                        .semantics { contentDescription = descripcionAccion.orEmpty() }
                        .clickable(role = Role.Button, onClick = alAbrir)
                } else {
                    Modifier
                },
            )
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(etiqueta),
                style = RattiType.captionBold.copy(letterSpacing = 0.66.sp),
                color = RattiColor.Cream.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(chips),
                modifier = Modifier
                    .clip(RoundedCornerShape(RattiRadius.full))
                    .background(colorChip(estado))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = RattiType.captionBold.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.44.sp,
                ),
                color = RattiColor.Ink,
                maxLines = 1,
            )
        }

        Text(
            text = when {
                sinSueldo -> stringResource(R.string.sobra_falta_sueldo)
                datoIncompleto -> stringResource(R.string.sobra_falta_otro_dato)
                montoPrincipal != null -> pesos(montoPrincipal)
                else -> stringResource(R.string.sobra_falta_otro_dato)
            },
            style = if (sinSueldo || datoIncompleto) {
                RattiType.sobraAmountSmall
            } else {
                RattiType.sobraAmount
            },
            color = when {
                enRojo -> RattiColor.Pink
                sinSueldo || datoIncompleto -> RattiColor.Cream
                else -> RattiColor.Lime
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = when {
                sinSueldo -> stringResource(R.string.sobra_sin_sueldo_descripcion)
                datoIncompleto -> stringResource(R.string.sobra_dato_incompleto_descripcion)
                enRojo -> stringResource(R.string.sobra_rojo_descripcion, vista.mesSiguiente)
                estado == EstadoSobraSueldo.CambioDeCiclo -> stringResource(
                    R.string.sobra_cambio_ciclo_descripcion,
                    vista.mesSiguiente,
                    fecha(vista.inicioCiclo),
                )
                else -> stringResource(R.string.sobra_descripcion, vista.mesSiguiente)
            },
            style = RattiType.sobraDescripcion,
            color = RattiColor.Cream.copy(alpha = 0.85f),
        )

        if (!sinSueldo && !datoIncompleto && montoPrincipal != null) {
            BarraSobra(vista)
            ReferenciasSobra()
        }

        if (mostrarPie) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RattiColor.Cream.copy(alpha = 0.15f)),
            )
            PieSobra(vista, estado)
        }
    }
}

@Composable
private fun BarraSobra(vista: SobraSueldoVista) {
    val sueldo = vista.sueldo?.takeIf { it > 0 } ?: return
    val visa = vista.lineasActuales
        .firstOrNull { it.concepto == ConceptoSobra.Visa }
        ?.importe ?: 0L
    val amex = vista.lineasActuales
        .firstOrNull { it.concepto == ConceptoSobra.Amex }
        ?.importe ?: 0L
    val casa = vista.vivienda ?: 0L
    val gastos = visa + amex + casa
    val sobra = (sueldo - gastos).coerceAtLeast(0L)
    val divisor = maxOf(sueldo, gastos).coerceAtLeast(1L).toFloat()
    val segmentos = listOf(
        visa to RattiColor.Pink,
        amex to RattiColor.Tangerine,
        casa to RattiColor.Teal,
        sobra to RattiColor.Lime,
    ).filter { it.first > 0L }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(RattiRadius.track)),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        segmentos.forEach { (monto, color) ->
            Box(
                modifier = Modifier
                    .weight((monto / divisor).coerceAtLeast(0.001f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(RattiRadius.track))
                    .background(color),
            )
        }
    }
}

@Composable
private fun ReferenciasSobra() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReferenciaSobra(R.string.sobra_visa, RattiColor.Pink, R.drawable.ic_swatch_pink)
        ReferenciaSobra(R.string.sobra_amex, RattiColor.Tangerine, R.drawable.ic_swatch_tangerine)
        ReferenciaSobra(R.string.sobra_vivienda_corta, RattiColor.Teal, R.drawable.ic_swatch_teal)
        ReferenciaSobra(R.string.sobra_te_sobra, RattiColor.Lime, R.drawable.ic_swatch_lime)
    }
}

@Composable
private fun ReferenciaSobra(
    texto: Int,
    color: Color,
    icono: Int? = null,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Image(
                painter = painterResource(icono),
                contentDescription = null,
                modifier = Modifier.size(8.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
        Text(
            text = stringResource(texto),
            style = RattiType.sobraReferencia,
            color = RattiColor.Cream.copy(alpha = 0.75f),
            maxLines = 1,
        )
    }
}

@Composable
private fun PieSobra(
    vista: SobraSueldoVista,
    estado: EstadoSobraSueldo,
) {
    val sinSueldo = estado == EstadoSobraSueldo.SinSueldo
    val alCobrar = estado == EstadoSobraSueldo.DiaDeCobro
    val texto = when {
        sinSueldo -> vista.gastosConocidos?.let {
            stringResource(R.string.sobra_pie_gastos_conocidos, pesos(it))
        } ?: stringResource(R.string.sobra_pie_gastos_sin_total)
        alCobrar -> vista.sobraAnterior?.let {
            stringResource(R.string.sobra_pie_hoy_cobras, pesos(it))
        } ?: stringResource(R.string.sobra_pie_hoy_cobras_sin_total)
        else -> vista.sobraAnterior?.let {
            vista.fechaCobro?.let { diaCobro ->
                stringResource(
                    R.string.sobra_pie_mes_con_fecha,
                    fecha(diaCobro),
                    pesos(it),
                )
            } ?: stringResource(R.string.sobra_pie_mes, vista.mesActual, pesos(it))
        } ?: stringResource(R.string.sobra_pie_ver_detalle)
    }
    val subtitulo = when {
        sinSueldo -> stringResource(R.string.sobra_pie_sin_sueldo_detalle)
        alCobrar -> stringResource(
            R.string.sobra_pie_cobro_detalle,
            vista.fechaCobro?.let(::fecha) ?: vista.mesActual,
            vista.mesActual,
        )
        estado == EstadoSobraSueldo.EnRojo -> stringResource(R.string.sobra_pie_rojo_detalle)
        estado == EstadoSobraSueldo.CambioDeCiclo -> stringResource(
            R.string.sobra_pie_cambio_detalle,
            vista.mesActual,
        )
        else -> stringResource(R.string.sobra_pie_detalle)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = texto,
                style = RattiType.sobraPie,
                color = if (alCobrar) RattiColor.Lime else RattiColor.Cream,
            )
            Text(
                text = subtitulo,
                style = RattiType.sobraPieDetalle,
                color = RattiColor.Cream.copy(alpha = 0.7f),
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_bolsillo),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = RattiColor.Cream,
        )
    }
}

@Composable
internal fun EsqueletoSobraSueldo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.balance))
            .background(RattiColor.Ink)
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BloqueSobra(160.dp, 12.dp)
            BloqueSobra(70.dp, 20.dp)
        }
        BloqueSobra(200.dp, 44.dp)
        BloqueSobra(280.dp, 14.dp)
        BloqueSobra(null, 10.dp, completo = true)
        BloqueSobra(240.dp, 14.dp)
    }
}

@Composable
private fun BloqueSobra(
    ancho: androidx.compose.ui.unit.Dp?,
    alto: androidx.compose.ui.unit.Dp,
    completo: Boolean = false,
) {
    Box(
        modifier = Modifier
            .then(
                when {
                    completo -> Modifier.fillMaxWidth()
                    ancho != null -> Modifier.width(ancho)
                    else -> Modifier
                },
            )
            .height(alto)
            .clip(RoundedCornerShape(RattiRadius.skeleton))
            .background(RattiColor.Cream.copy(alpha = 0.14f)),
    )
}

private fun colorChip(estado: EstadoSobraSueldo): Color = when (estado) {
    EstadoSobraSueldo.CambioDeCiclo -> RattiColor.Lime
    EstadoSobraSueldo.EnRojo -> RattiColor.Pink
    EstadoSobraSueldo.SinSueldo, EstadoSobraSueldo.DatoIncompleto -> RattiColor.Tangerine
    else -> RattiColor.Cream
}

private fun fecha(fecha: java.time.LocalDate): String =
    "${fecha.dayOfMonth.toString().padStart(2, '0')}/${fecha.monthValue.toString().padStart(2, '0')}"
