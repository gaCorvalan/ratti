package com.gacorvalan.ratti.datos

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterpretarMovimientosAhorroTest {
    @Test
    fun leeLaTablaYSalteaFilasSinFecha() {
        val grilla = Grilla(
            listOf(
                listOf(ValorCrudo.Texto("Movimientos de ahorro")),
                listOf(ValorCrudo.Texto("Una fila por movimiento.")),
                emptyList(),
                listOf(
                    ValorCrudo.Texto("Fecha"),
                    ValorCrudo.Texto("Bolsillo"),
                    ValorCrudo.Texto("Tipo"),
                    ValorCrudo.Texto("Objetivo"),
                    ValorCrudo.Texto("Monto"),
                    ValorCrudo.Texto("Unidad"),
                ),
                listOf(
                    ValorCrudo.Texto("01/10/2026"),
                    ValorCrudo.Texto("ARS"),
                    ValorCrudo.Texto("Aporte"),
                    ValorCrudo.Texto("COLCHON"),
                    ValorCrudo.Numero(100_000.0),
                    ValorCrudo.Texto("ARS"),
                ),
                listOf(
                    ValorCrudo.Texto("sin fecha"),
                    ValorCrudo.Texto("ARS"),
                    ValorCrudo.Texto("Aporte"),
                    ValorCrudo.Texto("COLCHON"),
                    ValorCrudo.Numero(1.0),
                    ValorCrudo.Texto("ARS"),
                ),
            ),
        )

        val movimientos = interpretarMovimientosAhorro(grilla)

        assertEquals(1, movimientos.size)
        assertEquals(LocalDate.of(2026, 10, 1), movimientos[0].fecha)
        assertEquals("ARS", movimientos[0].bolsillo)
        assertEquals("Aporte", movimientos[0].tipo)
        assertEquals("COLCHON", movimientos[0].objetivo)
        assertEquals(100_000.0, movimientos[0].monto, 0.001)
    }

    @Test
    fun sinTablaNoInventaMovimientos() {
        assertTrue(interpretarMovimientosAhorro(Grilla(emptyList())).isEmpty())
    }
}
