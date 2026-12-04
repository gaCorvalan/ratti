package com.gacorvalan.ratti.ui.sobra

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType
import java.time.LocalDate

@Composable
internal fun DetalleSobraSueldoScreen(
    vista: SobraSueldoVista,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RattiColor.Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        NavSobraSueldo(onVolver)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = RattiSpace.screenMargin,
                    end = RattiSpace.screenMargin,
                    top = RattiSpace.sectionInner,
                    bottom = 120.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
        ) {
            TarjetaSobraSueldo(
                vista = vista,
                mostrarPie = false,
            )
            SeccionCuenta(
                titulo = rotuloMayusculas(
                    stringResource(R.string.sobra_seccion_siguiente),
                    vista.mesSiguiente,
                ),
                lineas = vista.lineasActuales,
                total = vista.sobraSiguiente,
                resumenPrincipal = true,
                etiquetaSueldo = stringResource(R.string.sobra_linea_sueldo_mes, vista.mesSiguiente),
            )
            SeccionCuenta(
                titulo = tituloSueldoAnterior(
                    vista,
                    stringResource(R.string.sobra_seccion_anterior_con_fecha),
                    stringResource(R.string.sobra_seccion_anterior),
                ),
                lineas = vista.lineasCicloCerrado,
                total = vista.sobraAnterior,
                resumenPrincipal = false,
                etiquetaSueldo = etiquetaSueldoAnterior(vista),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(
                        R.string.sobra_nota_datos,
                        vista.fechaActualizacion,
                    ),
                    style = RattiType.meta,
                    color = RattiColor.Ink72,
                )
                Text(
                    text = stringResource(R.string.sobra_nota_alcance),
                    style = RattiType.meta,
                    color = RattiColor.Ink72,
                )
            }
        }
    }
}

@Composable
private fun NavSobraSueldo(onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onVolver),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_nav_atras),
                contentDescription = stringResource(R.string.volver),
                tint = RattiColor.Ink,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = stringResource(R.string.sobra_titulo_pantalla),
            modifier = Modifier.weight(1f),
            style = RattiType.navTitle,
            color = RattiColor.Ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.size(44.dp))
    }
}

@Composable
private fun SeccionCuenta(
    titulo: String,
    lineas: List<LineaSobra>,
    total: Long?,
    resumenPrincipal: Boolean,
    etiquetaSueldo: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        Text(
            text = titulo,
            style = RattiType.sobraOverline.copy(letterSpacing = 0.44.sp),
            color = RattiColor.Ink,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RattiRadius.row))
                .background(RattiColor.White)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            lineas.forEach { linea ->
                FilaSobra(
                    linea = linea,
                    etiqueta = if (linea.concepto == ConceptoSobra.Sueldo) etiquetaSueldo else null,
                )
            }
            TotalSobra(total, resumenPrincipal)
        }
    }
}

@Composable
private fun FilaSobra(
    linea: LineaSobra,
    etiqueta: String?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(linea.color.color()),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = etiqueta ?: stringResource(linea.concepto.recurso()),
                style = RattiType.sobraLineaTitle,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = linea.detalle,
                style = RattiType.sobraLineaDetalle,
                color = RattiColor.Ink.copy(alpha = 0.6f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = linea.importe?.let { importeSobra(it, linea.tipo) }
                ?: stringResource(R.string.sobra_importe_no_disponible),
            style = RattiType.sobraLineaImporte,
            color = RattiColor.Ink,
            textAlign = TextAlign.End,
            maxLines = 1,
        )
    }
}

@Composable
private fun TotalSobra(
    total: Long?,
    resumenPrincipal: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (resumenPrincipal) RattiColor.Lime else RattiColor.Cream)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                when {
                    total == null -> R.string.sobra_total_incompleto
                    resumenPrincipal -> R.string.sobra_total_siguiente
                    else -> R.string.sobra_total_anterior
                },
            ),
            style = RattiType.sobraTotal,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        if (total != null) {
            Text(
                text = pesos(total),
                style = RattiType.sobraLineaImporte,
                color = RattiColor.Ink,
                maxLines = 1,
            )
        }
    }
}

private fun tituloSueldoAnterior(
    vista: SobraSueldoVista,
    conFecha: String,
    sinFecha: String,
): String {
    val cobro = vista.fechaCobro
    return if (cobro != null) {
        rotuloMayusculas(conFecha, fechaCorta(cobro), vista.mesActual)
    } else {
        rotuloMayusculas(sinFecha, vista.mesActual, vista.mesActual)
    }
}

@Composable
private fun etiquetaSueldoAnterior(vista: SobraSueldoVista): String =
    vista.fechaCobro?.let {
        stringResource(R.string.sobra_linea_sueldo_fecha, fechaCorta(it))
    } ?: stringResource(R.string.sobra_linea_sueldo_mes, vista.mesActual)

private fun ConceptoSobra.recurso(): Int = when (this) {
    ConceptoSobra.Sueldo -> R.string.sobra_linea_sueldo
    ConceptoSobra.Visa -> R.string.sobra_visa
    ConceptoSobra.Amex -> R.string.sobra_amex
    ConceptoSobra.TarjetasYGastos -> R.string.sobra_tarjetas_y_gastos
    ConceptoSobra.Vivienda -> R.string.sobra_vivienda
    ConceptoSobra.GastosNoTarjeta -> R.string.sobra_gastos_no_tarjeta
    ConceptoSobra.Reintegros -> R.string.sobra_reintegros
}

private fun ColorPuntoSobra.color() = when (this) {
    ColorPuntoSobra.Cobalto -> RattiColor.Cobalt
    ColorPuntoSobra.Rosa -> RattiColor.Pink
    ColorPuntoSobra.Naranja -> RattiColor.Tangerine
    ColorPuntoSobra.Teal -> RattiColor.Teal
    ColorPuntoSobra.Tinta -> RattiColor.Ink
    ColorPuntoSobra.Lima -> RattiColor.Lime
}

@Composable
private fun importeSobra(
    importe: Long,
    tipo: TipoImporteSobra,
): String {
    val prefijo = when (tipo) {
        TipoImporteSobra.Ingreso -> "+"
        TipoImporteSobra.Gasto -> "−"
        TipoImporteSobra.Reintegro -> "+"
    }
    return prefijo + pesos(importe)
}

private fun fechaCorta(fecha: LocalDate): String =
    "${fecha.dayOfMonth.toString().padStart(2, '0')}/${fecha.monthValue.toString().padStart(2, '0')}"
