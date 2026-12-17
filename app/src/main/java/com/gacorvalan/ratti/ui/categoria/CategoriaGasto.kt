package com.gacorvalan.ratti.ui.categoria

import com.gacorvalan.ratti.datos.normalizar

/** Las 11 categorías de la planilla, más el respaldo que elige el ícono de la fila. */
enum class CategoriaGasto {
    Super,
    Transporte,
    ComidaFuera,
    Suscripciones,
    Ocio,
    CasaHogar,
    Mascotas,
    Salud,
    Fijos,
    Extraordinario,
    Otros,
    Generico,
}

/**
 * Compara sin mayúsculas, espacios de más ni tildes.
 * `Casa/hogar` y `Casa y hogar` son la misma.
 * Vacío o cualquier otro texto cae en [CategoriaGasto.Generico].
 */
internal fun categoriaDe(texto: String): CategoriaGasto {
    val clave = normalizar(texto).replace('/', ' ').replace(Regex("\\s+"), " ").trim()
    if (clave.isEmpty()) return CategoriaGasto.Generico
    return CLAVES[clave] ?: CategoriaGasto.Generico
}

private val CLAVES = mapOf(
    "super" to CategoriaGasto.Super,
    "transporte" to CategoriaGasto.Transporte,
    "comida fuera" to CategoriaGasto.ComidaFuera,
    "suscripciones" to CategoriaGasto.Suscripciones,
    "ocio" to CategoriaGasto.Ocio,
    "casa hogar" to CategoriaGasto.CasaHogar,
    "casa y hogar" to CategoriaGasto.CasaHogar,
    "mascotas" to CategoriaGasto.Mascotas,
    "salud" to CategoriaGasto.Salud,
    "fijos" to CategoriaGasto.Fijos,
    "extraordinario" to CategoriaGasto.Extraordinario,
    "otros" to CategoriaGasto.Otros,
)
