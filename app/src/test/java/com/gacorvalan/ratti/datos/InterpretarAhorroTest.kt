package com.gacorvalan.ratti.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InterpretarAhorroTest {
    @Test
    fun lasColumnasNuevasSeLeenPorTituloYLaCeldaVaciaNoEsCero() {
        val meses = interpretarHistorial(planilla(), Grilla(emptyList()), "2026-11")
        val noviembre = meses.first { it.codigo == "2026-11" }
        val octubre = meses.first { it.codigo == "2026-10" }
        val agosto = meses.first { it.codigo == "2026-08" }

        assertEquals(1_500_000.0, noviembre.ahorro.sueldoArs)
        assertEquals(650.0, noviembre.ahorro.sueldoUsdc)
        assertEquals(500_000.0, noviembre.ahorro.alquiler)
        assertEquals(400_000.0, noviembre.ahorro.tarjetas)
        assertEquals(100_000.0, noviembre.ahorro.imprevistos)
        assertEquals(450_000.0, noviembre.ahorro.ahorroArs)
        assertEquals(600.0, noviembre.ahorro.ahorroUsdc)
        assertEquals(50_000.0, noviembre.ahorro.otrosArs)
        assertEquals(50.0, noviembre.ahorro.otrosUsdc)

        assertEquals(-90_000.0, octubre.ahorro.ahorroArs)
        assertNull(octubre.ahorro.sueldoArs)
        assertNull(octubre.ahorro.ahorroUsdc)

        assertNull(agosto.ahorro.ahorroArs)
        assertNull(agosto.ahorro.ahorroUsdc)
        assertNull(agosto.ahorro.sueldoArs)
        assertNull(agosto.ahorro.otrosArs)
        assertNull(agosto.ahorro.otrosUsdc)
    }

    @Test
    fun sinEsasColumnasElAhorroQuedaVacio() {
        val grilla = Grilla(
            listOf(
                fila("Ciclo", "Tope", "Gasto neto"),
                fila("2026-11", 1000, 400),
            ),
        )
        val mes = interpretarHistorial(grilla, Grilla(emptyList()), "2026-11").single()
        assertNull(mes.ahorro.ahorroArs)
        assertNull(mes.ahorro.otrosArs)
        assertEquals(400.0, mes.gasto, 0.0)
    }

    private fun planilla(): Grilla = Grilla(
        listOf(
            fila(
                "Ciclo", "Tope", "Gasto neto",
                "Sueldo ARS", "Sueldo USDC", "Alquiler parte",
                "Tarjetas pagadas (ciclo anterior)", "Imprevistos de ahorros",
                "Ahorro del mes ARS", "Ahorro del mes USDC",
                "Otros débitos del mes (extra)",
            ),
            fila(
                "2026-11", 1_300_000, 1_020_749,
                1_500_000, 650, 500_000, 400_000, 100_000, 450_000, 600,
                "50.000 + 50 USDC",
            ),
            fila(
                "2026-10", 1_300_000, 1_187_000,
                null, null, null, null, null, -90_000, null, 40_000,
            ),
            fila(
                "2026-08", 1_300_000, 1_098_000,
                null, null, null, null, null, null, null, null,
            ),
        ),
    )

    private fun fila(vararg valores: Any?): List<ValorCrudo?> = valores.map { valor ->
        when (valor) {
            null -> null
            is String -> ValorCrudo.Texto(valor)
            is Number -> ValorCrudo.Numero(valor.toDouble())
            else -> error("dato de ejemplo")
        }
    }
}
