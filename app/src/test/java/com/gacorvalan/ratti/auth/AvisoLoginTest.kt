package com.gacorvalan.ratti.auth

import org.junit.Assert.assertEquals
import org.junit.Test

class AvisoLoginTest {
    @Test
    fun avisoDeClasificaElFallo() {
        assertEquals(AvisoLogin.SinConexion, avisoDe(FalloSesion.Red))
        assertEquals(AvisoLogin.Cancelado, avisoDe(FalloSesion.Cancelado))
        assertEquals(AvisoLogin.SinPermiso, avisoDe(FalloSesion.SinPermiso))
        assertEquals(AvisoLogin.Error, avisoDe(FalloSesion.Otro))
    }

    @Test
    fun entrandoVuelveALaBienvenidaConElBotonOcupado() {
        for (aviso in AvisoLogin.entries) {
            assertEquals(
                PantallaAcceso(AvisoLogin.Ninguno, AccionLogin.Entrando, PieLogin.Permiso),
                pantallaAcceso(aviso, entrando = true),
            )
        }
    }

    @Test
    fun errorYSinConexionPidenReintentar() {
        assertEquals(
            PantallaAcceso(AvisoLogin.Error, AccionLogin.Reintentar, PieLogin.SigueFallando),
            pantallaAcceso(AvisoLogin.Error, entrando = false),
        )
        assertEquals(
            PantallaAcceso(AvisoLogin.SinConexion, AccionLogin.Reintentar, PieLogin.SigueFallando),
            pantallaAcceso(AvisoLogin.SinConexion, entrando = false),
        )
    }

    @Test
    fun elRestoVuelveAlBotonDeGoogle() {
        for (aviso in listOf(
            AvisoLogin.Ninguno,
            AvisoLogin.Cancelado,
            AvisoLogin.SinPermiso,
            AvisoLogin.SesionCerrada,
        )) {
            assertEquals(
                PantallaAcceso(aviso, AccionLogin.Google, PieLogin.Permiso),
                pantallaAcceso(aviso, entrando = false),
            )
        }
    }
}
