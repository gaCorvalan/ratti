package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType
import com.gacorvalan.ratti.ui.sobra.EsqueletoSobraSueldo

@Composable
internal fun InicioCargandoScreen(
    modifier: Modifier = Modifier,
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
        Column(
            modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Bloque(210.dp, 30.dp, RattiColor.Ink.copy(alpha = 0.1f), RattiRadius.skeleton)
            Bloque(180.dp, 22.dp, RattiColor.Ink.copy(alpha = 0.1f), RattiRadius.full)
        }

        Column(modifier = Modifier.padding(horizontal = RattiSpace.screenMargin)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(RattiRadius.balance))
                    .background(RattiColor.Cobalt.copy(alpha = 0.12f))
                    .padding(RattiSpace.cardPadding),
                verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                Bloque(90.dp, 14.dp, RattiColor.Cobalt.copy(alpha = 0.15f), RattiRadius.skeleton)
                Bloque(200.dp, 44.dp, RattiColor.Cobalt.copy(alpha = 0.15f), RattiRadius.skeleton)
                Bloque(220.dp, 22.dp, RattiColor.Cobalt.copy(alpha = 0.15f), RattiRadius.skeleton)
                Bloque(
                    altura = 10.dp,
                    color = RattiColor.Cobalt.copy(alpha = 0.15f),
                    radio = RattiRadius.full,
                    anchoCompleto = true,
                )
                Bloque(
                    altura = 14.dp,
                    color = RattiColor.Cobalt.copy(alpha = 0.15f),
                    radio = RattiRadius.skeleton,
                    anchoCompleto = true,
                )
            }
        }

        EsqueletoSobraSueldo(
            modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            TituloSkeleton(R.string.tus_tarjetas)
            LazyRow(
                contentPadding = PaddingValues(horizontal = RattiSpace.screenMargin),
                horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                items(2) {
                    Bloque(
                        ancho = 252.dp,
                        altura = 94.dp,
                        color = RattiColor.Ink.copy(alpha = 0.1f),
                        radio = 16.dp,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RattiSpace.screenMargin),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ultimos_consumos),
                    modifier = Modifier.weight(1f),
                    style = RattiType.chartTitle,
                    color = RattiColor.Ink,
                    maxLines = 1,
                )
                BotonVerTodos(onClick = {})
            }
            repeat(3) {
                FilaConsumoSkeleton()
            }
        }
    }
}

@Composable
private fun TituloSkeleton(stringId: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(horizontal = RattiSpace.screenMargin),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(stringId),
            style = RattiType.chartTitle,
            color = RattiColor.Ink,
        )
    }
}

@Composable
private fun FilaConsumoSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(71.dp)
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .padding(horizontal = RattiSpace.rowPadding),
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_esqueleto_circulo),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Bloque(110.dp, 14.dp, RattiColor.Ink.copy(alpha = 0.1f), RattiRadius.skeleton)
            Bloque(70.dp, 10.dp, RattiColor.Ink.copy(alpha = 0.1f), RattiRadius.skeleton)
        }
        Bloque(64.dp, 16.dp, RattiColor.Ink.copy(alpha = 0.1f), RattiRadius.skeleton)
    }
}

@Composable
private fun Bloque(
    ancho: Dp? = null,
    altura: Dp,
    color: androidx.compose.ui.graphics.Color,
    radio: Dp,
    anchoCompleto: Boolean = false,
) {
    Box(
        modifier = Modifier
            .then(
                when {
                    anchoCompleto -> Modifier.fillMaxWidth()
                    ancho != null -> Modifier.width(ancho)
                    else -> Modifier.fillMaxWidth()
                },
            )
            .height(altura)
            .clip(RoundedCornerShape(radio))
            .background(color),
    )
}
