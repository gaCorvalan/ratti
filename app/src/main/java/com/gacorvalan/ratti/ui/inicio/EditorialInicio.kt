package com.gacorvalan.ratti.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType
import java.util.Locale

@Composable
internal fun EditorialInicio(
    estado: EstadoInicio,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RattiSpace.screenMargin),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Text(
            text = estado.saludo,
            style = RattiType.brand,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        Text(
            text = stringResource(
                R.string.inicio_ciclo_pildora,
                estado.mes.uppercase(Locale.forLanguageTag("es-AR")),
                estado.cierre,
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(RattiRadius.full))
                .background(RattiColor.Ink)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            style = RattiType.pill.copy(letterSpacing = 0.44.sp),
            color = RattiColor.Cream,
        )
    }
}
