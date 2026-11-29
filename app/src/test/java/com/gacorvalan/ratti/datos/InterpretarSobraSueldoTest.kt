package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.datos.modelo.GastoCategoria
import com.gacorvalan.ratti.datos.modelo.MesHistorial
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InterpretarSobraSueldoTest {
    private val cierre = LocalDate.of(2026, 12, 26)
    private val hoy = LocalDate.of(2026, 11, 29)

    @Test
    fun leeSueldoViviendaCobroMovimientosYReintegrosDelCicloActual() {
        val resultado = interpretarSobraSueldo(
            semaforo = Grilla(
                HojaSobra()
                    .p("C25", 2_000_000)
                    .p("B26", "Tu parte de la vivienda")
                    .p("C26", 350_000)
                    .p("B27", "Fecha de cobro")
                    .p("C27", "03/12/2026")
                    .build(),
            ),
            proximoMes = Grilla(emptyList()),
            movimientos = movimientos(),
            aportes = aportes(),
            historial = historial(conVisaAmex = true),
            meses = listOf(mesCerrado(900_000.0)),
            codigoCiclo = "2026-12",
            cierre = cierre,
            hoy = hoy,
        )

        assertEquals(2_000_000.0, resultado.sueldo!!, 0.001)
        assertEquals(LocalDate.of(2026, 12, 3), resultado.fechaCobro)
        assertEquals(350_000.0, resultado.vivienda!!, 0.001)
        val tarjetasCerradas = resultado.tarjetasCicloCerrado ?: error("Faltó el resumen del ciclo")
        assertEquals(
            900_000.0,
            (tarjetasCerradas.visa ?: 0.0) + (tarjetasCerradas.amex ?: 0.0),
            0.001,
        )
        assertEquals(700_000.0, tarjetasCerradas.visa ?: 0.0, 0.001)
        assertEquals(200_000.0, tarjetasCerradas.amex ?: 0.0, 0.001)
        assertEquals(220.0, resultado.gastosNoTarjetaCiclo!!, 0.001)
        assertEquals(50.0, resultado.reintegrosCiclo!!, 0.001)
    }

    @Test
    fun siHistorialNoSeparaLasTarjetasUsaUnSoloTotalCombinado() {
        val resultado = interpretarSobraSueldo(
            semaforo = Grilla(HojaSobra().p("C25", 2_000_000).build()),
            proximoMes = Grilla(emptyList()),
            movimientos = movimientos(),
            aportes = aportes(),
            historial = historial(conVisaAmex = false),
            meses = listOf(mesCerrado(1_234_000.0)),
            codigoCiclo = "2026-12",
            cierre = cierre,
            hoy = hoy,
        )

        assertEquals(1_234_000.0, resultado.tarjetasCicloCerrado!!.combinado!!, 0.001)
        assertNull(resultado.tarjetasCicloCerrado.visa)
        assertNull(resultado.tarjetasCicloCerrado.amex)
    }

    @Test
    fun datosAusentesQuedanNulosEnLugarDeInventarUnImporte() {
        val resultado = interpretarSobraSueldo(
            semaforo = Grilla(emptyList()),
            proximoMes = Grilla(emptyList()),
            movimientos = Grilla(emptyList()),
            aportes = Grilla(emptyList()),
            historial = Grilla(emptyList()),
            meses = emptyList(),
            codigoCiclo = "2026-12",
            cierre = cierre,
            hoy = hoy,
        )

        assertNull(resultado.sueldo)
        assertNull(resultado.vivienda)
        assertNull(resultado.tarjetasCicloCerrado)
        assertNull(resultado.reintegrosCiclo)
    }

    private fun movimientos() = Grilla(
        HojaSobra()
            .f(4, "Fecha", "Comercio", "Monto", "Categoría", "Medio", "Notas", "Ciclo")
            .f(5, "26/11/2026", "Fuera del ciclo", 900, "Super", "Efectivo", null, "2026-12")
            .f(6, "27/11/2026", "Efectivo", 120, "Super", "Efectivo", null, "2026-12")
            .f(7, "29/11/2026", "Débito", 70, "Super", "Débito", null, "2026-12")
            .f(8, "28/11/2026", "Transferencia", 30, "Servicios", "Transferencia", null, "2026-12")
            .f(9, "28/11/2026", "Visa", 500, "Super", "Visa", null, "2026-12")
            .f(10, "28/11/2026", "Ahorro", 800, "Movimiento de ahorro", "Transferencia", null, "2026-12")
            .f(11, "28/11/2026", "ARQ", 9_000, "Ingreso", "Transferencia", null, "2026-12")
            .f(12, "28/11/2026", "Juli", 2_000, "Alquiler", "Transferencia", null, "2026-12")
            .f(13, "28/11/2026", "Reintegro", 1_000, "Reintegro", "Transferencia", null, "2026-12")
            .build(),
    )

    private fun aportes() = Grilla(
        HojaSobra()
            .f(4, "Fecha", "Tipo", "Detalle", "Monto")
            .f(5, "28/11/2026", "Reintegro", "Devolución de compra", 50)
            .f(6, "28/11/2026", "Alquiler", "Juli", 100)
            .f(7, "26/11/2026", "Reintegro", "Compra anterior", 80)
            .build(),
    )

    private fun historial(conVisaAmex: Boolean): Grilla {
        val hoja = HojaSobra()
        return if (conVisaAmex) {
            Grilla(
                hoja.f(4, "Ciclo", "Tope", "Gasto neto", "Visa", "Amex")
                    .f(5, "2026-11", 1_000_000, 900_000, 700_000, 200_000)
                    .build(),
            )
        } else {
            Grilla(
                hoja.f(4, "Ciclo", "Tope", "Gasto neto")
                    .f(5, "2026-11", 1_000_000, 1_234_000)
                    .build(),
            )
        }
    }

    private fun mesCerrado(gasto: Double) = MesHistorial(
        codigo = "2026-11",
        nombreMes = "Noviembre",
        cierre = LocalDate.of(2026, 11, 26),
        estado = "Cerrado",
        gasto = gasto,
        tope = 2_000_000.0,
        categorias = listOf(GastoCategoria("Otros", 0.0)),
    )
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
}

private fun Any?.crudo(): ValorCrudo? = when (this) {
    null -> null
    is ValorCrudo -> this
    is String -> ValorCrudo.Texto(this)
    is Number -> ValorCrudo.Numero(toDouble())
    else -> error("fixture inválido")
}
