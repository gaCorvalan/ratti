package com.gacorvalan.ratti.datos.modelo

import java.time.LocalDate

/**
 * Foto de la planilla, lista para las pantallas.
 * Los montos del ciclo son netos de aportes: un solo "te quedan" y un solo "por día".
 * [Ciclo.codigo] existe para filtrar; la UI usa [Ciclo.etiqueta], nunca el AAAA-MM.
 */
internal data class ModeloFinanzas(
    val ciclo: Ciclo,
    val resumen: ResumenCiclo,
    val tarjetas: List<Tarjeta>,
    val ultimosMovimientos: List<Movimiento>,
    val historial: List<MesHistorial>,
    val ahorros: Ahorros,
    /** Datos que alimentan «Sobra del sueldo». Si la planilla no los trae, quedan nulos. */
    val sobraSueldo: SobraSueldo = SobraSueldo(),
    /** Día en que se leyó esta foto de la planilla. */
    val fechaLectura: LocalDate = LocalDate.now(),
    /**
     * Pesos por dólar, celda de tipo de cambio del semáforo.
     * Cero si la planilla no lo trae: la UI no inventa un total en pesos.
     */
    val tipoCambio: Double = 0.0,
)

internal data class Ciclo(
    val codigo: String,
    val nombreMes: String,
    val cierre: LocalDate,
    val diasHastaCierre: Int,
    /**
     * Primer día del ciclo: el día siguiente al cierre anterior.
     * Sale del historial; si no está, se calcula con el cierre anterior de la planilla.
     */
    val inicio: LocalDate = cierre.minusMonths(1).plusDays(1),
) {
    /** "Noviembre, cierra el 26/11". */
    val etiqueta: String
        get() {
            val dia = cierre.dayOfMonth.toString().padStart(2, '0')
            val mes = cierre.monthValue.toString().padStart(2, '0')
            return "$nombreMes, cierra el $dia/$mes"
        }
}

internal enum class EstadoSemaforo { Verde, Amarillo, Rojo }

internal data class ResumenCiclo(
    val tope: Double,
    val gastado: Double,
    val teQuedan: Double,
    val porDia: Double,
    val estado: EstadoSemaforo,
    /** Verdadero cuando [teQuedan] es negativo. */
    val pasadoDeTope: Boolean,
)

internal data class Tarjeta(
    val marca: String,
    /** Variable del ciclo más fijos, cuotas y suscripciones, en un solo número. */
    val total: Double,
    val consumos: List<ConsumoTarjeta>,
    val cuotas: List<Cuota>,
    /** Servicios, seguros y suscripciones activos. Las cuotas van en [cuotas]. */
    val fijos: List<FijoTarjeta> = emptyList(),
)

internal data class FijoTarjeta(
    val concepto: String,
    val categoria: String,
    val monto: Double,
    val suscripcion: Boolean,
    /** Día 1–31 de la columna «Día de débito». Nulo si la celda está vacía. */
    val diaDebito: Int?,
)

internal data class ConsumoTarjeta(
    val fecha: LocalDate?,
    val comercio: String,
    val monto: Double,
    val categoria: String,
)

internal data class Cuota(
    val descripcion: String,
    val monto: Double,
    val actual: Int,
    val total: Int,
    val categoria: String = "",
    /** Día 1–31 de la compra original. Nulo si la celda está vacía. */
    val diaDebito: Int? = null,
) {
    val texto: String get() = "$actual de $total"
}

internal data class Movimiento(
    val fecha: LocalDate?,
    val comercio: String,
    val monto: Double,
    val categoria: String,
    val medio: String,
    val ciclo: String,
)

internal data class GastoCategoria(
    val categoria: String,
    val monto: Double,
)

/**
 * Cuenta del mes en Historial, columnas al lado de Ciclo.
 * Una celda vacía queda nula: no es cero. Ratti no calcula el ahorro.
 */
internal data class AhorroDelMes(
    val sueldoArs: Double? = null,
    val sueldoUsdc: Double? = null,
    val alquiler: Double? = null,
    val tarjetas: Double? = null,
    val imprevistos: Double? = null,
    val ahorroArs: Double? = null,
    val ahorroUsdc: Double? = null,
    val otrosArs: Double? = null,
    val otrosUsdc: Double? = null,
)

internal data class MesHistorial(
    val codigo: String,
    val nombreMes: String,
    val cierre: LocalDate?,
    val estado: String,
    val gasto: Double,
    val tope: Double,
    val categorias: List<GastoCategoria>,
    /** Primer día de ese ciclo, si la columna Inicio lo trae. */
    val inicio: LocalDate? = null,
    val ahorro: AhorroDelMes = AhorroDelMes(),
)

internal data class Ahorros(
    val colchonPesos: Double,
    val metaColchon: Double,
    /** Todo el VOOG es Casa: cuotapartes, valor a mercado y valor a costo. */
    val voogCuotapartes: Double,
    val voogMercadoUsd: Double,
    val voogCostoUsd: Double,
    val usdcTotal: Double,
    /**
     * MUELAS, ANTEOJOS, FOCUS, ELECTRO, GUSTOS y SIN_ASIGNAR.
     * SIN_ASIGNAR es el total menos la suma del resto, así la asignación cierra.
     */
    val asignacionUsdc: List<AsignacionUsdc>,
    /** "Dónde está" de cada bolsillo. Nulo si la celda viene vacía. */
    val dondeColchon: String? = null,
    val dondeUsdc: String? = null,
    val dondeVoog: String? = null,
    /** Fecha del precio a mercado del VOOG. */
    val fechaPrecioVoog: LocalDate? = null,
    /** Meta de Casa en dólares, si el objetivo la trae en USD. */
    val metaCasaUsd: Double? = null,
)

internal data class AsignacionUsdc(
    val fondo: String,
    val monto: Double,
    /** Meta del fondo en dólares. Nula si no está o no es en USD. */
    val metaUsd: Double? = null,
)

internal data class SobraSueldo(
    /** Valor de Semáforo!C25. Es una estimación hasta que la planilla guarde el sueldo real del mes. */
    val sueldo: Double? = null,
    /** Nulo mientras la planilla no tenga una fecha de cobro. */
    val fechaCobro: LocalDate? = null,
    /** Parte de Gabriel de la casa. No es el total «Casa (alquiler + servicios)». */
    val vivienda: Double? = null,
    /** Desglose disponible del ciclo de tarjeta ya cerrado. */
    val tarjetasCicloCerrado: TarjetasCicloCerrado? = null,
    /** Efectivo, débito, transferencias y Cuenta DNI del ciclo en curso. */
    val gastosNoTarjetaCiclo: Double? = null,
    /** Suma de Aportes del ciclo en curso. Equivale a «Total aportes» del semáforo. */
    val reintegrosCiclo: Double? = null,
    /**
     * Primer día del ciclo en curso.
     * Sale de la columna Inicio del Historial, o del cierre anterior (Semáforo C6) más un día.
     */
    val inicioCiclo: LocalDate? = null,
)

internal data class TarjetasCicloCerrado(
    val visa: Double? = null,
    val amex: Double? = null,
    /** Resumen conjunto de Historial cuando Visa y Amex no están separados. */
    val combinado: Double? = null,
) {
    val separado: Boolean get() = visa != null && amex != null
}

internal sealed class ErrorModelo(message: String) : Exception(message) {
    data object SinCierre : ErrorModelo("No encontré la fecha de cierre.")
    data object CierreIlegible : ErrorModelo("No pude leer la fecha de cierre.")
    data object SinCiclo : ErrorModelo("No encontré el ciclo.")
    data object CicloIlegible : ErrorModelo("El ciclo no tiene forma AAAA-MM.")
    data object SinTope : ErrorModelo("No encontré el tope del ciclo.")
    data object TopeIlegible : ErrorModelo("No pude leer el tope del ciclo.")
    data object SinGastado : ErrorModelo("No encontré el gastado del ciclo.")
    data object GastadoIlegible : ErrorModelo("No pude leer el gastado del ciclo.")
    data object SinDisponible : ErrorModelo("No encontré cuánto queda del tope.")
    data object DisponibleIlegible : ErrorModelo("No pude leer cuánto queda del tope.")
    data object PorDiaIlegible : ErrorModelo("No pude leer el monto por día.")
    data class Pestana(val nombre: String) : ErrorModelo("No encontré la pestaña $nombre.")
}
