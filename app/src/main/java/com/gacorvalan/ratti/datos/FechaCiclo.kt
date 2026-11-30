package com.gacorvalan.ratti.datos

import java.time.LocalDate

/**
 * Día de débito ya ubicado en el ciclo.
 * [aproximada] es verdadero cuando no había día, o cuando ese día no entra
 * entre el inicio y el cierre: en ese caso [fecha] es el cierre.
 */
internal data class FechaEnCiclo(
    val fecha: LocalDate,
    val aproximada: Boolean,
)

/**
 * Lleva un día 1–31 al ciclo que va de [inicio] (cierre anterior + 1) a [cierre].
 * Si el día cae antes del inicio, pasa al mes siguiente. Si la celda está vacía,
 * se usa el cierre y la fecha queda marcada como aproximada.
 */
internal fun fechaDeDiaEnCiclo(dia: Int?, inicio: LocalDate, cierre: LocalDate): FechaEnCiclo {
    if (dia == null || dia !in 1..31) return FechaEnCiclo(cierre, aproximada = true)
    val enElMesDeInicio = diaDelMes(inicio, dia)
    val ubicada = if (enElMesDeInicio.isBefore(inicio)) {
        diaDelMes(inicio.plusMonths(1), dia)
    } else {
        enElMesDeInicio
    }
    if (ubicada.isBefore(inicio) || ubicada.isAfter(cierre)) {
        return FechaEnCiclo(cierre, aproximada = true)
    }
    return FechaEnCiclo(ubicada, aproximada = false)
}

private fun diaDelMes(base: LocalDate, dia: Int): LocalDate {
    val tope = base.lengthOfMonth()
    return base.withDayOfMonth(dia.coerceAtMost(tope))
}
