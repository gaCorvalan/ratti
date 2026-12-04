package com.gacorvalan.ratti.ui.sobra

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class TextosSobraTest {
    @Test
    fun laSeccionAnteriorPoneElMesDelSueldoYElMesEnQueSeVive() {
        val plantilla = plantilla("sobra_seccion_anterior")
        val texto = plantilla.format("noviembre", "diciembre")

        assertEquals("SUELDO DE noviembre · PARA VIVIR EN diciembre", texto)
    }

    @Test
    fun losRotulosDeSeccionVanEnMayusculasComoEnFigma() {
        assertEquals(
            "SUELDO DE ENERO · SE VA ACTUALIZANDO",
            rotuloMayusculas(plantilla("sobra_seccion_siguiente"), "enero"),
        )
        assertEquals(
            "SUELDO DEL 03/12 · PARA VIVIR EN DICIEMBRE",
            rotuloMayusculas(plantilla("sobra_seccion_anterior_con_fecha"), "03/12", "diciembre"),
        )
        assertEquals(
            "SUELDO DE DICIEMBRE · PARA VIVIR EN DICIEMBRE",
            rotuloMayusculas(plantilla("sobra_seccion_anterior"), "diciembre", "diciembre"),
        )
        assertEquals(
            "SUELDO DE NOVIEMBRE · PARA VIVIR EN DICIEMBRE",
            rotuloMayusculas(plantilla("sobra_seccion_anterior"), "noviembre", "diciembre"),
        )
    }

    @Test
    fun laLineaDelSueldoVaEnMinuscula() {
        assertEquals("Sueldo de enero", plantilla("sobra_linea_sueldo_mes").format("enero"))
    }

    @Test
    fun elTituloConFechaSeparaElDiaDelMes() {
        val plantilla = plantilla("sobra_seccion_anterior_con_fecha")
        val texto = plantilla.format("03/12", "diciembre")

        assertEquals("SUELDO DEL 03/12 · PARA VIVIR EN diciembre", texto)
    }

    private fun plantilla(nombre: String): String {
        val archivo = sequenceOf(
            File("src/main/res/values/strings.xml"),
            File("app/src/main/res/values/strings.xml"),
        ).first { it.isFile }
        val linea = archivo.readLines().first { it.contains("name=\"$nombre\"") }
        return linea.substringAfter('>').substringBeforeLast('<')
    }
}
