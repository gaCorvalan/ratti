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
    private val gruposDeEjemplo = listOf(
        item(
            id = "fijo-viejo",
            titulo = "Fijo viejo ejemplo",
            monto = 10_000,
            tipo = TipoItem.Fijo,
            fecha = LocalDate.of(2026, 11, 1),
            categoria = "Casa/hogar",
        ),
        item(
            id = "fijo-reciente",
            titulo = "Fijo reciente ejemplo",
            monto = 200_000,
            tipo = TipoItem.Fijo,
            fecha = LocalDate.of(2026, 12, 20),
            categoria = "Casa/hogar",
        ),
        item(
            id = "suscripcion",
            titulo = "Suscripcion ejemplo",
            monto = 103_000,
            tipo = TipoItem.Suscripcion,
            fecha = LocalDate.of(2026, 12, 1),
            categoria = "Suscripciones",
        ),
        item(
            id = "cuota",
            titulo = "Cuota ejemplo",
            monto = 96_000,
            tipo = TipoItem.Cuota,
            fecha = LocalDate.of(2026, 12, 13),
            categoria = "Casa/hogar",
            avance = "3 de 6",
        ),
        item(
            id = "consumo",
            titulo = "Consumo ejemplo",
            monto = 25_000,
            tipo = TipoItem.Consumo,
            fecha = LocalDate.of(2026, 11, 27),
            categoria = "Super",
        ),
    )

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
        assertEquals(listOf(1, 1, 1, 1), subtotales.map { it.cantidad })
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
    fun losSubtotalesDeEjemploSumanElTotalYRespetanElOrden() {
        val bloques = ordenarResumen(gruposDeEjemplo, OrdenResumen.Tipo)
        val subtotales = bloques.filterIsInstance<BloqueResumen.Subtotal>()

        assertEquals(
            listOf(TipoItem.Fijo, TipoItem.Suscripcion, TipoItem.Cuota, TipoItem.Consumo),
            subtotales.map { it.tipo },
        )
        assertEquals(listOf(210_000L, 103_000L, 96_000L, 25_000L), subtotales.map { it.monto })
        assertEquals(listOf(2, 1, 1, 1), subtotales.map { it.cantidad })
        assertEquals(434_000L, subtotales.sumOf { it.monto })
        assertEquals(434_000L, bloques.filterIsInstance<BloqueResumen.Fila>().sumOf { it.item.monto })
        assertEquals(
            listOf("Fijo reciente ejemplo", "Fijo viejo ejemplo"),
            bloques.filterIsInstance<BloqueResumen.Fila>()
                .filter { it.item.tipo == TipoItem.Fijo }
                .map { it.item.titulo },
        )
    }

    @Test
    fun unTipoSinMovimientosNoArmaGrupo() {
        val bloques = ordenarResumen(listOf(luz, almacen), OrdenResumen.Tipo)
        assertEquals(
            listOf(TipoItem.Fijo, TipoItem.Consumo),
            bloques.filterIsInstance<BloqueResumen.Subtotal>().map { it.tipo },
        )
        assertEquals(140L, bloques.filterIsInstance<BloqueResumen.Subtotal>().sumOf { it.monto })
    }

    @Test
    fun plegarOcultaLasFilasYElSubtotalSigueSumandoElTotal() {
        val bloques = ordenarResumen(gruposDeEjemplo, OrdenResumen.Tipo)
        val plegados = setOf(TipoItem.Fijo, TipoItem.Suscripcion)
        val visibles = aplicarPlegado(bloques, plegados)
        val subtotales = visibles.filterIsInstance<BloqueResumen.Subtotal>()
        val titulos = visibles.filterIsInstance<BloqueResumen.Fila>().map { it.item.titulo }

        assertEquals(
            listOf(TipoItem.Fijo, TipoItem.Suscripcion, TipoItem.Cuota, TipoItem.Consumo),
            subtotales.map { it.tipo },
        )
        assertEquals(434_000L, subtotales.sumOf { it.monto })
        assertEquals(listOf("Cuota ejemplo", "Consumo ejemplo"), titulos)
        assertEquals(bloques, aplicarPlegado(bloques, emptySet()))
    }

    @Test
    fun plegarTodoDejaLosEncabezadosYLaSuma() {
        val bloques = ordenarResumen(gruposDeEjemplo, OrdenResumen.Tipo)
        val visibles = aplicarPlegado(bloques, TipoItem.entries.toSet())

        assertTrue(visibles.none { it is BloqueResumen.Fila })
        assertEquals(434_000L, visibles.filterIsInstance<BloqueResumen.Subtotal>().sumOf { it.monto })
    }

    @Test
    fun sinEncabezadosElPlegadoNoEscondeFilas() {
        val porFecha = ordenarResumen(gruposDeEjemplo, OrdenResumen.FechaReciente)
        assertTrue(porFecha.none { it is BloqueResumen.Subtotal })
        assertEquals(porFecha, aplicarPlegado(porFecha, TipoItem.entries.toSet()))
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
