package com.gacorvalan.ratti

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.auth.rememberSesionGoogle
import com.gacorvalan.ratti.datos.PlanillaRepositorio
import com.gacorvalan.ratti.ui.ahorros.AhorrosTab
import com.gacorvalan.ratti.ui.historial.HistorialScreen
import com.gacorvalan.ratti.ui.PantallaAcceso
import com.gacorvalan.ratti.ui.inicio.InicioConectado
import com.gacorvalan.ratti.ui.inicio.InicioCargandoScreen
import com.gacorvalan.ratti.ui.inicio.CargaInicio
import com.gacorvalan.ratti.ui.inicio.InicioViewModel
import com.gacorvalan.ratti.ui.sobra.DetalleSobraSueldoScreen
import com.gacorvalan.ratti.ui.sobra.sobraSueldoDe
import com.gacorvalan.ratti.ui.tarjeta.ConsumosCicloScreen
import com.gacorvalan.ratti.ui.tarjeta.EstadoTarjetas
import com.gacorvalan.ratti.ui.tarjeta.PestanaTarjeta
import com.gacorvalan.ratti.ui.tarjeta.SeccionPrincipal
import com.gacorvalan.ratti.ui.tarjeta.TarjetasScreen
import com.gacorvalan.ratti.ui.tarjeta.alCambiarTarjeta
import com.gacorvalan.ratti.ui.tarjeta.entradaDesdeInicio
import com.gacorvalan.ratti.ui.tarjeta.entradaDesdeTabBar
import com.gacorvalan.ratti.ui.tarjeta.seccionTrasAtras
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTabMetrics
import com.gacorvalan.ratti.ui.theme.RattiType
import com.gacorvalan.ratti.ui.theme.RattiTheme

private enum class RattiTab(
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int,
) {
    Inicio(R.string.tab_inicio, R.drawable.ic_tab_inicio),
    Tarjetas(R.string.tab_tarjetas, R.drawable.ic_tab_tarjetas),
    Ahorros(R.string.tab_ahorros, R.drawable.ic_tab_ahorros),
    Historial(R.string.tab_historial, R.drawable.ic_tab_historial),
}

private fun RattiTab.seccion(): SeccionPrincipal = when (this) {
    RattiTab.Inicio -> SeccionPrincipal.Inicio
    RattiTab.Tarjetas -> SeccionPrincipal.Tarjetas
    RattiTab.Ahorros -> SeccionPrincipal.Ahorros
    RattiTab.Historial -> SeccionPrincipal.Historial
}

private val TabShape = RoundedCornerShape(RattiRadius.full)

private val TabPressSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioLowBouncy,
    stiffness = Spring.StiffnessMedium,
)

/** VER TODOS. No puede coincidir con el id de una tarjeta. */
private const val DESTINO_CONSUMOS = "*"
private const val DESTINO_SOBRA_SUELDO = "**"

@Composable
fun RattiApp() {
    var selectedName by rememberSaveable { mutableStateOf(RattiTab.Inicio.name) }
    val selected = RattiTab.valueOf(selectedName)
    var destino by rememberSaveable { mutableStateOf<String?>(null) }
    var tarjetaId by rememberSaveable { mutableStateOf<String?>(null) }
    var pestanaTarjetas by rememberSaveable { mutableStateOf(PestanaTarjeta.Resumen.name) }
    val pestana = PestanaTarjeta.valueOf(pestanaTarjetas)
    fun mostrarTarjetas(estado: EstadoTarjetas) {
        tarjetaId = estado.tarjetaId
        pestanaTarjetas = estado.pestana.name
        selectedName = RattiTab.Tarjetas.name
    }
    val sesion = rememberSesionGoogle()
    val context = LocalContext.current
    val inicio = viewModel { InicioViewModel(PlanillaRepositorio()) }
    LaunchedEffect(sesion.email, sesion.nombrePila) {
        inicio.sincronizar(context, sesion.email, sesion.nombrePila)
    }
    LaunchedEffect(inicio.carga) {
        if ((inicio.carga as? CargaInicio.Error)?.requiereReingreso == true) {
            sesion.requiereReingreso()
        }
    }
    val detalleAbierto = selected == RattiTab.Inicio && destino != null
    BackHandler(enabled = detalleAbierto) { destino = null }
    val volverAInicio = seccionTrasAtras(selected.seccion()) == SeccionPrincipal.Inicio
    BackHandler(enabled = volverAInicio && !detalleAbierto) {
        selectedName = RattiTab.Inicio.name
    }

    val enLogin = sesion.email == null && !sesion.restaurando
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (enLogin) {
            if (sesion.inicializando) {
                Box(Modifier.fillMaxSize().background(RattiColor.Cream))
            } else {
                PantallaAcceso(
                    aviso = sesion.aviso,
                    entrando = sesion.ocupado,
                    onContinuar = sesion.entrar,
                )
            }
            return@Box
        }
        if (sesion.restaurando) {
            InicioCargandoScreen()
        } else when (selected) {
            RattiTab.Inicio -> when (destino) {
                null -> InicioConectado(
                    inicio = inicio,
                    onSalir = sesion.salir,
                    onTarjeta = { mostrarTarjetas(entradaDesdeInicio(it.id)) },
                    onVerTodos = { destino = DESTINO_CONSUMOS },
                    onSobraSueldo = { destino = DESTINO_SOBRA_SUELDO },
                )
                DESTINO_CONSUMOS -> ConsumosCicloScreen(
                    onVolver = { destino = null },
                    inicio = inicio,
                )
                DESTINO_SOBRA_SUELDO -> {
                    val listo = inicio.carga as? CargaInicio.Listo
                    if (listo == null) {
                        InicioCargandoScreen()
                    } else {
                        DetalleSobraSueldoScreen(
                            vista = sobraSueldoDe(listo.finanzas, java.time.LocalDate.now()),
                            onVolver = { destino = null },
                        )
                    }
                }
                else -> {
                    val idGuardado = destino
                    LaunchedEffect(idGuardado) {
                        if (idGuardado != null) mostrarTarjetas(entradaDesdeInicio(idGuardado))
                        destino = null
                    }
                }
            }
            RattiTab.Tarjetas -> TarjetasScreen(
                tarjetaId = tarjetaId,
                pestana = pestana,
                onPestana = { pestanaTarjetas = it.name },
                onTarjetaVisible = { id ->
                    val siguiente = alCambiarTarjeta(
                        EstadoTarjetas(tarjetaId, pestana),
                        id,
                    )
                    tarjetaId = siguiente.tarjetaId
                    pestanaTarjetas = siguiente.pestana.name
                },
                inicio = inicio,
            )
            RattiTab.Ahorros -> AhorrosTab(
                inicio = inicio,
                email = sesion.email,
            )
            RattiTab.Historial -> HistorialScreen(
                inicio = inicio,
            )
        }
        RattiTabBar(
            selected = selected,
            onSelect = { tab ->
                destino = null
                if (tab == RattiTab.Tarjetas) {
                    mostrarTarjetas(entradaDesdeTabBar())
                } else {
                    selectedName = tab.name
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun RattiTabBar(
    selected: RattiTab,
    onSelect: (RattiTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val indicatorX by animateDpAsState(
        targetValue = (RattiTabMetrics.item + RattiTabMetrics.gap) * selected.ordinal,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tabLima",
    )

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = RattiTabMetrics.aboveNavigation)
            .width(RattiTabMetrics.width)
            .height(RattiTabMetrics.height)
            .dropShadow(
                shape = TabShape,
                shadow = Shadow(
                    radius = RattiTabMetrics.shadowBlur,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, RattiTabMetrics.shadowOffsetY),
                    color = RattiColor.Ink14,
                ),
            )
            .border(RattiTabMetrics.stroke, RattiColor.Ink, TabShape)
            .background(RattiColor.White, TabShape)
            .padding(
                horizontal = RattiTabMetrics.paddingHorizontal,
                vertical = RattiTabMetrics.paddingVertical,
            ),
    ) {
        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .size(RattiTabMetrics.item)
                .background(RattiColor.Lime, CircleShape),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(RattiTabMetrics.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RattiTab.entries.forEach { tab ->
                RattiTabButton(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun RattiTabButton(
    tab: RattiTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = TabPressSpring,
        label = "tabPress",
    )

    Box(
        modifier = Modifier
            .size(RattiTabMetrics.item)
            .clip(CircleShape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = stringResource(tab.titleRes),
            tint = RattiColor.Ink,
            modifier = Modifier
                .size(RattiTabMetrics.icon)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun RattiAppPreview() {
    RattiTheme {
        RattiApp()
    }
}
