package com.gacorvalan.ratti.ui.historial

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

private val ScrimHoja = Color(0x6B101013)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HojaElegirMes(
    ciclos: List<CicloHistorial>,
    elegidoId: String,
    onElegir: (String) -> Unit,
    onCerrar: () -> Unit,
) {
    Hoja(
        onCerrar = onCerrar,
        contenido = {
            EncabezadoHoja(
                sobrelinea = stringResource(R.string.historial_ir_otro_mes),
                titulo = stringResource(R.string.historial_elegi_mes),
                ayuda = stringResource(R.string.historial_elegi_mes_ayuda),
            )
            Column(
                modifier = Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                ciclos.forEach { ciclo ->
                    FilaMes(
                        ciclo = ciclo,
                        elegido = ciclo.id == elegidoId,
                        onClick = { onElegir(ciclo.id) },
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HojaElegirComparacion(
    ciclos: List<CicloHistorial>,
    referencia: CicloHistorial,
    elegidoId: String,
    onConfirmar: (String) -> Unit,
    onCerrar: () -> Unit,
) {
    var borrador by rememberSaveable(elegidoId) { mutableStateOf(elegidoId) }
    val opciones = ciclos.filter { it.id != referencia.id }
    Hoja(
        onCerrar = onCerrar,
        contenido = {
            EncabezadoHoja(
                sobrelinea = stringResource(R.string.historial_comparar_con),
                titulo = stringResource(R.string.historial_elegi_otro_mes),
                ayuda = stringResource(R.string.historial_referencia, referencia.mes),
            )
            Column(
                modifier = Modifier
                    .heightIn(max = 272.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                opciones.forEach { ciclo ->
                    FilaParaComparar(
                        ciclo = ciclo,
                        elegido = ciclo.id == borrador,
                        onClick = { borrador = ciclo.id },
                    )
                }
            }
            Text(
                text = stringResource(R.string.historial_ver_comparacion),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(RattiRadius.row))
                    .background(RattiColor.Cobalt)
                    .clickable(role = Role.Button) { onConfirmar(borrador) }
                    .padding(vertical = 16.dp),
                style = RattiType.verTodos,
                color = RattiColor.White,
                textAlign = TextAlign.Center,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Hoja(
    onCerrar: () -> Unit,
    contenido: @Composable () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = RattiColor.White,
        contentColor = RattiColor.Ink,
        scrimColor = ScrimHoja,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(40.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(RattiColor.Ink),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = RattiSpace.screenMargin)
                .padding(top = 17.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            contenido()
        }
    }
}

@Composable
private fun EncabezadoHoja(
    sobrelinea: String,
    titulo: String,
    ayuda: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = sobrelinea,
            style = RattiType.overline,
            color = RattiColor.Ink,
        )
        Text(
            text = titulo,
            style = RattiType.sectionTitle,
            color = RattiColor.Ink,
        )
        Text(
            text = ayuda,
            style = RattiType.pocketCaption,
            color = RattiColor.Ink,
        )
    }
}

@Composable
private fun FilaParaComparar(
    ciclo: CicloHistorial,
    elegido: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(if (elegido) RattiColor.Lime else RattiColor.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = ciclo.mes,
            modifier = Modifier.weight(1f),
            style = RattiType.monthAmount,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        Text(
            text = pesos(ciclo.gasto),
            style = RattiType.categoryAmount,
            color = RattiColor.Ink,
            maxLines = 1,
        )
        if (elegido) {
            Text(
                text = "✓",
                modifier = Modifier.padding(start = 12.dp),
                style = RattiType.categoryAmount,
                color = RattiColor.Cobalt,
            )
        }
    }
}

@Composable
internal fun ElegirMesCaptura(
    ciclos: List<CicloHistorial>,
    elegidoId: String,
) {
    MarcoHoja {
        EncabezadoHoja(
            sobrelinea = stringResource(R.string.historial_ir_otro_mes),
            titulo = stringResource(R.string.historial_elegi_mes),
            ayuda = stringResource(R.string.historial_elegi_mes_ayuda),
        )
        Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
            ciclos.forEach { ciclo ->
                FilaMes(
                    ciclo = ciclo,
                    elegido = ciclo.id == elegidoId,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
internal fun ElegirComparacionCaptura(
    ciclos: List<CicloHistorial>,
    referencia: CicloHistorial,
    elegidoId: String,
) {
    MarcoHoja {
        EncabezadoHoja(
            sobrelinea = stringResource(R.string.historial_comparar_con),
            titulo = stringResource(R.string.historial_elegi_otro_mes),
            ayuda = stringResource(R.string.historial_referencia, referencia.mes),
        )
        Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
            ciclos.filter { it.id != referencia.id }.forEach { ciclo ->
                FilaParaComparar(
                    ciclo = ciclo,
                    elegido = ciclo.id == elegidoId,
                    onClick = {},
                )
            }
        }
        Text(
            text = stringResource(R.string.historial_ver_comparacion),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(RattiRadius.row))
                .background(RattiColor.Cobalt)
                .padding(vertical = 16.dp),
            style = RattiType.verTodos,
            color = RattiColor.White,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MarcoHoja(contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScrimHoja),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(RattiColor.White)
                .padding(horizontal = RattiSpace.screenMargin)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(RattiColor.Ink),
            )
            contenido()
        }
    }
}
