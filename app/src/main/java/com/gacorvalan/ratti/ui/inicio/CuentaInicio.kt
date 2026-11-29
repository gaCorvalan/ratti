package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun CuentaInicio(
    onSalir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RattiSpace.screenMargin),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Text(
            text = stringResource(R.string.inicio_tu_cuenta),
            style = RattiType.chartTitle,
            color = RattiColor.Ink,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(RattiColor.White)
                .padding(4.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(RattiRadius.full))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onSalir,
                )
                .padding(horizontal = RattiSpace.rowPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_salir),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.inicio_salir_de_ratti),
                style = RattiType.accountLabel.copy(letterSpacing = 0.48.sp),
                color = RattiColor.Ink,
            )
        }
        Text(
            text = stringResource(R.string.inicio_solo_lectura),
            style = RattiType.accountNote,
            color = RattiColor.Ink60,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ConfirmacionSalir(
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onCancelar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = RattiColor.White,
        contentColor = RattiColor.Ink,
        scrimColor = RattiColor.Ink.copy(alpha = 0.5f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(RattiColor.Ink.copy(alpha = 0.2f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RattiSpace.screenMargin)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
        ) {
            Text(
                text = stringResource(R.string.inicio_cerrar_sesion_titulo),
                style = RattiType.sheetTitle,
                color = RattiColor.Ink,
            )
            Text(
                text = stringResource(R.string.inicio_cerrar_sesion_detalle),
                style = RattiType.sheetBody,
                color = RattiColor.Ink.copy(alpha = 0.8f),
            )
            BotonHoja(
                texto = stringResource(R.string.inicio_cerrar_sesion_confirmar),
                oscuro = true,
                onClick = onConfirmar,
            )
            BotonHoja(
                texto = stringResource(R.string.inicio_cerrar_sesion_cancelar),
                oscuro = false,
                onClick = onCancelar,
            )
        }
    }
}

@Composable
private fun BotonHoja(
    texto: String,
    oscuro: Boolean,
    onClick: () -> Unit,
) {
    val forma = RoundedCornerShape(RattiRadius.full)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(forma)
            .then(
                if (oscuro) {
                    Modifier.background(RattiColor.Ink)
                } else {
                    Modifier
                        .background(RattiColor.White)
                        .border(2.dp, RattiColor.Ink, forma)
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto,
            style = RattiType.sheetButton,
            color = if (oscuro) RattiColor.Cream else RattiColor.Ink,
        )
    }
}
