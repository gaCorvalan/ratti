package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.datos.modelo.MesHistorial
import com.gacorvalan.ratti.datos.modelo.SobraSueldo
import com.gacorvalan.ratti.datos.modelo.TarjetasCicloCerrado
import java.time.LocalDate
import java.time.YearMonth

private val ETIQUETAS_VIVIENDA = listOf(
    "parte de la vivienda",
    "parte de vivienda",
    "parte de la casa",
    "vivienda",
    "alquiler",
)

/**
 * Lee los datos existentes sin agregar ni modificar rangos de la planilla.
 * Sueldo y vivienda son opcionales para no convertir una celda vacía en un sobrante ficticio.
 */
internal fun interpretarSobraSueldo(
    semaforo: Grilla,
    proximoMes: Grilla,
    movimientos: Grilla,
    aportes: Grilla,
    historial: Grilla,
    meses: List<MesHistorial>,
    codigoCiclo: String,
    cierre: LocalDate,
    hoy: LocalDate,
): SobraSueldo {
    val inicioCiclo = cierre.minusMonths(1).plusDays(1)
    return SobraSueldo(
        sueldo = numeroDe(semaforo.valor(25, 2))?.takeIf { it > 0.0 },
        fechaCobro = fechaEtiquetada(
            semaforo,
            listOf("fecha de cobro", "dia de cobro", "proximo cobro"),
        ),
        vivienda = montoEtiquetado(semaforo, ETIQUETAS_VIVIENDA)
            ?: montoEtiquetado(proximoMes, ETIQUETAS_VIVIENDA),
        tarjetasCicloCerrado = tarjetasCicloCerrado(historial, meses, codigoCiclo),
        gastosNoTarjetaCiclo = gastosNoTarjeta(movimientos, inicioCiclo, minOf(hoy, cierre)),
        reintegrosCiclo = reintegrosDelCiclo(aportes, inicioCiclo, minOf(hoy, cierre)),
    )
}

private fun tarjetasCicloCerrado(
    historial: Grilla,
    meses: List<MesHistorial>,
    codigoCiclo: String,
): TarjetasCicloCerrado? {
    val codigoCerrado = runCatching {
        YearMonth.parse(codigoCiclo).minusMonths(1).toString()
    }.getOrNull() ?: return null
    val mes = meses.firstOrNull { it.codigo == codigoCerrado }
    val tabla = historial.tabla("ciclo") ?: return mes?.let {
        TarjetasCicloCerrado(combinado = it.gasto)
    }
    val colCiclo = tabla.columna("ciclo") ?: return mes?.let {
        TarjetasCicloCerrado(combinado = it.gasto)
    }
    val fila = tabla.filasDatos.firstOrNull { fila ->
        codigoCiclo(tabla.texto(fila, colCiclo).orEmpty()) == codigoCerrado
    }
    val visa = fila?.let { tabla.numero(it, tabla.columnaCon("visa")) }
    val amex = fila?.let { tabla.numero(it, tabla.columnaCon("amex")) }
    if (visa != null && amex != null) {
        return TarjetasCicloCerrado(visa = visa, amex = amex, combinado = visa + amex)
    }
    return mes?.let { TarjetasCicloCerrado(combinado = it.gasto) }
}

/**
 * Busca una etiqueta de vivienda y toma el primer importe que aparece a su derecha en esa fila.
 * No usa montos de categorías como «Casa/hogar» ni calcula un importe aproximado.
 */
private fun montoEtiquetado(grilla: Grilla, etiquetas: List<String>): Double? {
    for (fila in grilla.filas) {
        for ((indice, celda) in fila.withIndex()) {
            val texto = textoPlano(celda)?.let(::normalizar) ?: continue
            if (etiquetas.none { normalizar(it) in texto }) continue
            for (columna in indice + 1 until fila.size) {
                val monto = numeroDe(fila[columna])
                if (monto != null && monto >= 0.0) return monto
            }
        }
    }
    return null
}

private fun fechaEtiquetada(grilla: Grilla, etiquetas: List<String>): LocalDate? {
    for (fila in grilla.filas) {
        for ((indice, celda) in fila.withIndex()) {
            val texto = textoPlano(celda)?.let(::normalizar) ?: continue
            if (etiquetas.none { normalizar(it) in texto }) continue
            for (columna in indice + 1 until fila.size) {
                fechaDe(fila[columna])?.let { return it }
            }
        }
    }
    return null
}

/**
 * La pestaña Aportes puede tener distintos encabezados. Solo suma filas identificadas
 * explícitamente como reintegros/devoluciones y excluye alquileres.
 */
private fun reintegrosDelCiclo(
    aportes: Grilla,
    inicio: LocalDate,
    fin: LocalDate,
): Double? {
    val tabla = aportes.tabla("fecha") ?: return null
    val colFecha = tabla.columnaCon("fecha") ?: return null
    val colMonto = tabla.columnaCon("monto")
        ?: tabla.columnaCon("importe")
        ?: tabla.columnaCon("aporte")
        ?: tabla.columnaCon("reintegro")
        ?: return null
    val columnasTexto = tabla.columnas.values.distinct().filter { it != colFecha && it != colMonto }
    var total = 0.0
    for (fila in tabla.filasDatos) {
        val fecha = tabla.fecha(fila, colFecha) ?: continue
        if (fecha < inicio || fecha > fin) continue
        val texto = columnasTexto.mapNotNull { tabla.texto(fila, it) }
            .joinToString(" ")
            .let(::normalizar)
        if (texto.isBlank()) continue
        if ("alquiler" in texto) continue
        if ("reintegro" !in texto && "devolucion" !in texto && "reembolso" !in texto) continue
        total += tabla.numero(fila, colMonto)?.coerceAtLeast(0.0) ?: continue
    }
    // La pestaña y sus columnas se pudieron leer: no tener filas del ciclo equivale a cero.
    return total
}
