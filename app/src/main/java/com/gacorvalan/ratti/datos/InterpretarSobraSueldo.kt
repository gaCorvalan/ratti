package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.datos.modelo.SobraSueldo
import com.gacorvalan.ratti.datos.modelo.TarjetasCicloCerrado
import java.time.LocalDate
import java.time.YearMonth

/** Fila de Próximo mes con la parte de Gabriel, no el total de la casa. */
private val ETIQUETA_TU_PARTE = listOf("alquiler + servicios (tu parte)")

/** Fila del semáforo (F47). No coincide con «Casa (alquiler + servicios)» de F44. */
private val ETIQUETA_PARTE_GABRIEL = listOf("parte de gabriel")

private val COLUMNAS_MONTO_APORTE = listOf("monto", "importe", "aporte", "reintegro")

/**
 * Lee los datos existentes sin agregar ni modificar rangos de la planilla.
 * Sueldo y parte de la casa son opcionales para no convertir una celda vacía en un sobrante ficticio.
 * ARQ (C26) no entra en esta cuenta.
 */
internal fun interpretarSobraSueldo(
    semaforo: Grilla,
    proximoMes: Grilla,
    movimientos: Grilla,
    aportes: Grilla,
    historial: Grilla,
    codigoCiclo: String,
): SobraSueldo {
    return SobraSueldo(
        sueldo = numeroDe(semaforo.valor(25, 2))?.takeIf { it > 0.0 },
        fechaCobro = fechaEtiquetada(
            semaforo,
            listOf("fecha de cobro", "dia de cobro", "proximo cobro"),
        ),
        vivienda = parteDeGabriel(semaforo, proximoMes),
        tarjetasCicloCerrado = tarjetasCicloCerrado(historial, movimientos, codigoCiclo),
        gastosNoTarjetaCiclo = gastosNoTarjeta(movimientos, codigoCiclo),
        reintegrosCiclo = reintegrosDelCiclo(aportes, codigoCiclo),
        inicioCiclo = inicioDelCiclo(semaforo, historial, codigoCiclo),
    )
}

/**
 * Primero la fila «Alquiler + servicios (tu parte)» de Próximo mes.
 * Si no está, «Parte de Gabriel» del semáforo. Las etiquetas sueltas
 * («vivienda», «alquiler») agarran el total de la casa y no se usan.
 */
private fun parteDeGabriel(semaforo: Grilla, proximoMes: Grilla): Double? {
    return montoEtiquetado(proximoMes, ETIQUETA_TU_PARTE)
        ?: montoEtiquetado(semaforo, ETIQUETA_PARTE_GABRIEL)
        ?: montoEtiquetado(semaforo, ETIQUETA_TU_PARTE)
        ?: montoEtiquetado(proximoMes, ETIQUETA_PARTE_GABRIEL)
}

/**
 * El ciclo no arranca siempre al día siguiente de «cierre menos un mes».
 * Vale la columna Inicio del Historial, y si falta, el cierre anterior (C6) más un día.
 */
private fun inicioDelCiclo(
    semaforo: Grilla,
    historial: Grilla,
    codigoCiclo: String,
): LocalDate? {
    val tabla = tablaHistorial(historial)
    val fila = filaDelCiclo(tabla, codigoCiclo)
    if (tabla != null && fila != null) {
        tabla.fecha(fila, tabla.columna("inicio"))?.let { return it }
    }
    val cierreAnterior = fechaDe(semaforo.valor(6, 2)) ?: return null
    return cierreAnterior.plusDays(1)
}

private fun tarjetasCicloCerrado(
    historial: Grilla,
    movimientos: Grilla,
    codigoCiclo: String,
): TarjetasCicloCerrado? {
    val codigoCerrado = runCatching {
        YearMonth.parse(codigoCiclo).minusMonths(1).toString()
    }.getOrNull() ?: return null
    val tabla = tablaHistorial(historial)
    val fila = filaDelCiclo(tabla, codigoCerrado)
    if (tabla != null && fila != null) {
        val visa = tabla.numero(fila, tabla.columnaCon("visa"))
        val amex = tabla.numero(fila, tabla.columnaCon("amex"))
        if (visa != null && amex != null) {
            return TarjetasCicloCerrado(visa = visa, amex = amex, combinado = visa + amex)
        }
    }
    val variables = sumaMovimientosTarjeta(movimientos, codigoCerrado)
    if (fila == null && variables == 0.0) return null
    val fijos = if (tabla != null && fila != null) {
        tabla.numero(fila, tabla.columnaCon("fijos", "comprometido")) ?: 0.0
    } else {
        0.0
    }
    return TarjetasCicloCerrado(combinado = fijos + variables)
}

/** Misma búsqueda que el historial: un título de la fila 1 que diga «ciclo» no alcanza. */
private fun tablaHistorial(historial: Grilla): Tabla? =
    historial.tabla("ciclo", "tope", "gasto neto")

private fun filaDelCiclo(tabla: Tabla?, codigo: String): List<ValorCrudo?>? {
    if (tabla == null) return null
    val colCiclo = tabla.columna("ciclo") ?: return null
    return tabla.filasDatos.firstOrNull { fila ->
        codigoCiclo(tabla.texto(fila, colCiclo).orEmpty()) == codigo
    }
}

/**
 * Busca una etiqueta y toma el primer importe que aparece a su derecha en esa fila.
 * No usa montos de categorías como «Casa/hogar» ni el total de la casa.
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
 * Suma todas las filas de Aportes del ciclo, por la columna Ciclo.
 * No filtra por palabras: el total es el de «Total aportes».
 * El ciclo cerrado no entra.
 */
private fun reintegrosDelCiclo(aportes: Grilla, codigoCiclo: String): Double? {
    val tabla = tablaAportes(aportes) ?: return null
    val colCiclo = tabla.columna("ciclo") ?: tabla.columnaCon("ciclo") ?: return null
    val colMonto = COLUMNAS_MONTO_APORTE.firstNotNullOfOrNull { nombre ->
        tabla.columna(nombre) ?: tabla.columnaCon(nombre)
    } ?: return null
    var total = 0.0
    for (fila in tabla.filasDatos) {
        if (codigoCiclo(tabla.texto(fila, colCiclo).orEmpty()) != codigoCiclo) continue
        total += tabla.numero(fila, colMonto) ?: continue
    }
    return total
}

private fun tablaAportes(aportes: Grilla): Tabla? {
    for (monto in COLUMNAS_MONTO_APORTE) {
        aportes.tabla("ciclo", monto)?.let { return it }
    }
    return null
}
