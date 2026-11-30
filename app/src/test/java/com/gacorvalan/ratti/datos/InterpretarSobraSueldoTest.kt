package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.ui.sobra.ConceptoSobra
import com.gacorvalan.ratti.ui.sobra.EstadoSobraSueldo
import com.gacorvalan.ratti.ui.sobra.sobraSueldoDe
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Montos de ejemplo. La forma de las pestañas copia la planilla:
 * casa total en F44, parte de Gabriel en F47, C26 es ARQ,
 * Historial sin Visa/Amex separados, Próximo mes con las filas de tarjeta
 * y «Alquiler + servicios (tu parte)», Movimientos con Ciclo en G y Aportes con Ciclo.
 */
class InterpretarSobraSueldoTest {
    private val hoy = LocalDate.of(2026, 11, 29)
    private val inicio = LocalDate.of(2026, 11, 6)
    private val cierreAnterior = LocalDate.of(2026, 11, 5)

    @Test
    fun lasDosCuentasSalenDeLaEstructuraRealYDejanAfueraLoDelCicloCerrado() {
        val modelo = interpretarPlanilla(planillaReal(), hoy)
        val sobra = modelo.sobraSueldo
        val vista = sobraSueldoDe(modelo, hoy)

        assertEquals(2_000_000.0, sobra.sueldo!!, 0.001)
        assertEquals(400_000.0, sobra.vivienda!!, 0.001)
        assertNull(sobra.tarjetasCicloCerrado!!.visa)
        assertNull(sobra.tarjetasCicloCerrado.amex)
        assertEquals(350_000.0, sobra.tarjetasCicloCerrado.combinado!!, 0.001)
        assertEquals(70_000.0, sobra.gastosNoTarjetaCiclo!!, 0.001)
        assertEquals(112_000.0, sobra.reintegrosCiclo!!, 0.001)
        assertEquals(inicio, sobra.inicioCiclo)

        assertEquals(1_100_000L, vista.sobraSiguiente)
        assertEquals(1_292_000L, vista.sobraAnterior)
        assertEquals(EstadoSobraSueldo.Normal, vista.estado)
        assertEquals(ConceptoSobra.TarjetasYGastos, vista.lineasCicloCerrado[1].concepto)
        assertEquals(350_000L, vista.lineasCicloCerrado[1].importe)
        assertEquals("06/11", vista.fechaCortaInicio)
    }

    @Test
    fun elDiaDeInicioEsElDeLaPlanillaYNoElCierreMenosUnMes() {
        val modelo = interpretarPlanilla(planillaReal(), hoy)
        val cambio = sobraSueldoDe(modelo, inicio)
        val formulaVieja = cierreActual.minusMonths(1).plusDays(1)

        assertEquals(EstadoSobraSueldo.CambioDeCiclo, cambio.estado)
        assertEquals(inicio, cambio.inicioCiclo)
        assertEquals(LocalDate.of(2026, 11, 4), formulaVieja)
        assertEquals(EstadoSobraSueldo.Normal, sobraSueldoDe(modelo, formulaVieja).estado)
    }

    @Test
    fun sinColumnaInicioElCicloArrancaElDiaSiguienteAlCierreAnterior() {
        val resultado = interpretarSobraSueldo(
            semaforo = semaforoBase().p("C6", "20/11/2026").buildGrilla(),
            proximoMes = Grilla(emptyList()),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = historial(inicioActual = null),
            codigoCiclo = "2026-12",
        )

        assertEquals(LocalDate.of(2026, 11, 21), resultado.inicioCiclo)
    }

    @Test
    fun laColumnaInicioDelHistorialDefineElCicloAunqueC6EsteVacio() {
        val resultado = interpretarSobraSueldo(
            semaforo = semaforoBase().buildGrilla(),
            proximoMes = Grilla(emptyList()),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = historial(inicioActual = "21/11/2026"),
            codigoCiclo = "2026-12",
        )

        assertEquals(LocalDate.of(2026, 11, 21), resultado.inicioCiclo)
    }

    @Test
    fun sinLaFilaDeProximoMesLaViviendaEsLaParteDeGabriel() {
        val resultado = interpretarSobraSueldo(
            semaforo = semaforoBase()
                .p("E44", "Casa (alquiler + servicios)")
                .p("F44", 800_000)
                .p("E47", "Parte de Gabriel")
                .p("F47", 400_000)
                .buildGrilla(),
            proximoMes = Grilla(
                HojaSobra().f(7, "Casa (alquiler + servicios)", 800_000).build(),
            ),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = Grilla(emptyList()),
            codigoCiclo = "2026-12",
        )

        assertEquals(400_000.0, resultado.vivienda!!, 0.001)
    }

    @Test
    fun elTotalDeLaCasaNoAlcanzaComoParteDeGabriel() {
        val resultado = interpretarSobraSueldo(
            semaforo = semaforoBase()
                .p("B26", "ARQ")
                .p("C26", 9_000_000)
                .p("E44", "Casa (alquiler + servicios)")
                .p("F44", 800_000)
                .buildGrilla(),
            proximoMes = Grilla(
                HojaSobra().f(7, "Casa (alquiler + servicios)", 800_000).build(),
            ),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = Grilla(emptyList()),
            codigoCiclo = "2026-12",
        )

        assertNull(resultado.vivienda)
        assertEquals(2_000_000.0, resultado.sueldo!!, 0.001)
    }

    @Test
    fun siElHistorialSeparaVisaYAmexNoUsaFijosNiGastoNeto() {
        val resultado = interpretarSobraSueldo(
            semaforo = semaforoBase().buildGrilla(),
            proximoMes = Grilla(emptyList()),
            movimientos = movimientos().buildGrilla(),
            aportes = Grilla(emptyList()),
            historial = historial(conVisaAmex = true),
            codigoCiclo = "2026-12",
        )

        val tarjetas = resultado.tarjetasCicloCerrado ?: error("Faltó el resumen del ciclo")
        assertEquals(700_000.0, tarjetas.visa!!, 0.001)
        assertEquals(200_000.0, tarjetas.amex!!, 0.001)
        assertEquals(900_000.0, tarjetas.combinado!!, 0.001)
    }

    @Test
    fun datosAusentesQuedanNulosEnLugarDeInventarUnImporte() {
        val resultado = interpretarSobraSueldo(
            semaforo = Grilla(emptyList()),
            proximoMes = Grilla(emptyList()),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = Grilla(emptyList()),
            codigoCiclo = "2026-12",
        )

        assertNull(resultado.sueldo)
        assertNull(resultado.vivienda)
        assertNull(resultado.tarjetasCicloCerrado)
        assertNull(resultado.reintegrosCiclo)
        assertNull(resultado.inicioCiclo)
        assertEquals(0.0, resultado.gastosNoTarjetaCiclo!!, 0.001)
    }

    private fun planillaReal(): Map<String, List<List<ValorCrudo?>>> {
        val cargadas = mapOf(
            "Semáforo" to semaforoCompleto().build(),
            "Próximo mes" to proximoMes().build(),
            "Movimientos" to movimientos().build(),
            "Aportes" to aportes().build(),
            "Historial" to historial().filas,
        )
        return PESTANAS_FINNI.associateWith { cargadas[it].orEmpty() }
    }

    private fun semaforoBase() = HojaSobra()
        .p("C25", 2_000_000)

    private fun semaforoCompleto() = semaforoBase()
        .p("B6", "Cierre anterior")
        .p("C6", "05/11/2026")
        .p("B7", "Próximo cierre")
        .p("C7", "03/12/2026")
        .p("B11", "Ciclo")
        .p("C11", "2026-12")
        .p("B13", "Presupuesto del ciclo")
        .p("C13", 1_000_000)
        .p("B26", "ARQ")
        .p("C26", 9_000_000)
        .p("E28", "Total aportes")
        .p("F28", 1)
        .p("E31", "Gasto neto de aportes")
        .p("F31", 100_000)
        .p("E32", "Disponible neto")
        .p("F32", 900_000)
        .p("E44", "Casa (alquiler + servicios)")
        .p("F44", 800_000)
        .p("E47", "Parte de Gabriel")
        .p("F47", 400_000)

    private fun proximoMes() = HojaSobra()
        .f(1, "Próximo mes")
        .f(7, "Casa (alquiler + servicios)", 800_000)
        .f(8, "Visa – consumos variables", 200_000)
        .f(9, "Amex – consumos variables", 150_000)
        .f(10, "Visa – fijos, cuotas y suscripciones", 100_000)
        .f(11, "Amex – fijos, cuotas y suscripciones", 50_000)
        .f(12, "Alquiler + servicios (tu parte)", 400_000)

    private fun movimientos() = HojaSobra()
        .f(1, "Movimientos del ciclo")
        .f(4, "Fecha", "Comercio", "Monto", "Categoría", "Medio", "Notas", "Ciclo")
        .f(5, "01/10/2026", "Kiosco", 30_000, "Super", "Efectivo", null, "2026-12")
        .f(6, "01/12/2026", "Almacen cerrado", 70_000, "Super", "Efectivo", null, "2026-11")
        .f(7, "20/11/2026", "Débito", 20_000, "Super", "Débito", null, "2026-12")
        .f(8, "20/11/2026", "Envío", 10_000, "Servicios", "Transferencia", null, "2026-12")
        .f(9, "20/11/2026", "Cuenta", 15_000, "Super", "Cuenta DNI", null, "2026-12")
        .f(10, "21/11/2026", "Devolución débito", -5_000, "Super", "Débito", null, "2026-12")
        .f(11, "20/11/2026", "Visa de ahora", 60_000, "Super", "Visa", null, "2026-12")
        .f(12, "20/10/2026", "Visa cerrada", 80_000, "Super", "Visa", null, "2026-11")
        .f(13, "20/10/2026", "Amex cerrada", 20_000, "Super", "Amex", null, "2026-11")
        .f(14, "20/11/2026", "Ahorro", 500_000, "Movimiento de ahorro", "Transferencia", null, "2026-12")
        .f(15, "20/11/2026", "ARQ", 9_000_000, "Ingreso", "Transferencia", null, "2026-12")
        .f(16, "20/11/2026", "Muestra", 123_456, "Super", "Efectivo", "EJEMPLO", "2026-12")

    private fun aportes() = HojaSobra()
        .f(1, "Aportes del ciclo")
        .f(4, "Fecha", "Detalle", "Monto", "Ciclo")
        .f(5, "01/10/2026", "Aporte de Ro", 14_000, "2026-12")
        .f(6, "20/11/2026", "Alquiler Juli", 100_000, "2026-12")
        .f(7, "20/11/2026", "Ajuste de más", -2_000, "2026-12")
        .f(8, "20/11/2026", "Reintegro viejo", 50_000, "2026-11")

    private fun historial(
        conVisaAmex: Boolean = false,
        inicioActual: String? = "06/11/2026",
    ): Grilla {
        val hoja = HojaSobra()
            .f(1, "Historial de ciclos")
        val encabezado = mutableListOf<Any?>(
            "Ciclo", "Inicio", "Cierre", "Estado", "Tope", "Fijos comprometido", "Variable",
            "Gasto bruto", "Aportes", "Gasto neto",
        )
        val cerrado = mutableListOf<Any?>(
            "2026-11", "06/10/2026", "05/11/2026", "Cerrado", 1_000_000,
            250_000, 1, 888_888, 50_000, 999_999,
        )
        val abierto = mutableListOf<Any?>(
            "2026-12", inicioActual, "03/12/2026", "Abierto", 1_000_000,
            1, 2, 777_777, 4, 666_666,
        )
        if (conVisaAmex) {
            encabezado.add("Visa")
            encabezado.add("Amex")
            cerrado.add(700_000)
            cerrado.add(200_000)
            abierto.add(1)
            abierto.add(1)
        }
        return Grilla(
            hoja.f(4, *encabezado.toTypedArray())
                .f(5, *cerrado.toTypedArray())
                .f(6, *abierto.toTypedArray())
                .build(),
        )
    }

    private val cierreActual: LocalDate get() = LocalDate.of(2026, 12, 3)
}

private class HojaSobra {
    private val filas = mutableListOf<MutableList<ValorCrudo?>>()

    fun p(ref: String, valor: Any?): HojaSobra {
        val columna = ref[0].uppercaseChar() - 'A'
        val fila = ref.drop(1).toInt()
        while (filas.size < fila) filas.add(mutableListOf())
        val row = filas[fila - 1]
        while (row.size <= columna) row.add(null)
        row[columna] = valor.crudo()
        return this
    }

    fun f(numero: Int, vararg valores: Any?): HojaSobra {
        while (filas.size < numero) filas.add(mutableListOf())
        filas[numero - 1] = valores.map { it.crudo() }.toMutableList()
        return this
    }

    fun build() = filas.map { it.toList() }

    fun buildGrilla() = Grilla(build())
}

private fun Any?.crudo(): ValorCrudo? = when (this) {
    null -> null
    is ValorCrudo -> this
    is String -> ValorCrudo.Texto(this)
    is Number -> ValorCrudo.Numero(toDouble())
    else -> error("fixture inválido")
}
