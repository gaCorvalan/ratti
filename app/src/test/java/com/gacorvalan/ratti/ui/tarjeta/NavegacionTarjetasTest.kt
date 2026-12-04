package com.gacorvalan.ratti.ui.tarjeta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavegacionTarjetasTest {
    private val tarjetas = listOf(
        TarjetaNav("0-Amex", "Amex"),
        TarjetaNav("1-Visa", "Visa"),
    )

    @Test
    fun entrarDesdeLaTabBarAbreVisaEnResumen() {
        val estado = entradaDesdeTabBar()

        assertNull(estado.tarjetaId)
        assertEquals(PestanaTarjeta.Resumen, estado.pestana)
        assertEquals(1, indiceVisible(tarjetas, estado.tarjetaId))
    }

    @Test
    fun volverAEntrarDesdeLaTabBarNoRecuerdaLaUltima() {
        val enCuotasDeAmex = alCambiarTarjeta(
            entradaDesdeTabBar().copy(pestana = PestanaTarjeta.Cuotas),
            "0-Amex",
        )

        val deNuevo = entradaDesdeTabBar()

        assertEquals("0-Amex", enCuotasDeAmex.tarjetaId)
        assertEquals(PestanaTarjeta.Cuotas, enCuotasDeAmex.pestana)
        assertNull(deNuevo.tarjetaId)
        assertEquals(PestanaTarjeta.Resumen, deNuevo.pestana)
        assertEquals(1, indiceVisible(tarjetas, deNuevo.tarjetaId))
    }

    @Test
    fun entrarDesdeInicioAbreLaTarjetaTocadaEnResumen() {
        val estado = entradaDesdeInicio("0-Amex")

        assertEquals("0-Amex", estado.tarjetaId)
        assertEquals(PestanaTarjeta.Resumen, estado.pestana)
        assertEquals(0, indiceVisible(tarjetas, estado.tarjetaId))
    }

    @Test
    fun deslizarMantieneLaPestana() {
        val enCuotas = entradaDesdeInicio("1-Visa").copy(pestana = PestanaTarjeta.Cuotas)
        val amex = alCambiarTarjeta(enCuotas, "0-Amex")

        assertEquals("0-Amex", amex.tarjetaId)
        assertEquals(PestanaTarjeta.Cuotas, amex.pestana)
        assertEquals(0, indiceVisible(tarjetas, amex.tarjetaId))
    }

    @Test
    fun unaTarjetaQueNoEstaNoMuestraHero() {
        assertNull(indiceVisible(tarjetas, "9-Otra"))
        assertNull(indiceVisible(emptyList(), null))
    }

    @Test
    fun sinVisaLaTabBarAbreLaPrimera() {
        val soloAmex = listOf(TarjetaNav("0-Amex", "Amex"))

        assertEquals(0, indiceVisible(soloAmex, entradaDesdeTabBar().tarjetaId))
    }

    @Test
    fun atrasDesdeTarjetasVuelveAInicio() {
        assertEquals(SeccionPrincipal.Inicio, seccionTrasAtras(SeccionPrincipal.Tarjetas))
        assertNull(seccionTrasAtras(SeccionPrincipal.Inicio))
        assertNull(seccionTrasAtras(SeccionPrincipal.Ahorros))
        assertNull(seccionTrasAtras(SeccionPrincipal.Historial))
    }

    @Test
    fun losPuntosSiguenElDesliz() {
        assertEquals(20f, anchoPunto(0f), 0.01f)
        assertEquals(8f, anchoPunto(1f), 0.01f)
        assertEquals(14f, anchoPunto(0.5f), 0.01f)
        assertEquals(1f, opacidadPunto(0f), 0.01f)
        assertEquals(0.3f, opacidadPunto(1f), 0.01f)
        assertEquals(0.65f, opacidadPunto(0.5f), 0.01f)
    }
}
