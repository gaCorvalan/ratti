package com.gacorvalan.ratti.ui.ahorros

import com.gacorvalan.ratti.datos.modelo.Ahorros
import com.gacorvalan.ratti.datos.modelo.AsignacionUsdc
import java.time.LocalDate

/**
 * Números chicos del test de la planilla, solo para previews.
 * No son saldos reales.
 */
private fun ahorrosDeEjemplo() = Ahorros(
    colchonPesos = 50_000.0,
    metaColchon = 80_000.0,
    voogCuotapartes = 2.5,
    voogMercadoUsd = 180.0,
    voogCostoUsd = 200.0,
    usdcTotal = 100.0,
    asignacionUsdc = listOf(
        AsignacionUsdc("MUELAS", 30.0, metaUsd = 1000.0),
        AsignacionUsdc("ANTEOJOS", 10.0, metaUsd = 200.0),
        AsignacionUsdc("FOCUS", 0.0),
        AsignacionUsdc("ELECTRO", 20.0, metaUsd = 50.0),
        AsignacionUsdc("GUSTOS", 5.0),
        AsignacionUsdc("SIN_ASIGNAR", 35.0),
    ),
    dondeColchon = "Banco ejemplo",
    dondeUsdc = "Billetera ejemplo",
    dondeVoog = "Broker ejemplo",
    fechaPrecioVoog = LocalDate.of(2024, 4, 1),
)

internal fun ejemploConTipoDeCambio(): ResumenAhorros = resumenDe(ahorrosDeEjemplo(), tipoCambio = 1000.0)

internal fun ejemploSinTipoDeCambio(): ResumenAhorros = resumenDe(ahorrosDeEjemplo(), tipoCambio = 0.0)

/**
 * Números del frame de Ahorros en UX v1, solo para la captura.
 * La serie de 6 meses, el «este mes», la racha y los aportes de esa captura
 * están escritos a mano: la planilla no trae el total a mercado mes a mes.
 */
internal fun ejemploDiseno(): ResumenAhorros {
    val hoy = LocalDate.of(2026, 12, 10)
    val base = resumenDe(
        Ahorros(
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
                AsignacionUsdc("SIN_ASIGNAR", 70.0),
            ),
            dondeColchon = "Banco de ejemplo",
            fechaPrecioVoog = LocalDate.of(2026, 11, 10),
        ),
        tipoCambio = 1_500.0,
        hoy = hoy,
    )
    return base.copy(
        historia = HistoriaAhorros(
            esteMes = 140_000L,
            mesesSeguidos = 8,
            ritmo = RitmoColchon(
                meses = 7,
                llegada = LocalDate.of(2027, 7, 10),
                promedio = 103_000L,
            ),
            aportes = listOf(
                AporteMes(2026, 12, 100_000L, null),
                AporteMes(2026, 11, 120_000L, null),
                AporteMes(2026, 10, 90_000L, 50),
                AporteMes(2026, 9, 110_000L, null),
            ),
        ),
        evolucion = listOf(10f, 14f, 18f, 24f, 28f, 34f),
    )
}
