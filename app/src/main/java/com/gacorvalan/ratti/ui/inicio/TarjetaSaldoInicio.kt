package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun TarjetaSaldoInicio(
    estado: EstadoInicio,
    modifier: Modifier = Modifier,
) {
    val excedido = estado.excedido
    val fondo = if (excedido) RattiColor.Danger else RattiColor.Cobalt
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(horizontal = RattiSpace.screenMargin)
                .fillMaxWidth()
                .clip(RoundedCornerShape(RattiRadius.balance))
                .background(fondo)
                .padding(RattiSpace.cardPadding),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (excedido) R.string.inicio_te_pasaste_del_tope
                        else R.string.inicio_te_quedan,
                    ),
                    style = RattiType.balanceLabel.copy(letterSpacing = 0.72.sp),
                    color = RattiColor.White,
                )
                EstadoSaldo(estado)
            }
            MontoQueEntra(
                texto = montoPrincipalSaldo(estado),
                estilo = RattiType.balanceAmount,
                color = RattiColor.White,
                maximo = 42.sp,
                minimo = 24.sp,
            )
            if (excedido) {
                Text(
                    text = stringResource(R.string.inicio_sin_margen_hasta, estado.cierre),
                    style = RattiType.balanceDetail,
                    color = RattiColor.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pesos(estado.porDia),
                        style = RattiType.balancePerDay,
                        color = RattiColor.Lime,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = stringResource(R.string.inicio_por_dia_hasta, estado.cierre),
                        style = RattiType.balanceDetail,
                        color = RattiColor.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            BarraSaldo(estado)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = textoPieGasto(estado),
                    modifier = Modifier.weight(1f),
                    style = RattiType.balanceFooter,
                    color = RattiColor.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        if (excedido) R.string.inicio_porcentaje_tope
                        else R.string.inicio_queda_porcentaje,
                        valorPiePorcentaje(estado),
                    ),
                    style = RattiType.balanceFooterStrong,
                    color = RattiColor.White,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun EstadoSaldo(estado: EstadoInicio) {
    val (icono, texto) = when {
        estado.excedido -> R.drawable.ic_saldo_pasado to R.string.inicio_pasado
        estado.bandaSaldo == BandaSaldo.Rojo -> R.drawable.ic_saldo_rojo to R.string.inicio_saldo_bajo
        estado.bandaSaldo == BandaSaldo.Naranja -> R.drawable.ic_saldo_naranja to R.string.inicio_atencion
        else -> R.drawable.ic_saldo_verde to R.string.inicio_vas_bien
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(RattiRadius.full))
            .background(RattiColor.Cream)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = stringResource(texto),
            style = RattiType.pill.copy(letterSpacing = 0.44.sp),
            color = RattiColor.Ink,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun BarraSaldo(estado: EstadoInicio) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(RattiRadius.full))
                .background(RattiColor.White28),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(if (estado.excedido) 1f else estado.fraccionRestante)
                .padding(vertical = 3.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(RattiRadius.full))
                .background(RattiColor.White),
        )
        if (!estado.excedido) {
            listOf(0.15f, 0.25f).forEach { marca ->
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = maxWidth * marca)
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(RattiColor.Lime),
                )
            }
        }
    }
}

@Composable
internal fun MontoQueEntra(
    texto: String,
    estilo: TextStyle,
    color: Color,
    maximo: TextUnit,
    minimo: TextUnit,
    modifier: Modifier = Modifier,
) {
    var tamano by remember(texto, maximo, minimo) { mutableStateOf(maximo) }
    val alto = estilo.lineHeight.value / estilo.fontSize.value
    Text(
        text = texto,
        modifier = modifier.fillMaxWidth(),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        style = estilo.copy(fontSize = tamano, lineHeight = tamano * alto),
        onTextLayout = { resultado ->
            if (resultado.hasVisualOverflow && tamano > minimo) {
                val siguiente = (tamano.value * 0.92f).coerceAtLeast(minimo.value)
                tamano = siguiente.sp
            }
        },
    )
}
