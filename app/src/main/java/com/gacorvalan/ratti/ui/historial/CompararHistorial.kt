package com.gacorvalan.ratti.ui.historial

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

private val Separador = androidx.compose.ui.graphics.Color(0xFFE7E2D8)

@Composable
internal fun CompararMeses(
    abierto: CicloHistorial,
    comparado: CicloHistorial,
    onVolver: () -> Unit,
    onCambiar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val comparacion = compararMeses(abierto, comparado)
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        NavComparar(onVolver = onVolver)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(
                    start = RattiSpace.screenMargin,
                    end = RattiSpace.screenMargin,
                    bottom = RattiSpace.contentBottom,
                ),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
        ) {
            Periodos(abierto = abierto, comparado = comparado, onCambiar = onCambiar)
            ResumenGasto(abierto = abierto, comparado = comparado, comparacion = comparacion)
            if (comparacion.mostrarAhorro) {
                BloqueAhorro(abierto = abierto, comparado = comparado, comparacion = comparacion)
            }
            Categorias(abierto = abierto, comparado = comparado, comparacion = comparacion)
        }
    }
}

@Composable
private fun NavComparar(onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(role = Role.Button, onClick = onVolver),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_nav_atras),
                contentDescription = stringResource(R.string.historial_volver),
                tint = RattiColor.Ink,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = stringResource(R.string.historial_comparar_nav),
            modifier = Modifier.weight(1f),
            style = RattiType.navTitle,
            color = RattiColor.Ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.size(44.dp))
    }
}

@Composable
private fun Periodos(
    abierto: CicloHistorial,
    comparado: CicloHistorial,
    onCambiar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = abierto.mes,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(RattiColor.Lime)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            style = RattiType.segment,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        Text(
            text = stringResource(R.string.historial_vs),
            style = RattiType.heroSubtitle,
            color = RattiColor.Ink,
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .height(32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RattiColor.Cream)
                .clickable(role = Role.Button, onClick = onCambiar)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = comparado.mes,
                modifier = Modifier.weight(1f),
                style = RattiType.segment,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.historial_cambiar),
                style = RattiType.tag,
                color = RattiColor.Cobalt,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ResumenGasto(
    abierto: CicloHistorial,
    comparado: CicloHistorial,
    comparacion: ComparacionMeses,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RattiColor.White)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.historial_gasto_total),
            style = RattiType.overline,
            color = RattiColor.Ink,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = textoDiferencia(comparacion.diferenciaGasto),
            style = RattiType.screenTitle,
            color = RattiColor.Cobalt,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = comparacion.fraseGasto,
            style = RattiType.pocketCaption,
            color = RattiColor.Ink,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Separador),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            ColumnaMes(
                nombre = abierto.mes,
                monto = pesos(abierto.gasto),
                modifier = Modifier.weight(1f),
            )
            ColumnaMes(
                nombre = comparado.mes,
                monto = pesos(comparado.gasto),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BloqueAhorro(
    abierto: CicloHistorial,
    comparado: CicloHistorial,
    comparacion: ComparacionMeses,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RattiColor.Lime)
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.historial_ahorro),
            style = RattiType.overline,
            color = RattiColor.Ink72,
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = textoDiferencia(comparacion.diferenciaAhorroArs),
                style = RattiType.screenTitle,
                color = RattiColor.Ink,
                maxLines = 1,
            )
            val usdc = comparacion.diferenciaAhorroUsdc
            if (usdc != null) {
                Text(
                    text = textoDiferenciaUsdc(usdc),
                    style = RattiType.tileBrand,
                    color = RattiColor.Ink,
                    maxLines = 1,
                )
            }
        }
        Text(
            text = comparacion.fraseAhorro,
            style = RattiType.pocketCaption,
            color = RattiColor.Ink,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(RattiColor.Ink.copy(alpha = 0.2f)),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
        ) {
            ColumnaAhorro(
                nombre = abierto.mes,
                monto = textoMonto(abierto.ahorro.ahorroArs, abierto.ahorro.ahorroUsdc),
                modifier = Modifier.weight(1f),
            )
            ColumnaAhorro(
                nombre = comparado.mes,
                monto = textoMonto(comparado.ahorro.ahorroArs, comparado.ahorro.ahorroUsdc),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Categorias(
    abierto: CicloHistorial,
    comparado: CicloHistorial,
    comparacion: ComparacionMeses,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RattiColor.White)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.historial_diferencia_categoria),
            style = RattiType.chartTitle,
            color = RattiColor.Ink,
        )
        if (comparacion.categorias.isEmpty()) {
            Text(
                text = stringResource(R.string.historial_sin_categorias),
                style = RattiType.pocketCaption,
                color = RattiColor.Ink72,
            )
            return
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Leyenda(color = RattiColor.Cobalt, texto = abierto.mes)
            Leyenda(color = RattiColor.Pink, texto = comparado.mes)
        }
        comparacion.categorias.forEachIndexed { indice, categoria ->
            if (indice > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Separador),
                )
            }
            FilaComparacion(abierto.mes, comparado.mes, categoria)
        }
    }
}

@Composable
private fun Leyenda(color: androidx.compose.ui.graphics.Color, texto: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = texto,
            style = RattiType.meta,
            color = RattiColor.Ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun FilaComparacion(
    mesAbierto: String,
    mesComparado: String,
    categoria: ComparacionCategoria,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = categoria.nombre,
                modifier = Modifier.weight(1f),
                style = RattiType.categoryAmount,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = textoDiferencia(categoria.diferencia),
                style = RattiType.meta.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = RattiColor.Ink,
                maxLines = 1,
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "$mesAbierto ${pesos(categoria.abierto)}",
                modifier = Modifier.weight(1f),
                style = RattiType.meta,
                color = RattiColor.Cobalt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$mesComparado ${pesos(categoria.comparado)}",
                style = RattiType.meta,
                color = RattiColor.Pink,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ColumnaMes(
    nombre: String,
    monto: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = nombre.uppercase(java.util.Locale.forLanguageTag("es-AR")),
            style = RattiType.editorialPill,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        Text(
            text = monto,
            style = RattiType.categoryAmount,
            color = RattiColor.Ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun ColumnaAhorro(
    nombre: String,
    monto: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = nombre.uppercase(java.util.Locale.forLanguageTag("es-AR")),
            style = RattiType.editorialPill,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        Text(
            text = monto,
            style = RattiType.segment,
            color = RattiColor.Ink,
            maxLines = 2,
        )
    }
}
