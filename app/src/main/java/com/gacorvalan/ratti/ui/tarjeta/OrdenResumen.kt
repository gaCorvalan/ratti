package com.gacorvalan.ratti.ui.tarjeta

import com.gacorvalan.ratti.datos.normalizar
import com.gacorvalan.ratti.ui.categoria.CategoriaGasto
import java.time.LocalDate
import java.util.Locale

internal enum class OrdenResumen {
    FechaReciente,
    FechaVieja,
    MontoMayor,
    MontoMenor,
    Tipo,
    Categoria,
}

internal enum class TipoItem {
    Fijo,
    Suscripcion,
    Cuota,
    Consumo,
}

/** Una fila del resumen, de consumos o el dato que alimenta la cuota en la lista unificada. */
internal data class ItemResumen(
    val id: String,
    val titulo: String,
    val monto: Long,
    val tipo: TipoItem,
    val fecha: LocalDate?,
    val aproximada: Boolean,
    val categoria: String,
    /** "3 de 6", solo en cuotas. */
    val avance: String?,
    val rubro: CategoriaGasto,
)

internal sealed interface BloqueResumen {
    data class Fila(val item: ItemResumen) : BloqueResumen
    data class Subtotal(val tipo: TipoItem, val monto: Long, val cantidad: Int) : BloqueResumen
}

internal fun etiquetaDe(tipo: TipoItem): String = when (tipo) {
    TipoItem.Fijo -> "FIJO"
    TipoItem.Suscripcion -> "SUSCRIPCIÓN"
    TipoItem.Cuota -> "CUOTA"
    TipoItem.Consumo -> "CONSUMO"
}

internal fun tituloGrupo(tipo: TipoItem): String = when (tipo) {
    TipoItem.Fijo -> "Fijos"
    TipoItem.Suscripcion -> "Suscripciones"
    TipoItem.Cuota -> "Cuotas"
    TipoItem.Consumo -> "Consumos"
}

/**
 * El chip ya dice el tipo. Acá va la fecha y, si suma algo distinto, la categoría.
 * En una cuota, en vez de la categoría va el avance "n de m".
 * La fecha aproximada (día de débito vacío) lleva "~".
 */
internal fun metaDe(item: ItemResumen): String {
    val fecha = item.fecha?.let { dia ->
        val corta = fechaCorta(dia.dayOfMonth, dia.monthValue)
        if (item.aproximada) "~$corta" else corta
    }
    val extra = when {
        item.tipo == TipoItem.Cuota && !item.avance.isNullOrBlank() -> item.avance
        categoriaAporta(item) -> item.categoria.trim()
        else -> null
    }
    return listOfNotNull(fecha, extra).joinToString(" · ")
}

/**
 * Saca las filas de cada grupo plegado y deja el encabezado.
 * Si no hay encabezados, no esconde nada: los grupos solo existen con el orden Tipo.
 */
internal fun aplicarPlegado(
    bloques: List<BloqueResumen>,
    plegados: Set<TipoItem>,
): List<BloqueResumen> {
    if (plegados.isEmpty()) return bloques
    var grupoPlegado: TipoItem? = null
    val visibles = mutableListOf<BloqueResumen>()
    for (bloque in bloques) {
        when (bloque) {
            is BloqueResumen.Subtotal -> {
                grupoPlegado = bloque.tipo.takeIf { it in plegados }
                visibles += bloque
            }
            is BloqueResumen.Fila -> if (bloque.item.tipo != grupoPlegado) visibles += bloque
        }
    }
    return visibles
}

internal fun ordenarResumen(items: List<ItemResumen>, orden: OrdenResumen): List<BloqueResumen> {
    if (orden == OrdenResumen.Tipo) return agruparPorTipo(items)
    val ordenadas = when (orden) {
        OrdenResumen.FechaReciente -> items.sortedWith(porFechaReciente)
        OrdenResumen.FechaVieja -> items.sortedWith(porFechaVieja)
        OrdenResumen.MontoMayor -> items.sortedWith(compareByDescending<ItemResumen> { it.monto }.then(porFechaReciente))
        OrdenResumen.MontoMenor -> items.sortedWith(compareBy<ItemResumen> { it.monto }.then(porFechaReciente))
        OrdenResumen.Categoria -> items.sortedWith(porCategoria)
        OrdenResumen.Tipo -> items
    }
    return ordenadas.map { BloqueResumen.Fila(it) }
}

private val ORDEN_TIPO = listOf(
    TipoItem.Fijo,
    TipoItem.Suscripcion,
    TipoItem.Cuota,
    TipoItem.Consumo,
)

private fun agruparPorTipo(items: List<ItemResumen>): List<BloqueResumen> {
    val bloques = mutableListOf<BloqueResumen>()
    for (tipo in ORDEN_TIPO) {
        val grupo = items.filter { it.tipo == tipo }.sortedWith(porFechaReciente)
        if (grupo.isEmpty()) continue
        bloques += BloqueResumen.Subtotal(tipo, grupo.sumOf { it.monto }, grupo.size)
        bloques += grupo.map { BloqueResumen.Fila(it) }
    }
    return bloques
}

private val porFechaReciente = compareByDescending<ItemResumen> { it.fecha ?: LocalDate.MIN }
    .thenBy { it.titulo.lowercase(localeAr) }

private val porFechaVieja = compareBy<ItemResumen> { it.fecha ?: LocalDate.MAX }
    .thenBy { it.titulo.lowercase(localeAr) }

private val porCategoria = compareBy<ItemResumen> { claveCategoria(it.categoria) }
    .then(porFechaReciente)

private fun claveCategoria(categoria: String): String {
    val limpia = categoria.trim()
    if (limpia.isEmpty()) return "\uFFFF"
    return limpia.lowercase(localeAr)
}

private fun categoriaAporta(item: ItemResumen): Boolean {
    val categoria = normalizar(item.categoria)
    if (categoria.isBlank()) return false
    if (categoria in REDUNDANTES) return false
    return categoria != normalizar(etiquetaDe(item.tipo))
}

private val REDUNDANTES = setOf(
    "fijo",
    "fijos",
    "suscripcion",
    "suscripciones",
    "cuota",
    "cuotas",
    "consumo",
    "consumos",
    "servicio",
    "servicios",
    "seguro",
    "seguros",
)

private val localeAr: Locale = Locale.forLanguageTag("es-AR")
