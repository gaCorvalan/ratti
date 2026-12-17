package com.gacorvalan.ratti.ui.categoria

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriaGastoTest {
    @Test
    fun reconoceLasOficialesSinImportarMayusculasNiTildes() {
        assertEquals(CategoriaGasto.Super, categoriaDe("Super"))
        assertEquals(CategoriaGasto.Super, categoriaDe("Súper"))
        assertEquals(CategoriaGasto.Super, categoriaDe("SUPER"))
        assertEquals(CategoriaGasto.Super, categoriaDe("  súper  "))
        assertEquals(CategoriaGasto.Super, categoriaDe("Super\u00A0"))
        assertEquals(CategoriaGasto.Transporte, categoriaDe("transporte"))
        assertEquals(CategoriaGasto.ComidaFuera, categoriaDe("COMIDA FUERA"))
        assertEquals(CategoriaGasto.ComidaFuera, categoriaDe("Comída   fuera"))
        assertEquals(CategoriaGasto.Suscripciones, categoriaDe("Suscripciones"))
        assertEquals(CategoriaGasto.Ocio, categoriaDe("ocio"))
        assertEquals(CategoriaGasto.Mascotas, categoriaDe("MASCOTAS"))
        assertEquals(CategoriaGasto.Salud, categoriaDe("Salud"))
        assertEquals(CategoriaGasto.Fijos, categoriaDe("fijos"))
        assertEquals(CategoriaGasto.Extraordinario, categoriaDe("Extraordinario"))
        assertEquals(CategoriaGasto.Otros, categoriaDe("Otros"))
    }

    @Test
    fun casaHogarAceptaLaBarraYLaY() {
        assertEquals(CategoriaGasto.CasaHogar, categoriaDe("Casa/hogar"))
        assertEquals(CategoriaGasto.CasaHogar, categoriaDe("CASA/HOGAR"))
        assertEquals(CategoriaGasto.CasaHogar, categoriaDe("Casa y hogar"))
        assertEquals(CategoriaGasto.CasaHogar, categoriaDe("casa / hogar"))
        assertEquals(CategoriaGasto.CasaHogar, categoriaDe("Casa  y   hogar"))
    }

    @Test
    fun vacioODesconocidoCaeEnGenericoYOtrosNo() {
        assertEquals(CategoriaGasto.Generico, categoriaDe(""))
        assertEquals(CategoriaGasto.Generico, categoriaDe("   "))
        assertEquals(CategoriaGasto.Generico, categoriaDe("Nafta"))
        assertEquals(CategoriaGasto.Generico, categoriaDe("Ingreso"))
        assertEquals(CategoriaGasto.Generico, categoriaDe("casa"))
        assertEquals(CategoriaGasto.Generico, categoriaDe("suscripcion"))
        assertEquals(CategoriaGasto.Otros, categoriaDe("otros"))
        assertEquals(CategoriaGasto.Generico, categoriaDe("otro"))
    }
}
