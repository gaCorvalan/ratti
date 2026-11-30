package com.gacorvalan.ratti.ui.tarjeta

import com.gacorvalan.ratti.ui.inicio.ColorConsumo
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrdenResumenTest {
    private val luz = item(
        id = "luz",
        titulo = "Luz ejemplo",
        monto = 40,
        tipo = TipoItem.Fijo,
        fecha = LocalDate.of(2026, 10, 30),
        categoria = "Casa/hogar",
    )
    private val serie = item(
        id = "serie",
        titulo = "Serie ejemplo",
        monto = 10,
        tipo = TipoItem.Suscripcion,
        fecha = LocalDate.of(2026, 11, 26),
        aproximada = true,
        categoria = "Suscripciones",
    )
    private val silla = item(
        id = "silla",
        titulo = "Silla ejemplo",
        monto = 150,
        tipo = TipoItem.Cuota,
        fecha = LocalDate.of(2026, 11, 5),
        categoria = "Casa/hogar",
        avance = "2 de 6",
    )
    private val almacen = item(
        id = "almacen",
        titulo = "Almacen ejemplo",
        monto = 100,
        tipo = TipoItem.Consumo,
        fecha = LocalDate.of(2026, 11, 20),
        categoria = "Super",
    )
    private val items = listOf(luz, serie, silla, almacen)

    @Test
    fun laFechaRecienteQuedaArribaYLaViejaAbajo() {
        assertEquals(
            listOf("Serie ejemplo", "Almacen ejemplo", "Silla ejemplo", "Luz ejemplo"),
            titulos(OrdenResumen.FechaReciente),
        )
        assertEquals(
            listOf("Luz ejemplo", "Silla ejemplo", "Almacen ejemplo", "Serie ejemplo"),
            titulos(OrdenResumen.FechaVieja),
        )
    }

    @Test
    fun elMontoOrdenaDeMayorAMenorYAlReves() {
        assertEquals(
            listOf("Silla ejemplo", "Almacen ejemplo", "Luz ejemplo", "Serie ejemplo"),
            titulos(OrdenResumen.MontoMayor),
        )
        assertEquals(
            listOf("Serie ejemplo", "Luz ejemplo", "Almacen ejemplo", "Silla ejemplo"),
            titulos(OrdenResumen.MontoMenor),
        )
    }

    @Test
    fun laCategoriaOrdenaPorNombreSinAgrupar() {
        assertEquals(
            listOf("Silla ejemplo", "Luz ejemplo", "Almacen ejemplo", "Serie ejemplo"),
            titulos(OrdenResumen.Categoria),
        )
        assertTrue(ordenarResumen(items, OrdenResumen.Categoria).none { it is BloqueResumen.Subtotal })
    }

    @Test
    fun elTipoAgrupaConSubtotalYNoCambiaElTotal() {
        val bloques = ordenarResumen(items, OrdenResumen.Tipo)
        val subtotales = bloques.filterIsInstance<BloqueResumen.Subtotal>()

        assertEquals(
            listOf(TipoItem.Fijo, TipoItem.Suscripcion, TipoItem.Cuota, TipoItem.Consumo),
            subtotales.map { it.tipo },
        )
        assertEquals(listOf(40L, 10L, 150L, 100L), subtotales.map { it.monto })
        assertEquals(300L, subtotales.sumOf { it.monto })
        assertEquals(
            listOf("Luz ejemplo", "Serie ejemplo", "Silla ejemplo", "Almacen ejemplo"),
            bloques.filterIsInstance<BloqueResumen.Fila>().map { it.item.titulo },
        )
        OrdenResumen.entries.forEach { orden ->
            val suma = ordenarResumen(items, orden)
                .filterIsInstance<BloqueResumen.Fila>()
                .sumOf { it.item.monto }
            assertEquals(300L, suma)
        }
    }

    @Test
    fun elTextoSecundarioNoRepiteElTipo() {
        assertEquals("30/10 · Casa/hogar", metaDe(luz))
        assertEquals("~26/11", metaDe(serie))
        assertEquals("05/11 · 2 de 6", metaDe(silla))
        assertEquals("20/11 · Super", metaDe(almacen))
        assertFalse(metaDe(serie).contains("SUSCRIP"))
        assertFalse(metaDe(silla).contains("Casa"))
        assertEquals("FIJO", etiquetaDe(TipoItem.Fijo))
        assertEquals("SUSCRIPCIÓN", etiquetaDe(TipoItem.Suscripcion))
    }

    private fun titulos(orden: OrdenResumen) =
        ordenarResumen(items, orden).filterIsInstance<BloqueResumen.Fila>().map { it.item.titulo }

    private fun item(
        id: String,
        titulo: String,
        monto: Long,
        tipo: TipoItem,
        fecha: LocalDate?,
        categoria: String,
        aproximada: Boolean = false,
        avance: String? = null,
    ) = ItemResumen(
        id = id,
        titulo = titulo,
        monto = monto,
        tipo = tipo,
        fecha = fecha,
        aproximada = aproximada,
        categoria = categoria,
        avance = avance,
        inicial = titulo.take(1),
        color = ColorConsumo.Teal,
    )
}
