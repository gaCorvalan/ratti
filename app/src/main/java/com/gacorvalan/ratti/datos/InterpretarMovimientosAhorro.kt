package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.datos.modelo.MovimientoAhorro

/**
 * Una fila por movimiento. Si la pestaña no tiene la tabla, no hay historia:
 * la pantalla no completa los meses con números de ejemplo.
 */
internal fun interpretarMovimientosAhorro(grilla: Grilla): List<MovimientoAhorro> {
    val tabla = grilla.tabla("fecha", "bolsillo", "tipo", "monto") ?: return emptyList()
    val colFecha = tabla.columna("fecha") ?: return emptyList()
    val colBolsillo = tabla.columna("bolsillo") ?: return emptyList()
    val colTipo = tabla.columna("tipo") ?: return emptyList()
    val colMonto = tabla.columna("monto") ?: return emptyList()
    val colObjetivo = tabla.columna("objetivo")
    val colUnidad = tabla.columna("unidad")
    return tabla.filasDatos.mapNotNull { fila ->
        val fecha = tabla.fecha(fila, colFecha) ?: return@mapNotNull null
        val monto = tabla.numero(fila, colMonto) ?: return@mapNotNull null
        val bolsillo = tabla.texto(fila, colBolsillo) ?: return@mapNotNull null
        val tipo = tabla.texto(fila, colTipo) ?: return@mapNotNull null
        MovimientoAhorro(
            fecha = fecha,
            bolsillo = bolsillo,
            tipo = tipo,
            objetivo = tabla.texto(fila, colObjetivo),
            monto = monto,
            unidad = tabla.texto(fila, colUnidad),
        )
    }
}
