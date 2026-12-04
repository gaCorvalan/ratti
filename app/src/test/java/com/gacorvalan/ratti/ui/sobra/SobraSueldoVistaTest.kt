package com.gacorvalan.ratti.ui.sobra

import com.gacorvalan.ratti.datos.modelo.Ahorros
import com.gacorvalan.ratti.datos.modelo.Ciclo
import com.gacorvalan.ratti.datos.modelo.EstadoSemaforo
import com.gacorvalan.ratti.datos.modelo.ModeloFinanzas
import com.gacorvalan.ratti.datos.modelo.ResumenCiclo
import com.gacorvalan.ratti.datos.modelo.SobraSueldo
import com.gacorvalan.ratti.datos.modelo.Tarjeta
import com.gacorvalan.ratti.datos.modelo.TarjetasCicloCerrado
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SobraSueldoVistaTest {
    private val cierre = LocalDate.of(2026, 12, 26)
    private val hoy = LocalDate.of(2026, 11, 29)

    @Test
    fun calculaLasDosCuentasConImportesDePlanilla() {
        val vista = sobraSueldoDe(
            modelo(
                sueldo = 2_623_722.0,
                vivienda = 497_935.0,
                visaActual = 485_682.0,
                amexActual = 123_363.0,
                cerradas = TarjetasCicloCerrado(729_564.0, 692_819.0, 1_422_383.0),
                gastos = 0.0,
                reintegros = 0.0,
            ),
            hoy,
        )

        assertEquals(EstadoSobraSueldo.Normal, vista.estado)
        assertEquals(1_516_742L, vista.sobraSiguiente)
        assertEquals(703_404L, vista.sobraAnterior)
        assertEquals("Enero", vista.mesSiguiente)
        assertEquals("Diciembre", vista.mesActual)
        assertEquals("enero", vista.mesSiguiente)
        assertEquals("diciembre", vista.mesActual)
        assertEquals("21/11", vista.fechaCortaInicio)
        assertEquals(ConceptoSobra.Visa, vista.lineasCicloCerrado[1].concepto)
        assertEquals(ConceptoSobra.Amex, vista.lineasCicloCerrado[2].concepto)
    }

    @Test
    fun historialCombinadoSeMuestraComoUnaSolaLinea() {
        val vista = sobraSueldoDe(
            modelo(
                sueldo = 2_623_722.0,
                vivienda = 497_935.0,
                cerradas = TarjetasCicloCerrado(combinado = 1_422_383.0),
                gastos = 0.0,
                reintegros = 0.0,
            ),
            hoy,
        )

        assertEquals(ConceptoSobra.TarjetasYGastos, vista.lineasCicloCerrado[1].concepto)
        assertEquals(1_422_383L, vista.lineasCicloCerrado[1].importe)
    }

    @Test
    fun faltaDeUnDatoNoSeConvierteEnUnSobranteCero() {
        val vista = sobraSueldoDe(
            modelo(
                sueldo = 2_623_722.0,
                vivienda = null,
                cerradas = null,
                gastos = null,
                reintegros = null,
            ),
            hoy,
        )

        assertEquals(EstadoSobraSueldo.DatoIncompleto, vista.estado)
        assertNull(vista.sobraSiguiente)
        assertNull(vista.sobraAnterior)
        assertNull(vista.vivienda)
    }

    @Test
    fun estadosEspecialesSeDerivanDelCalendarioYLosImportes() {
        val normal = modelo(
            sueldo = 2_000_000.0,
            vivienda = 400_000.0,
            visaActual = 900_000.0,
            amexActual = 800_000.0,
            cobro = hoy,
        )
        assertEquals(EstadoSobraSueldo.DiaDeCobro, sobraSueldoDe(normal, hoy).estado)

        val inicio = LocalDate.of(2026, 11, 21)
        val cambio = sobraSueldoDe(normal, inicio)
        assertEquals(EstadoSobraSueldo.CambioDeCiclo, cambio.estado)
        assertEquals(EstadoSobraSueldo.EnRojo, sobraSueldoDe(normal, cierre.minusMonths(1).plusDays(1)).estado)

        val rojo = sobraSueldoDe(
            modelo(
                sueldo = 1_000_000.0,
                vivienda = 400_000.0,
                visaActual = 500_000.0,
                amexActual = 200_000.0,
            ),
            hoy,
        )
        assertEquals(EstadoSobraSueldo.EnRojo, rojo.estado)

        val sinSueldo = sobraSueldoDe(
            modelo(sueldo = null, vivienda = 400_000.0),
            hoy,
        )
        assertEquals(EstadoSobraSueldo.SinSueldo, sinSueldo.estado)
    }

    private fun modelo(
        sueldo: Double?,
        vivienda: Double?,
        visaActual: Double = 485_682.0,
        amexActual: Double = 123_363.0,
        cerradas: TarjetasCicloCerrado? = TarjetasCicloCerrado(combinado = 1_422_383.0),
        gastos: Double? = 0.0,
        reintegros: Double? = 0.0,
        cobro: LocalDate? = null,
        inicioCiclo: LocalDate? = LocalDate.of(2026, 11, 21),
    ) = ModeloFinanzas(
        ciclo = Ciclo(
            codigo = "2026-12",
            nombreMes = "Diciembre",
            cierre = cierre,
            diasHastaCierre = 27,
        ),
        resumen = ResumenCiclo(
            tope = 1_300_000.0,
            gastado = 1_020_749.0,
            teQuedan = 279_251.0,
            porDia = 17_450.0,
            estado = EstadoSemaforo.Verde,
            pasadoDeTope = false,
        ),
        tarjetas = listOf(
            Tarjeta("Visa", visaActual, emptyList(), emptyList()),
            Tarjeta("Amex", amexActual, emptyList(), emptyList()),
        ),
        ultimosMovimientos = emptyList(),
        historial = emptyList(),
        ahorros = Ahorros(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, emptyList()),
        sobraSueldo = SobraSueldo(
            sueldo = sueldo,
            fechaCobro = cobro,
            vivienda = vivienda,
            tarjetasCicloCerrado = cerradas,
            gastosNoTarjetaCiclo = gastos,
            reintegrosCiclo = reintegros,
            inicioCiclo = inicioCiclo,
        ),
    )
}
