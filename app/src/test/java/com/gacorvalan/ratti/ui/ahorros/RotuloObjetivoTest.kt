package com.gacorvalan.ratti.ui.ahorros

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RotuloObjetivoTest {
    @Test
    fun sinMetaSoloCuandoElObjetivoNoTieneMetaEnUsd() {
        assertNull(
            rotuloObjetivo(ObjetivoUi("FOCUS", "Focus", 0.0, fondo = false, metaUsd = 1_500.0)),
        )
        assertNull(
            rotuloObjetivo(ObjetivoUi("FOCUS", "Focus", 0.0, fondo = false, metaUsd = 0.0)),
        )
        assertEquals(
            RotuloObjetivo.SinMeta,
            rotuloObjetivo(ObjetivoUi("MUELAS", "Muelas", 0.0, fondo = false, metaUsd = null)),
        )
        assertEquals(
            RotuloObjetivo.Fondo,
            rotuloObjetivo(ObjetivoUi("GUSTOS", "Gustos", 0.0, fondo = true, metaUsd = null)),
        )
        assertEquals(
            RotuloObjetivo.Fondo,
            rotuloObjetivo(ObjetivoUi("GUSTOS", "Gustos", 0.0, fondo = true, metaUsd = 30.0)),
        )
    }
}
