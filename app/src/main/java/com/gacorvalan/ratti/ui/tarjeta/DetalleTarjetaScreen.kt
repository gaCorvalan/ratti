package com.gacorvalan.ratti.ui.tarjeta

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.datos.PlanillaRepositorio
import com.gacorvalan.ratti.ui.inicio.CargaInicio
import com.gacorvalan.ratti.ui.inicio.ColorConsumo
import com.gacorvalan.ratti.ui.inicio.ColorTarjeta
import com.gacorvalan.ratti.ui.inicio.InicioViewModel
import com.gacorvalan.ratti.ui.inicio.idTarjeta
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTheme
import com.gacorvalan.ratti.ui.theme.RattiType
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged

private data class TarjetaEnPantalla(
    val id: String,
    val marca: String,
    val detalle: DetalleTarjeta,
)

private val OrdenesSaver = listSaver<Map<String, String>, String>(
    save = { mapa -> mapa.flatMap { (clave, valor) -> listOf(clave, valor) } },
    restore = { guardado ->
        guardado.chunked(2).mapNotNull { par ->
            if (par.size == 2) par[0] to par[1] else null
        }.toMap()
    },
)

@Composable
internal fun TarjetasScreen(
    tarjetaId: String?,
    pestana: PestanaTarjeta,
    onPestana: (PestanaTarjeta) -> Unit,
    onTarjetaVisible: (String) -> Unit,
    inicio: InicioViewModel = viewModel { InicioViewModel(PlanillaRepositorio()) },
) {
    val finanzas = (inicio.carga as? CargaInicio.Listo)?.finanzas
    val hoy = LocalDate.now()
    val pantallas = finanzas?.tarjetas?.mapIndexed { indice, tarjeta ->
        val id = idTarjeta(indice, tarjeta.marca)
        TarjetaEnPantalla(
            id = id,
            marca = tarjeta.marca,
            detalle = detalleDe(finanzas, id, hoy)!!,
        )
    }.orEmpty()
    val indice = if (finanzas == null) {
        null
    } else {
        indiceVisible(pantallas.map { TarjetaNav(it.id) }, tarjetaId)
    }
    var ordenes by rememberSaveable(stateSaver = OrdenesSaver) { mutableStateOf(emptyMap<String, String>()) }
    var plegadosPorTarjeta by remember { mutableStateOf(emptyMap<String, Set<TipoItem>>()) }
    var hojaOrdenar by rememberSaveable { mutableStateOf(false) }
    val idVisible = pantallas.getOrNull(indice ?: -1)?.id
    val orden = ordenDe(ordenes, idVisible)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        CabeceraTarjetas()
        val aviso = avisoDeCarga(inicio.carga)
        when {
            aviso != null -> Vacio(aviso)
            indice == null -> Vacio(stringResource(R.string.no_encontre_tarjeta))
            else -> CuerpoTarjetas(
                pantallas = pantallas,
                indice = indice,
                pestana = pestana,
                ordenes = ordenes,
                plegadosPorTarjeta = plegadosPorTarjeta,
                onPestana = onPestana,
                onTarjetaVisible = onTarjetaVisible,
                onOrdenar = { hojaOrdenar = true },
                onAlternar = { id, tipo ->
                    val actual = plegadosPorTarjeta[id].orEmpty()
                    val siguiente = if (tipo in actual) actual - tipo else actual + tipo
                    plegadosPorTarjeta = plegadosPorTarjeta + (id to siguiente)
                },
            )
        }
    }
    if (hojaOrdenar && idVisible != null) {
        HojaOrdenar(
            elegida = orden,
            onElegir = { elegido ->
                ordenes = ordenes + (idVisible to elegido.name)
                if (elegido == OrdenResumen.Tipo) {
                    plegadosPorTarjeta = plegadosPorTarjeta - idVisible
                }
                hojaOrdenar = false
            },
            onCerrar = { hojaOrdenar = false },
        )
    }
}

private fun ordenDe(ordenes: Map<String, String>, id: String?): OrdenResumen {
    val nombre = id?.let { ordenes[it] } ?: return OrdenResumen.FechaReciente
    return runCatching { OrdenResumen.valueOf(nombre) }.getOrDefault(OrdenResumen.FechaReciente)
}

@Composable
internal fun ConsumosCicloScreen(
    onVolver: () -> Unit,
    inicio: InicioViewModel = viewModel { InicioViewModel(PlanillaRepositorio()) },
) {
    val finanzas = (inicio.carga as? CargaInicio.Listo)?.finanzas
    val lista = finanzas?.let { consumosDelCiclo(it, LocalDate.now()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        NavEncabezado(
            titulo = stringResource(R.string.titulo_consumos),
            onVolver = onVolver,
        )
        val aviso = avisoDeCarga(inicio.carga)
        when {
            aviso != null -> Vacio(aviso)
            lista == null -> Vacio(stringResource(R.string.sin_consumos_ciclo))
            else -> ColumnaScroll {
                Text(
                    text = lista.ciclo,
                    style = RattiType.pocketCaption,
                    color = RattiColor.Ink,
                )
                if (lista.consumos.isEmpty()) {
                    VacioEnLista(stringResource(R.string.sin_consumos_ciclo))
                } else {
                    lista.consumos.forEach { consumo -> FilaConsumoDetalle(consumo) }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.CuerpoTarjetas(
    pantallas: List<TarjetaEnPantalla>,
    indice: Int,
    pestana: PestanaTarjeta,
    ordenes: Map<String, String>,
    plegadosPorTarjeta: Map<String, Set<TipoItem>>,
    onPestana: (PestanaTarjeta) -> Unit,
    onTarjetaVisible: (String) -> Unit,
    onOrdenar: () -> Unit,
    onAlternar: (String, TipoItem) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = indice, pageCount = { pantallas.size })
    val indiceActual by rememberUpdatedState(indice)
    val avisar by rememberUpdatedState(onTarjetaVisible)
    val ids = pantallas.map { it.id }
    LaunchedEffect(indice, pantallas.size) {
        if (indice in pantallas.indices && pagerState.currentPage != indice && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(indice)
        }
    }
    LaunchedEffect(pagerState, ids) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { pagina ->
                val id = ids.getOrNull(pagina) ?: return@collect
                if (pagina != indiceActual) avisar(id)
            }
    }
    val posicion = pagerState.currentPage + pagerState.currentPageOffsetFraction
    val haciaAdelante = pagerState.lastScrolledForward
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = RattiSpace.contentBottom),
    ) {
        Spacer(Modifier.height(RattiSpace.sectionGap))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            contentPadding = PaddingValues(horizontal = RattiSpace.screenMargin),
            pageSpacing = RattiSpace.sectionInner,
            beyondViewportPageCount = 1,
            userScrollEnabled = pantallas.size > 1,
        ) { pagina ->
            HeroTarjeta(pantallas[pagina].detalle)
        }
        Spacer(Modifier.height(RattiSpace.sectionInner))
        PuntosTarjeta(cantidad = pantallas.size, posicion = posicion, haciaAdelante = haciaAdelante)
        Spacer(Modifier.height(RattiSpace.sectionGap))
        Column(
            modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Segmentos(activa = pestana, onElegir = onPestana)
            ListasAlineadas(posicion = posicion, cantidad = pantallas.size) { pagina ->
                val id = pantallas[pagina].id
                ListaDeTarjeta(
                    detalle = pantallas[pagina].detalle,
                    pestana = pestana,
                    orden = ordenDe(ordenes, id),
                    onOrdenar = onOrdenar,
                    plegados = plegadosPorTarjeta[id].orEmpty(),
                    onAlternar = { tipo -> onAlternar(id, tipo) },
                )
            }
        }
    }
}

@Composable
private fun ListaDeTarjeta(
    detalle: DetalleTarjeta,
    pestana: PestanaTarjeta,
    orden: OrdenResumen,
    onOrdenar: () -> Unit,
    plegados: Set<TipoItem> = emptySet(),
    onAlternar: (TipoItem) -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        when (pestana) {
            PestanaTarjeta.Resumen -> ListaResumen(
                detalle = detalle,
                bloques = ordenarResumen(detalle.resumen, orden),
                onOrdenar = onOrdenar,
                plegados = plegados,
                onAlternar = onAlternar,
            )
            PestanaTarjeta.Consumos -> {
                val consumos = detalle.resumen.filter { it.tipo == TipoItem.Consumo }
                if (consumos.isEmpty()) {
                    VacioEnLista(stringResource(R.string.sin_consumos_tarjeta))
                } else {
                    consumos.forEach { FilaEtiqueta(it) }
                }
            }
            PestanaTarjeta.Cuotas -> if (detalle.cuotas.isEmpty()) {
                VacioEnLista(stringResource(R.string.sin_cuotas))
            } else {
                detalle.cuotas.forEach { FilaCuota(it) }
            }
        }
    }
}

@Composable
private fun PuntosTarjeta(cantidad: Int, posicion: Float, haciaAdelante: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val unica = cantidad < 2
        repeat(cantidad) { indice ->
            val distancia = indice - posicion
            Box(
                modifier = Modifier
                    .size(width = anchoPunto(distancia, cantidad).dp, height = 8.dp)
                    .clip(if (unica) CircleShape else RoundedCornerShape(4.dp))
                    .background(RattiColor.Ink.copy(alpha = opacidadPunto(distancia, haciaAdelante))),
            )
        }
    }
}

@Composable
private fun ListasAlineadas(
    posicion: Float,
    cantidad: Int,
    pagina: @Composable (Int) -> Unit,
) {
    SubcomposeLayout(
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds(),
    ) { constraints ->
        val ancho = constraints.maxWidth
        val paso = ancho + 16.dp.roundToPx()
        val medidos = List(cantidad) { indice ->
            subcompose(indice) {
                Box(Modifier.fillMaxWidth()) { pagina(indice) }
            }.first().measure(constraints.copy(minWidth = ancho, maxWidth = ancho))
        }
        if (medidos.isEmpty()) {
            layout(ancho, 0) {}
        } else {
            val base = posicion.toInt().coerceIn(0, cantidad - 1)
            val fraccion = (posicion - base).coerceIn(0f, 1f)
            val siguiente = (base + if (fraccion > 0f) 1 else 0).coerceAtMost(cantidad - 1)
            val alto = lerp(medidos[base].height, medidos[siguiente].height, fraccion)
            layout(ancho, alto) {
                medidos.forEachIndexed { indice, placeable ->
                    placeable.placeRelative(((indice - posicion) * paso).roundToInt(), 0)
                }
            }
        }
    }
}

@Composable
private fun CabeceraTarjetas() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = RattiSpace.screenMargin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Text(
                text = stringResource(R.string.tarjetas_titulo),
                style = RattiType.screenTitle,
                color = RattiColor.Ink,
            )
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_destello_ahorros),
                    contentDescription = null,
                    modifier = Modifier.size(width = 26.6296.dp, height = 28.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RattiSpace.screenMargin)
                .height(2.dp)
                .background(RattiColor.Ink),
        )
    }
}

@Composable
private fun ListaResumen(
    detalle: DetalleTarjeta,
    bloques: List<BloqueResumen>,
    onOrdenar: () -> Unit,
    plegados: Set<TipoItem> = emptySet(),
    onAlternar: (TipoItem) -> Unit = {},
) {
    val visibles = aplicarPlegado(bloques, plegados)
    EncabezadoResumen(cantidad = detalle.resumen.size, onOrdenar = onOrdenar)
    if (visibles.isEmpty()) {
        VacioEnLista(stringResource(R.string.sin_resumen))
    } else {
        visibles.forEach { bloque ->
            when (bloque) {
                is BloqueResumen.Subtotal -> FilaSubtotal(
                    subtotal = bloque,
                    plegado = bloque.tipo in plegados,
                    onClick = { onAlternar(bloque.tipo) },
                )
                is BloqueResumen.Fila -> FilaEtiqueta(bloque.item)
            }
        }
    }
    TotalResumen(detalle.total)
    Text(
        text = stringResource(R.string.nota_proyeccion),
        style = RattiType.heroSubtitle,
        color = RattiColor.Ink60,
    )
}

@Composable
private fun EncabezadoResumen(
    cantidad: Int,
    onOrdenar: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = pluralString(R.plurals.movimientos_resumen, cantidad),
            modifier = Modifier.weight(1f),
            style = RattiType.listCount,
            color = RattiColor.Ink60,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(RattiRadius.full))
                .border(1.dp, RattiColor.Ink12, RoundedCornerShape(RattiRadius.full))
                .background(RattiColor.White)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onOrdenar,
                )
                .padding(start = 12.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ordenar),
                contentDescription = null,
                tint = RattiColor.Ink,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.ordenar),
                style = RattiType.sortButton,
                color = RattiColor.Ink,
            )
        }
    }
}

@Composable
private fun pluralString(id: Int, cantidad: Int): String = pluralStringResource(id, cantidad, cantidad)

@Composable
private fun ColumnScope.ColumnaScroll(contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = RattiSpace.screenMargin)
            .padding(bottom = RattiSpace.contentBottom),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        contenido()
    }
}

@Composable
private fun NavEncabezado(
    titulo: String,
    onVolver: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = RattiSpace.cardPadding, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onVolver,
                ),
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
            text = titulo,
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
private fun HeroTarjeta(detalle: DetalleTarjeta) {
    val fondo = when (detalle.color) {
        ColorTarjeta.Rosa -> RattiColor.Pink
        ColorTarjeta.Naranja -> RattiColor.Tangerine
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(RattiRadius.hero))
            .background(fondo),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_orbe_detalle),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 16.dp, y = (-28).dp)
                .size(88.dp),
        )
        Column(
            modifier = Modifier.padding(RattiSpace.cardPadding),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Text(
                text = detalle.pastilla,
                modifier = Modifier
                    .clip(RoundedCornerShape(RattiRadius.pill))
                    .background(RattiColor.Ink)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = RattiType.pill,
                color = RattiColor.White,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.total_a_pagar),
                        style = RattiType.heroLabel,
                        color = RattiColor.Ink,
                    )
                    Text(
                        text = pesos(detalle.total),
                        style = RattiType.screenTitle,
                        color = RattiColor.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.cierra_el),
                        style = RattiType.heroLabel,
                        color = RattiColor.Ink,
                    )
                    Text(
                        text = detalle.cierre,
                        style = RattiType.dueDate,
                        color = RattiColor.Ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun Segmentos(
    activa: PestanaTarjeta,
    onElegir: (PestanaTarjeta) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(RattiRadius.tile))
            .background(RattiColor.White)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PestanaTarjeta.entries.forEach { pestana ->
            val elegido = pestana == activa
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(RattiRadius.segment))
                    .background(if (elegido) RattiColor.Lime else Color.Transparent)
                    .selectable(
                        selected = elegido,
                        onClick = { onElegir(pestana) },
                        role = Role.Tab,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        when (pestana) {
                            PestanaTarjeta.Resumen -> R.string.pestana_resumen
                            PestanaTarjeta.Consumos -> R.string.pestana_consumos
                            PestanaTarjeta.Cuotas -> R.string.pestana_cuotas
                        },
                    ),
                    style = RattiType.segment,
                    color = RattiColor.Ink,
                )
            }
        }
    }
}

@Composable
private fun FilaEtiqueta(item: ItemResumen) {
    val fondo = when (item.color) {
        ColorConsumo.Teal -> RattiColor.Teal
        ColorConsumo.Rosa -> RattiColor.Pink
        ColorConsumo.Naranja -> RattiColor.Tangerine
        ColorConsumo.Lima -> RattiColor.Lime
        ColorConsumo.Cobalto -> RattiColor.Cobalt
    }
    val tinta = if (item.color == ColorConsumo.Cobalto) RattiColor.White else RattiColor.Ink
    val meta = metaDe(item)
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
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(fondo, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = item.inicial,
                style = RattiType.badgeInitial,
                color = tinta,
                textAlign = TextAlign.Center,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.titulo,
                style = RattiType.txTitle,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = etiquetaDe(item.tipo),
                    modifier = Modifier
                        .clip(RoundedCornerShape(RattiRadius.skeleton))
                        .background(RattiColor.Lime)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    style = RattiType.tag,
                    color = RattiColor.Ink,
                )
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        modifier = Modifier.weight(1f),
                        style = RattiType.txMeta,
                        color = RattiColor.Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Text(
            text = pesos(item.monto),
            style = RattiType.txAmount,
            color = RattiColor.Ink,
        )
    }
}

@Composable
private fun FilaSubtotal(
    subtotal: BloqueResumen.Subtotal,
    plegado: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = RattiSpace.cardPadding, vertical = RattiSpace.rowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Icon(
            painter = painterResource(
                if (plegado) R.drawable.ic_chevron_grupo_plegado else R.drawable.ic_chevron_grupo_abierto,
            ),
            contentDescription = null,
            tint = RattiColor.Ink,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(
                when (subtotal.tipo) {
                    TipoItem.Fijo -> R.string.grupo_fijos
                    TipoItem.Suscripcion -> R.string.grupo_suscripciones
                    TipoItem.Cuota -> R.string.grupo_cuotas
                    TipoItem.Consumo -> R.string.grupo_consumos
                },
            ),
            style = RattiType.totalLabel,
            color = RattiColor.Ink,
        )
        Text(
            text = subtotal.cantidad.toString(),
            style = RattiType.listCount,
            color = RattiColor.Ink60,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = pesos(subtotal.monto),
            style = RattiType.txAmount,
            color = RattiColor.Ink,
        )
    }
}

@Composable
private fun TotalResumen(total: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .padding(RattiSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Text(
            text = stringResource(R.string.total_a_pagar_cierre),
            modifier = Modifier.weight(1f),
            style = RattiType.totalLabel,
            color = RattiColor.Ink,
        )
        Text(
            text = pesos(total),
            style = RattiType.totalAmount,
            color = RattiColor.Ink,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HojaOrdenar(
    elegida: OrdenResumen,
    onElegir: (OrdenResumen) -> Unit,
    onCerrar: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = RattiColor.Cream,
        contentColor = RattiColor.Ink,
        scrimColor = RattiColor.Ink.copy(alpha = 0.4f),
        tonalElevation = 0.dp,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = RattiSpace.screenMargin)
                .padding(top = 10.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 5.dp)
                    .clip(RoundedCornerShape(RattiRadius.full))
                    .background(RattiColor.Ink.copy(alpha = 0.2f)),
            )
            Text(
                text = stringResource(R.string.ordenar_titulo),
                style = RattiType.sortTitle,
                color = RattiColor.Ink,
            )
            Text(
                text = stringResource(R.string.ordenar_se_aplica),
                style = RattiType.listCount,
                color = RattiColor.Ink60,
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                OrdenResumen.entries.forEach { opcion ->
                    OpcionOrdenar(
                        texto = stringResource(textoDe(opcion)),
                        elegida = opcion == elegida,
                        onClick = { onElegir(opcion) },
                    )
                }
            }
        }
    }
}

private fun textoDe(orden: OrdenResumen): Int = when (orden) {
    OrdenResumen.FechaReciente -> R.string.ordenar_fecha_reciente
    OrdenResumen.FechaVieja -> R.string.ordenar_fecha_vieja
    OrdenResumen.MontoMayor -> R.string.ordenar_monto_mayor
    OrdenResumen.MontoMenor -> R.string.ordenar_monto_menor
    OrdenResumen.Tipo -> R.string.ordenar_tipo
    OrdenResumen.Categoria -> R.string.ordenar_categoria
}

@Composable
private fun OpcionOrdenar(
    texto: String,
    elegida: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = elegida,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            )
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = if (elegida) RattiType.sortOptionOn else RattiType.sortOption,
            color = RattiColor.Ink,
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (elegida) RattiColor.Lime else Color.Transparent)
                .border(1.5.dp, RattiColor.Ink, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (elegida) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_ordenar),
                    contentDescription = null,
                    tint = RattiColor.Ink,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun FilaConsumoDetalle(consumo: ConsumoDetalle) {
    val fondo = when (consumo.color) {
        ColorConsumo.Teal -> RattiColor.Teal
        ColorConsumo.Rosa -> RattiColor.Pink
        ColorConsumo.Naranja -> RattiColor.Tangerine
        ColorConsumo.Lima -> RattiColor.Lime
        ColorConsumo.Cobalto -> RattiColor.Cobalt
    }
    val tinta = if (consumo.color == ColorConsumo.Cobalto) RattiColor.White else RattiColor.Ink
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
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(fondo, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = consumo.inicial,
                style = RattiType.badgeInitial,
                color = tinta,
                textAlign = TextAlign.Center,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = consumo.comercio,
                style = RattiType.merchant,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = consumo.meta,
                style = RattiType.txMeta,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = pesos(consumo.monto),
            style = RattiType.txAmount,
            color = RattiColor.Ink,
        )
    }
}

@Composable
private fun FilaCuota(cuota: CuotaDetalle) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .padding(RattiSpace.rowPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = cuota.descripcion,
                modifier = Modifier.weight(1f),
                style = RattiType.rowTitle,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pesos(cuota.monto),
                style = RattiType.rowTitle,
                color = RattiColor.Ink,
            )
        }
        Row {
            Text(
                text = cuota.avance,
                modifier = Modifier.weight(1f),
                style = RattiType.meta,
                color = RattiColor.Ink,
            )
            Text(
                text = stringResource(R.string.restan, pesos(cuota.restan)),
                style = RattiType.meta,
                color = RattiColor.Ink,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(RattiRadius.track))
                .background(RattiColor.Ink12),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cuota.fraccion.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(RattiRadius.track))
                    .background(RattiColor.Pink),
            )
        }
    }
}

@Composable
private fun avisoDeCarga(carga: CargaInicio): String? = when (carga) {
    is CargaInicio.Listo -> null
    CargaInicio.Cargando -> stringResource(R.string.leyendo_planilla)
    CargaInicio.SinSesion -> stringResource(R.string.detalle_sin_sesion)
    is CargaInicio.Error -> carga.mensaje
}

@Composable
private fun Vacio(texto: String) {
    Text(
        text = texto,
        modifier = Modifier.padding(horizontal = RattiSpace.screenMargin, vertical = RattiSpace.sectionGap),
        style = RattiType.pocketCaption,
        color = RattiColor.Ink,
    )
}

@Composable
private fun VacioEnLista(texto: String) {
    Text(
        text = texto,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RattiRadius.row))
            .background(RattiColor.White)
            .padding(RattiSpace.cardPadding),
        style = RattiType.pocketCaption,
        color = RattiColor.Ink72,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, backgroundColor = 0xFFF8F4EB)
@Composable
private fun DetalleConsumosPreview() {
    RattiTheme { VistaPreview(ejemploVisa, PestanaTarjeta.Resumen) }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, backgroundColor = 0xFFF8F4EB)
@Composable
private fun DetalleCuotasPreview() {
    RattiTheme { VistaPreview(ejemploVisa, PestanaTarjeta.Cuotas) }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, backgroundColor = 0xFFF8F4EB)
@Composable
private fun DetalleVacioPreview() {
    RattiTheme {
        VistaPreview(
            ejemploVisa.copy(
                titulo = "Amex",
                pastilla = "AMEX",
                color = ColorTarjeta.Naranja,
                consumos = emptyList(),
                cuotas = emptyList(),
                resumen = emptyList(),
            ),
            PestanaTarjeta.Consumos,
        )
    }
}

@Composable
internal fun VistaPreview(
    detalle: DetalleTarjeta,
    pestana: PestanaTarjeta,
    orden: OrdenResumen = OrdenResumen.FechaReciente,
    plegados: Set<TipoItem> = emptySet(),
) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        CabeceraTarjetas()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = RattiSpace.contentBottom),
        ) {
            Spacer(Modifier.height(RattiSpace.sectionGap))
            Box(Modifier.padding(horizontal = RattiSpace.screenMargin)) {
                HeroTarjeta(detalle)
            }
            Spacer(Modifier.height(RattiSpace.sectionInner))
            PuntosTarjeta(cantidad = 2, posicion = 0f, haciaAdelante = false)
            Spacer(Modifier.height(RattiSpace.sectionGap))
            Column(
                modifier = Modifier.padding(horizontal = RattiSpace.screenMargin),
                verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                Segmentos(activa = pestana, onElegir = {})
                var plegadosEstado by remember { mutableStateOf(plegados) }
                ListaDeTarjeta(
                    detalle,
                    pestana,
                    orden,
                    onOrdenar = {},
                    plegados = plegadosEstado,
                    onAlternar = { tipo ->
                        plegadosEstado = if (tipo in plegadosEstado) {
                            plegadosEstado - tipo
                        } else {
                            plegadosEstado + tipo
                        }
                    },
                )
            }
        }
    }
}

internal val ejemploVisa = DetalleTarjeta(
    titulo = "Visa",
    pastilla = "VISA",
    total = 153_720L,
    cierre = "26/11",
    ciclo = "Noviembre, cierra el 26/11",
    color = ColorTarjeta.Rosa,
    resumen = listOf(
        ItemResumen(
            id = "luz",
            titulo = "Luz ejemplo",
            monto = 12_000L,
            tipo = TipoItem.Fijo,
            fecha = LocalDate.of(2026, 11, 10),
            aproximada = false,
            categoria = "Casa/hogar",
            avance = null,
            inicial = "L",
            color = ColorConsumo.Teal,
        ),
        ItemResumen(
            id = "net",
            titulo = "Serie ejemplo",
            monto = 8_000L,
            tipo = TipoItem.Suscripcion,
            fecha = LocalDate.of(2026, 11, 3),
            aproximada = false,
            categoria = "Suscripciones",
            avance = null,
            inicial = "S",
            color = ColorConsumo.Rosa,
        ),
        ItemResumen(
            id = "tv",
            titulo = "TV ejemplo",
            monto = 85_400L,
            tipo = TipoItem.Cuota,
            fecha = LocalDate.of(2026, 11, 26),
            aproximada = true,
            categoria = "Casa/hogar",
            avance = "2 de 6",
            inicial = "T",
            color = ColorConsumo.Naranja,
        ),
        ItemResumen(
            id = "jumbo",
            titulo = "Almacen ejemplo",
            monto = 48_320L,
            tipo = TipoItem.Consumo,
            fecha = LocalDate.of(2026, 11, 18),
            aproximada = false,
            categoria = "Super",
            avance = null,
            inicial = "A",
            color = ColorConsumo.Lima,
        ),
    ),
    consumos = listOf(
        ConsumoDetalle("1", "Jumbo", "SUPER · HOY", 48_320L, "J", ColorConsumo.Teal),
        ConsumoDetalle("2", "Rappi", "COMIDA FUERA · HOY", 12_450L, "R", ColorConsumo.Rosa),
        ConsumoDetalle("3", "YPF", "TRANSPORTE · AYER", 32_100L, "Y", ColorConsumo.Naranja),
        ConsumoDetalle("4", "Coto", "SUPER · 8 NOV", 67_890L, "C", ColorConsumo.Lima),
        ConsumoDetalle("5", "Netflix", "SUSCRIPCIONES · 7 NOV", 25_105L, "N", ColorConsumo.Cobalto),
    ),
    cuotas = listOf(
        CuotaDetalle("tv", "TV Samsung", 85_400L, "2 DE 6", 341_600L, 2f / 6f),
        CuotaDetalle("note", "Notebook Lenovo", 62_150L, "4 DE 12", 497_200L, 4f / 12f),
        CuotaDetalle("seguro", "Seguro del auto", 28_900L, "5 DE 12", 202_300L, 5f / 12f),
        CuotaDetalle("ml", "Mercado Libre", 45_200L, "1 DE 3", 90_400L, 1f / 3f),
    ),
)
