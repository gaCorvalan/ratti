package com.gacorvalan.ratti.ui.historial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

@Composable
internal fun TicketAhorro(
    ciclo: CicloHistorial,
    modifier: Modifier = Modifier,
) {
    val ticket = ticketDe(ciclo)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RattiColor.White)
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Text(
            text = stringResource(R.string.historial_ticket_titulo),
            style = RattiType.chartTitle,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        FilaTicket(
            etiqueta = stringResource(R.string.historial_ticket_sueldo),
            monto = ticket.sueldo,
            etiquetaFuerte = true,
        )
        FilaTicket(etiqueta = stringResource(R.string.historial_ticket_alquiler), monto = ticket.alquiler)
        FilaTicket(etiqueta = ticket.etiquetaTarjetas, monto = ticket.tarjetas)
        FilaTicket(
            etiqueta = stringResource(R.string.historial_ticket_imprevistos),
            monto = ticket.imprevistos,
        )
        FilaTicket(etiqueta = stringResource(R.string.historial_ticket_otros), monto = ticket.otros)
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(RattiColor.Ink),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (ticket.faltante) RattiColor.Pink else RattiColor.Lime)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ticket.etiquetaResultado,
                style = RattiType.categoryAmount,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = ticket.resultado,
                style = RattiType.ticketResultado,
                color = RattiColor.Ink,
                maxLines = 1,
            )
        }
        if (ticket.nota != null) {
            Text(
                text = ticket.nota,
                style = RattiType.heroSubtitle,
                color = RattiColor.Ink72,
            )
        }
    }
}

@Composable
private fun FilaTicket(
    etiqueta: String,
    monto: String,
    etiquetaFuerte: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = etiqueta,
            style = if (etiquetaFuerte) RattiType.categoryAmount else RattiType.balanceDetail,
            color = RattiColor.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = monto,
            style = RattiType.categoryAmount,
            color = RattiColor.Ink,
            maxLines = 1,
        )
    }
}
