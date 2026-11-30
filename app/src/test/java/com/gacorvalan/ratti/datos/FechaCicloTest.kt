package com.gacorvalan.ratti.datos

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FechaCicloTest {
    private val inicio = LocalDate.of(2026, 10, 27)
    private val cierre = LocalDate.of(2026, 11, 26)

    @Test
    fun elDiaAnteriorAlInicioPasaAlMesSiguiente() {
        val fecha = fechaDeDiaEnCiclo(5, inicio, cierre)

        assertEquals(LocalDate.of(2026, 11, 5), fecha.fecha)
        assertFalse(fecha.aproximada)
    }

    @Test
    fun elDiaDentroDelMesDeInicioSeQuedaAhi() {
        val fecha = fechaDeDiaEnCiclo(30, inicio, cierre)

        assertEquals(LocalDate.of(2026, 10, 30), fecha.fecha)
        assertFalse(fecha.aproximada)
    }

    @Test
    fun elDiaDelCierreCaeEnElCierre() {
        val fecha = fechaDeDiaEnCiclo(26, inicio, cierre)

        assertEquals(cierre, fecha.fecha)
        assertFalse(fecha.aproximada)
    }

    @Test
    fun elDia31SeAjustaAlUltimoDiaDelMes() {
        val fecha = fechaDeDiaEnCiclo(31, LocalDate.of(2026, 2, 27), LocalDate.of(2026, 3, 26))

        assertEquals(LocalDate.of(2026, 2, 28), fecha.fecha)
        assertFalse(fecha.aproximada)
    }

    @Test
    fun sinDiaUsaElCierreYLoMarcaAproximado() {
        val vacio = fechaDeDiaEnCiclo(null, inicio, cierre)
        val invalido = fechaDeDiaEnCiclo(0, inicio, cierre)

        assertEquals(cierre, vacio.fecha)
        assertTrue(vacio.aproximada)
        assertEquals(cierre, invalido.fecha)
        assertTrue(invalido.aproximada)
    }

    @Test
    fun unDiaQueNoEntraEnElCicloTambienQuedaEnElCierre() {
        val corto = fechaDeDiaEnCiclo(10, LocalDate.of(2026, 3, 21), LocalDate.of(2026, 4, 5))

        assertEquals(LocalDate.of(2026, 4, 5), corto.fecha)
        assertTrue(corto.aproximada)
    }
}
