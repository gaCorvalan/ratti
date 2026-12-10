package com.gacorvalan.ratti.ui.ahorros

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiType

private val Tile = RoundedCornerShape(16.dp)
private val Hero = RoundedCornerShape(RattiRadius.savingsCard)
private val PistaTile = RoundedCornerShape(3.dp)
private val PistaHero = RoundedCornerShape(6.dp)
private val Pastilla = RoundedCornerShape(RattiRadius.full)

internal fun colorDe(tono: TonoMeta): Color = when (tono) {
    TonoMeta.Teal -> RattiColor.Teal
    TonoMeta.Pink -> RattiColor.Pink
    TonoMeta.Tangerine -> RattiColor.Tangerine
    TonoMeta.Lime -> RattiColor.Lime
    TonoMeta.Cobalt -> RattiColor.Cobalt
}

@Composable
internal fun HeroTotalNuevo(resumen: ResumenAhorros) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Hero)
            .background(RattiColor.Cobalt)
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.ahorros_total),
                    style = RattiType.overline,
                    color = RattiColor.Lime,
                )
                Text(
                    text = resumen.totalPesos?.let(::pesosDe) ?: stringResource(R.string.ahorros_no_disponible),
                    style = RattiType.screenTitle,
                    color = RattiColor.White,
                )
            }
            resumen.evolucion?.takeIf { it.size == 6 }?.let { Evolucion(it) }
        }
        Text(
            text = stringResource(
                R.string.ahorros_mercado_y_costo,
                usdONo(resumen.usdMercado),
                usdONo(resumen.usdCosto),
            ),
            style = RattiType.heroSubtitle,
            color = RattiColor.White85,
        )
        val esteMes = resumen.historia.esteMes
        val racha = resumen.historia.mesesSeguidos
        if (esteMes != null || racha != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
            ) {
                if (esteMes != null) {
                    Text(
                        text = stringResource(R.string.ahorros_este_mes, pesosDe(esteMes)),
                        modifier = Modifier
                            .clip(Pastilla)
                            .background(RattiColor.Lime)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        style = RattiType.overline,
                        color = RattiColor.Ink,
                    )
                }
                if (racha != null) {
                    Text(
                        text = if (racha == 1) {
                            stringResource(R.string.ahorros_racha_uno)
                        } else {
                            stringResource(R.string.ahorros_racha, racha)
                        },
                        style = RattiType.heroSubtitle,
                        color = RattiColor.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun Evolucion(alturas: List<Float>) {
    val maximo = alturas.maxOrNull()?.takeIf { it > 0f } ?: 1f
    Row(
        modifier = Modifier.height(34.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        alturas.forEachIndexed { indice, alto ->
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height((34f * alto / maximo).dp)
                    .clip(PistaTile)
                    .background(if (indice == alturas.lastIndex) RattiColor.Lime else RattiColor.White30),
            )
        }
    }
}

@Composable
internal fun BannerAhorros(
    fondo: Color,
    icono: String,
    titulo: String,
    detalle: String,
    onClick: (() -> Unit)? = null,
) {
    val toque = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Tile)
            .background(fondo)
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = toque,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                },
            )
            .padding(RattiSpace.rowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(RattiColor.Ink),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = icono, style = RattiType.iconoBanner, color = RattiColor.White)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = titulo, style = RattiType.sobraLineaTitle, color = RattiColor.Ink)
            Text(text = detalle, style = RattiType.heroSubtitle, color = RattiColor.Ink72)
        }
    }
}

@Composable
internal fun GrillaMetas(
    metas: List<MetaResumen>,
    onMeta: (MetaResumen) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        metas.chunked(2).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
                verticalAlignment = Alignment.Top,
            ) {
                fila.forEach { meta ->
                    MetaTile(meta, Modifier.weight(1f), onClick = { onMeta(meta) })
                }
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun MetaTile(
    meta: MetaResumen,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val toque = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clip(Tile)
            .background(RattiColor.White)
            .clickable(
                interactionSource = toque,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(RattiSpace.rowPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
        ) {
            Avatar(meta.inicial, meta.tono, grande = false)
            Text(
                text = meta.nombre,
                style = RattiType.sobraLineaTitle,
                color = RattiColor.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = montoDe(meta),
            style = RattiType.chartTitle,
            color = RattiColor.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        meta.fraccion?.let { fraccion ->
            Barra(
                fraccion = fraccion,
                relleno = colorDe(meta.tono),
                pista = RattiColor.Ink12,
                alto = 6.dp,
                forma = PistaTile,
            )
        }
        detalleTile(meta)?.let { detalle ->
            Text(text = detalle, style = RattiType.meta, color = RattiColor.Ink72)
        }
        meta.vsCosto?.let { vs ->
            Text(
                text = stringResource(R.string.ahorros_vs_costo_corto, porcentajeFirmado(vs)),
                style = RattiType.overline,
                color = if (vs < 0.0) RattiColor.DangerDark else RattiColor.Ink,
            )
        }
    }
}

@Composable
internal fun HeroDeMeta(meta: MetaResumen) {
    val oscuro = meta.tono == TonoMeta.Cobalt
    val tinta = if (oscuro) RattiColor.White else RattiColor.Ink
    val secundario = if (oscuro) RattiColor.White85 else RattiColor.Ink72
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Hero)
            .background(colorDe(meta.tono))
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
        ) {
            Avatar(meta.inicial, meta.tono, grande = true)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = etiquetaDe(meta), style = RattiType.overline, color = tinta)
                Text(text = meta.nombre, style = RattiType.rowTitle, color = tinta)
            }
        }
        Text(text = montoDe(meta), style = RattiType.amountHero, color = tinta)
        detalleHero(meta)?.let { detalle ->
            Text(text = detalle, style = RattiType.pocketCaption, color = secundario)
        }
        meta.fraccion?.let { fraccion ->
            Barra(
                fraccion = fraccion,
                relleno = if (oscuro) RattiColor.White else RattiColor.Ink,
                pista = RattiColor.White30,
                alto = 12.dp,
                forma = PistaHero,
            )
            FilaChips(chipsHito(fraccion))
        }
    }
}

@Composable
internal fun HeroDolares(dolares: DolaresUi) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Hero)
            .background(RattiColor.Lime)
            .padding(RattiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RattiSpace.rowPadding),
        ) {
            Avatar("D", TonoMeta.Lime, grande = true)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.ahorros_destino_usdc),
                    style = RattiType.overline,
                    color = RattiColor.Ink,
                )
                Text(
                    text = stringResource(R.string.ahorros_nombre_dolares),
                    style = RattiType.rowTitle,
                    color = RattiColor.Ink,
                )
            }
        }
        Text(text = usdc(dolares.total), style = RattiType.amountHero, color = RattiColor.Ink)
        Text(
            text = stringResource(
                R.string.ahorros_sin_asignar_fondos,
                dolaresCortos(dolares.sinAsignar),
                dolares.objetivos.size,
            ),
            style = RattiType.pocketCaption,
            color = RattiColor.Ink72,
        )
    }
}

@Composable
internal fun FilaAporte(aporte: AporteMes) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = RattiSpace.sectionInner),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner),
    ) {
        Text(text = mesDeAporte(aporte), style = RattiType.sobraLineaTitle, color = RattiColor.Ink)
        aporte.hito?.let { hito ->
            Text(
                text = stringResource(R.string.ahorros_hito_mes, hito),
                modifier = Modifier
                    .clip(Pastilla)
                    .background(RattiColor.Lime)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                style = RattiType.overline,
                color = RattiColor.Ink,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(text = montoConSigno(aporte.neto), style = RattiType.sobraLineaTitle, color = RattiColor.Ink)
    }
}

@Composable
private fun FilaChips(chips: List<ChipHito>) {
    Row(horizontalArrangement = Arrangement.spacedBy(RattiSpace.sectionInner)) {
        chips.forEach { chip ->
            val texto = if (chip.palabraListo) {
                stringResource(R.string.ahorros_chip_listo, chip.porcentaje)
            } else {
                stringResource(R.string.ahorros_chip, chip.porcentaje)
            }
            Text(
                text = texto,
                modifier = Modifier
                    .clip(Pastilla)
                    .background(if (chip.listo) RattiColor.Ink else RattiColor.White30)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = RattiType.overline,
                color = if (chip.listo) RattiColor.White else RattiColor.Ink,
            )
        }
    }
}

@Composable
private fun Avatar(inicial: String, tono: TonoMeta, grande: Boolean) {
    val lado = if (grande) 40.dp else 24.dp
    val radio = if (grande) 20.dp else 12.dp
    val fondo = if (grande) RattiColor.White else colorDe(tono)
    val tinta = if (!grande && tono == TonoMeta.Cobalt) RattiColor.White else RattiColor.Ink
    Box(
        modifier = Modifier
            .size(lado)
            .clip(RoundedCornerShape(radio))
            .background(fondo),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = inicial,
            style = if (grande) RattiType.chartTitle else RattiType.overline,
            color = tinta,
        )
    }
}

@Composable
private fun Barra(
    fraccion: Float,
    relleno: Color,
    pista: Color,
    alto: androidx.compose.ui.unit.Dp,
    forma: RoundedCornerShape,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(alto)
            .clip(forma)
            .background(pista),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraccion.coerceIn(0f, 1f))
                .background(relleno),
        )
    }
}

@Composable
private fun etiquetaDe(meta: MetaResumen): String = when (meta.clase) {
    ClaseMeta.Colchon -> stringResource(R.string.ahorros_destino_pesos)
    ClaseMeta.Casa -> stringResource(R.string.ahorros_destino_voog)
    ClaseMeta.Fondo, ClaseMeta.Gustos -> stringResource(R.string.ahorros_fondo_usdc)
}

@Composable
private fun montoDe(meta: MetaResumen): String = when {
    meta.montoPesos != null -> pesosDe(meta.montoPesos)
    meta.montoUsd != null && meta.clase == ClaseMeta.Casa -> dolares(meta.montoUsd)
    meta.montoUsd != null -> dolaresCortos(meta.montoUsd)
    else -> stringResource(R.string.ahorros_no_disponible)
}

@Composable
private fun detalleTile(meta: MetaResumen): String? = when (meta.clase) {
    ClaseMeta.Gustos -> stringResource(R.string.ahorros_fondo_sin_meta)
    ClaseMeta.Casa -> if (meta.metaUsd != null) {
        stringResource(R.string.ahorros_meta_casa, dolares(meta.metaUsd))
    } else {
        stringResource(R.string.ahorros_sin_meta_fija)
    }
    ClaseMeta.Colchon, ClaseMeta.Fondo -> progreso(meta.porcentaje, faltanteDe(meta))
}

@Composable
private fun detalleHero(meta: MetaResumen): String? = when (meta.clase) {
    ClaseMeta.Colchon -> progresoHeroPesos(meta)
    ClaseMeta.Fondo -> progresoHeroUsd(meta)
    ClaseMeta.Gustos -> stringResource(R.string.ahorros_fondo_sin_meta)
    ClaseMeta.Casa -> detallePrecioCasa(meta)
}

@Composable
private fun progresoHeroPesos(meta: MetaResumen): String? {
    val metaPesos = meta.metaPesos ?: return stringResource(R.string.ahorros_sin_meta)
    val porcentaje = meta.porcentaje ?: return stringResource(R.string.ahorros_de_meta, pesosDe(metaPesos))
    val faltan = meta.faltanPesos ?: return null
    val entero = porcentajeEntero(porcentaje)
    return when {
        faltan > 0L -> stringResource(R.string.ahorros_hero_de, entero, pesosDe(metaPesos), pesosDe(faltan))
        faltan < 0L -> stringResource(
            R.string.ahorros_hero_pasaste,
            entero,
            pesosDe(metaPesos),
            pesosDe(-faltan),
        )
        else -> stringResource(R.string.ahorros_hero_llegaste, entero, pesosDe(metaPesos))
    }
}

@Composable
private fun progresoHeroUsd(meta: MetaResumen): String? {
    val metaUsd = meta.metaUsd ?: return stringResource(R.string.ahorros_sin_meta)
    val faltan = meta.faltanUsd ?: return stringResource(R.string.ahorros_de_meta, dolaresCortos(metaUsd))
    return when {
        faltan > 0.0 -> stringResource(R.string.ahorros_faltan, dolaresCortos(metaUsd), dolaresCortos(faltan))
        faltan < 0.0 -> stringResource(R.string.ahorros_pasaste_meta, dolaresCortos(metaUsd), dolaresCortos(-faltan))
        else -> stringResource(R.string.ahorros_llegaste, dolaresCortos(metaUsd))
    }
}

@Composable
private fun progreso(porcentaje: Double?, faltante: String?): String? {
    val entero = porcentaje?.let(::porcentajeEntero) ?: return stringResource(R.string.ahorros_sin_meta)
    if (faltante == null) return stringResource(R.string.ahorros_progreso_llegaste, entero)
    if (faltante.startsWith("−")) {
        return stringResource(R.string.ahorros_progreso_pasaste, entero, faltante.removePrefix("−"))
    }
    return stringResource(R.string.ahorros_progreso_faltan, entero, faltante)
}

@Composable
private fun detallePrecioCasa(meta: MetaResumen): String {
    val precio = meta.precioUsd
    val fecha = meta.fechaPrecio
    return when {
        precio != null && fecha != null -> stringResource(
            R.string.ahorros_precio_fecha,
            dolares(precio),
            fechaCorta(fecha),
        )
        precio != null -> stringResource(R.string.ahorros_precio, dolares(precio))
        else -> stringResource(R.string.ahorros_sin_precio)
    }
}

@Composable
private fun faltanteDe(meta: MetaResumen): String? = when {
    meta.faltanPesos != null && meta.faltanPesos > 0L -> pesosDe(meta.faltanPesos)
    meta.faltanPesos != null && meta.faltanPesos < 0L -> "−${pesosDe(-meta.faltanPesos)}"
    meta.faltanPesos == 0L -> null
    meta.faltanUsd != null && meta.faltanUsd > 0.0 -> dolaresCortos(meta.faltanUsd)
    meta.faltanUsd != null && meta.faltanUsd < 0.0 -> "−${dolaresCortos(-meta.faltanUsd)}"
    meta.faltanUsd == 0.0 -> null
    else -> null
}

@Composable
private fun usdONo(valor: Double?): String = valor?.let(::dolares) ?: stringResource(R.string.ahorros_no_disponible)
