package com.gacorvalan.ratti.ui.ahorros

import com.gacorvalan.ratti.datos.modelo.Ahorros
import com.gacorvalan.ratti.datos.modelo.AsignacionUsdc
import com.gacorvalan.ratti.datos.modelo.MovimientoAhorro
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Montos de ejemplo. No son saldos de la planilla.
 */
class HitosAhorrosTest {
    private val hoy = LocalDate.of(2026, 12, 10)

    @Test
    fun elRepartoDeEjemploCierraConSinAsignar() {
        val dolares = resumenDe(ahorrosDeEjemploDeReparto(), tipoCambio = 1_500.0, hoy = hoy).dolares

        assertEquals(listOf(120.0, 80.0, 60.0, 40.0, 30.0), dolares.objetivos.map { it.monto })
        assertEquals(70.0, dolares.sinAsignar, 0.001)
        assertEquals(400.0, dolares.objetivos.sumOf { it.monto } + dolares.sinAsignar, 0.001)
    }

    @Test
    fun losColoresSiguenElOrdenFijo() {
        val tonos = resumenDe(ahorrosDeEjemploDeReparto(), 1_500.0, hoy).metas.map { it.tono }

        assertEquals(
            listOf(
                TonoMeta.Teal,
                TonoMeta.Pink,
                TonoMeta.Tangerine,
                TonoMeta.Lime,
                TonoMeta.Cobalt,
                TonoMeta.Teal,
                TonoMeta.Pink,
            ),
            tonos,
        )
        assertEquals("V", resumenDe(ahorrosDeEjemploDeReparto(), 1_500.0, hoy).metas[1].inicial)
    }

    @Test
    fun elHitoMasAltoDiceListoYLosDeAbajoNo() {
        val chips = chipsHito(0.65f)

        assertEquals(listOf(25, 50, 75, 100), chips.map { it.porcentaje })
        assertEquals(listOf(true, true, false, false), chips.map { it.listo })
        assertEquals(listOf(false, true, false, false), chips.map { it.palabraListo })
    }

    @Test
    fun sinMetaNoHayHitos() {
        assertTrue(chipsHito(null).isEmpty())
        assertTrue(hitosAlcanzados("GUSTOS", null).isEmpty())
    }

    @Test
    fun elFestejoNoSeRepiteYLaPrimeraVezNoAnunciaElPasado() {
        val alcanzados = listOf(ClaveHito("MUELAS", 25), ClaveHito("MUELAS", 50), ClaveHito("COLCHON", 25))
        val primera = decidirFestejo(MemoriaHitos(), alcanzados)

        assertNull(primera.mostrar)
        assertTrue(primera.memoria.inicializada)
        assertEquals(setOf("MUELAS:25", "MUELAS:50", "COLCHON:25"), primera.memoria.vistos)

        val conNuevo = alcanzados + ClaveHito("MUELAS", 75) + ClaveHito("ANTEOJOS", 25)
        val segunda = decidirFestejo(primera.memoria, conNuevo)
        assertEquals(ClaveHito("MUELAS", 75), segunda.mostrar)

        val tercera = decidirFestejo(segunda.memoria, conNuevo)
        assertEquals(ClaveHito("ANTEOJOS", 25), tercera.mostrar)

        val cuarta = decidirFestejo(tercera.memoria, conNuevo)
        assertNull(cuarta.mostrar)
    }

    @Test
    fun losAportesIgnoranElAjusteYElRetiroResta() {
        val movimientos = listOf(
            movimiento(LocalDate.of(2026, 10, 1), 100_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 11, 1), 100_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 12, 1), 50_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 12, 2), 10_000.0, "Retiro"),
            movimiento(LocalDate.of(2026, 12, 3), 900_000.0, "Ajuste de saldo"),
            movimiento(LocalDate.of(2026, 12, 4), 2.0, "Compra VOOG", bolsillo = "VOOG", objetivo = "CASA"),
        )
        val aportes = aportesColchon(movimientos, meta = 400_000L)

        assertEquals(listOf(12, 11, 10), aportes.map { it.mes })
        assertEquals(40_000L, aportes.first { it.mes == 12 }.neto)
        assertEquals(25, aportes.first { it.mes == 10 }.hito)
        assertEquals(50, aportes.first { it.mes == 11 }.hito)
        assertNull(aportes.first { it.mes == 12 }.hito)
    }

    @Test
    fun elRitmoUsaElPromedioDeLosUltimosTresMeses() {
        val movimientos = listOf(
            movimiento(LocalDate.of(2026, 9, 1), 110_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 10, 1), 100_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 11, 1), 103_000.0, "Aporte"),
            movimiento(LocalDate.of(2026, 12, 1), 106_000.0, "Aporte"),
        )
        val historia = historiaDe(movimientos, hoy, tipoCambio = 1_500.0, metaColchon = 2_000_000L, faltanteColchon = 700_000L)

        assertEquals(106_000L, historia.esteMes)
        assertEquals(4, historia.mesesSeguidos)
        assertEquals(7, historia.ritmo!!.meses)
        assertEquals(LocalDate.of(2027, 7, 10), historia.ritmo.llegada)
        assertEquals(103_000L, historia.ritmo.promedio)
    }

    @Test
    fun sinTresMesesNoHayRitmoNiEsteMesInventado() {
        val movimientos = listOf(movimiento(LocalDate.of(2026, 12, 1), 50_000.0, "Ajuste de saldo"))
        val historia = historiaDe(movimientos, hoy, tipoCambio = 1_500.0, metaColchon = 2_000_000L, faltanteColchon = 700_000L)

        assertNull(historia.esteMes)
        assertNull(historia.mesesSeguidos)
        assertNull(historia.ritmo)
        assertTrue(historia.aportes.isEmpty())
    }

    private fun movimiento(
        fecha: LocalDate,
        monto: Double,
        tipo: String,
        bolsillo: String = "ARS",
        objetivo: String = "COLCHON",
    ) = MovimientoAhorro(fecha, bolsillo, tipo, objetivo, monto, if (bolsillo == "ARS") "ARS" else "cuotapartes")

    private fun ahorrosDeEjemploDeReparto() = Ahorros(
        colchonPesos = 1_300_000.0,
        metaColchon = 2_000_000.0,
        voogCuotapartes = 10.0,
        voogMercadoUsd = 800.0,
        voogCostoUsd = 850.0,
        usdcTotal = 400.0,
        asignacionUsdc = listOf(
            AsignacionUsdc("MUELAS", 120.0, metaUsd = 300.0),
            AsignacionUsdc("ANTEOJOS", 80.0, metaUsd = 250.0),
            AsignacionUsdc("FOCUS", 60.0, metaUsd = 1_500.0),
            AsignacionUsdc("ELECTRO", 40.0, metaUsd = 2_000.0),
            AsignacionUsdc("GUSTOS", 30.0),
            AsignacionUsdc("SIN_ASIGNAR", 99.0),
        ),
    )
}
