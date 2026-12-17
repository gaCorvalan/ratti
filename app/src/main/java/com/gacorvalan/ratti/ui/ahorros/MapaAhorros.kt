package com.gacorvalan.ratti.ui.ahorros

import com.gacorvalan.ratti.datos.modelo.Ahorros
import com.gacorvalan.ratti.datos.nombreDeMes
import com.gacorvalan.ratti.ui.inicio.pesos
import com.gacorvalan.ratti.ui.inicio.pesosEnteros
import com.gacorvalan.ratti.ui.inicio.porcentaje
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.util.Locale

/**
 * Los pesos son el colchón. El VOOG es Casa, a mercado y a costo.
 * El USDC se reparte por monto entre los cinco objetivos. Sin asignar
 * es el resto, para que la suma cierre siempre. Gustos es un fondo, no una meta.
 * El lugar, la fecha del precio y la meta en dólares salen de Fondos cuando están.
 * Lotes y comisión no están en la planilla: no se rellenan con números de ejemplo.
 */
internal fun resumenDe(
    ahorros: Ahorros,
    tipoCambio: Double,
    hoy: LocalDate = LocalDate.now(),
): ResumenAhorros {
    val usdMercado = suma(ahorros.voogMercadoUsd, ahorros.usdcTotal)
    val usdCosto = suma(ahorros.voogCostoUsd, ahorros.usdcTotal)
    val tc = tipoCambio.takeIf { it.isFinite() && it > 0.0 }
    val totalPesos = when {
        usdMercado == null -> null
        usdMercado == 0.0 -> pesosSiFinito(ahorros.colchonPesos)
        tc == null -> null
        else -> pesosSiFinito(ahorros.colchonPesos + usdMercado * tc)
    }
    val colchon = colchonDe(ahorros)
    val casa = casaDe(ahorros)
    val dolares = dolaresDe(ahorros)
    val metas = metasDe(colchon, casa, dolares)
    return ResumenAhorros(
        totalPesos = totalPesos,
        usdMercado = usdMercado,
        usdCosto = usdCosto,
        tipoCambio = tc,
        colchon = colchon,
        casa = casa,
        dolares = dolares,
        metas = metas,
        historia = historiaDe(
            movimientos = ahorros.movimientos,
            hoy = hoy,
            tipoCambio = tc,
            metaColchon = colchon.meta,
            faltanteColchon = colchon.diferencia?.takeIf { it > 0L },
        ),
        hitosAlcanzados = metas.flatMap { hitosAlcanzados(it.id, it.fraccion) },
    )
}

internal data class ResumenAhorros(
    /** Nulo cuando hace falta un tipo de cambio y la planilla no lo trae. */
    val totalPesos: Long?,
    val usdMercado: Double?,
    val usdCosto: Double?,
    val tipoCambio: Double?,
    val colchon: ColchonUi,
    val casa: CasaUi,
    val dolares: DolaresUi,
    val metas: List<MetaResumen> = emptyList(),
    /**
     * Lo que se puede armar con los movimientos. La serie de 6 meses del total
     * a mercado no está en la planilla: queda vacía y la pantalla no la dibuja.
     */
    val historia: HistoriaAhorros = HistoriaAhorros(null, null, null, emptyList()),
    val hitosAlcanzados: List<ClaveHito> = emptyList(),
    /** Alturas de ejemplo del frame. La planilla no las trae. */
    val evolucion: List<Float>? = null,
)

internal data class ColchonUi(
    val pesos: Long?,
    val meta: Long?,
    /** Positivo si falta, negativo si se pasó, cero si llegó justo. Nulo sin meta. */
    val diferencia: Long?,
    val fraccion: Float?,
    val porcentaje: Double?,
    /** Banco o lugar del bolsillo de pesos. Nulo si Fondos no lo trae. */
    val donde: String? = null,
)

internal data class CasaUi(
    val mercado: Double?,
    val costo: Double?,
    val resultado: Double?,
    /** Nulo si no hay costo contra el cual medir. */
    val porcentaje: Double?,
    val cuotapartes: Double?,
    /** Mercado dividido las cuotapartes. Nulo si no se puede. */
    val precio: Double?,
    /** Dónde está el VOOG. Nulo si la celda está vacía. */
    val donde: String? = null,
    /** Fecha del precio a mercado. Nula si no está. */
    val fechaPrecio: LocalDate? = null,
    /** Meta de Casa en dólares. Nula si no está o no es en USD. */
    val metaUsd: Double? = null,
)

internal data class DolaresUi(
    val total: Double,
    val sinAsignar: Double,
    val objetivos: List<ObjetivoUi>,
    /** Dónde está el USDC. Nulo si la celda está vacía. */
    val donde: String? = null,
)

internal enum class ClaseMeta { Colchon, Casa, Fondo, Gustos }

internal data class MetaResumen(
    val id: String,
    val nombre: String,
    val inicial: String,
    val tono: TonoMeta,
    val clase: ClaseMeta,
    val montoPesos: Long?,
    val montoUsd: Double?,
    val metaPesos: Long?,
    val metaUsd: Double?,
    val fraccion: Float?,
    val porcentaje: Double?,
    val faltanPesos: Long?,
    val faltanUsd: Double?,
    /** Porcentaje de Casa contra el costo. Negativo si pierde. */
    val vsCosto: Double?,
    val precioUsd: Double? = null,
    val fechaPrecio: LocalDate? = null,
)

internal data class ObjetivoUi(
    val id: String,
    val nombre: String,
    val monto: Double,
    /** Gustos no tiene barra ni porcentaje: es un fondo. */
    val fondo: Boolean,
    /** Meta en dólares. Nula si Fondos no la trae en USD. */
    val metaUsd: Double? = null,
)

internal enum class RotuloObjetivo { Fondo, SinMeta }

internal fun rotuloObjetivo(objetivo: ObjetivoUi): RotuloObjetivo? = when {
    objetivo.fondo -> RotuloObjetivo.Fondo
    objetivo.metaUsd == null -> RotuloObjetivo.SinMeta
    else -> null
}

private data class Definicion(val id: String, val nombre: String, val fondo: Boolean)

private val OBJETIVOS = listOf(
    Definicion("MUELAS", "Muelas", fondo = false),
    Definicion("ANTEOJOS", "Anteojos", fondo = false),
    Definicion("FOCUS", "Focus", fondo = false),
    Definicion("ELECTRO", "Electro", fondo = false),
    Definicion("GUSTOS", "Gustos", fondo = true),
)

private fun metasDe(colchon: ColchonUi, casa: CasaUi, dolares: DolaresUi): List<MetaResumen> {
    val metas = ArrayList<MetaResumen>()
    metas += MetaResumen(
        id = "COLCHON",
        nombre = "Colchón",
        inicial = "C",
        tono = tonoMeta(0),
        clase = ClaseMeta.Colchon,
        montoPesos = colchon.pesos,
        montoUsd = null,
        metaPesos = colchon.meta,
        metaUsd = null,
        fraccion = colchon.fraccion,
        porcentaje = colchon.porcentaje,
        faltanPesos = colchon.diferencia,
        faltanUsd = null,
        vsCosto = null,
    )
    metas += MetaResumen(
        id = "CASA",
        nombre = "Casa · VOOG",
        inicial = "V",
        tono = tonoMeta(1),
        clase = ClaseMeta.Casa,
        montoPesos = null,
        montoUsd = casa.mercado,
        metaPesos = null,
        metaUsd = casa.metaUsd?.takeIf { it > 0.0 },
        fraccion = null,
        porcentaje = null,
        faltanPesos = null,
        faltanUsd = null,
        vsCosto = casa.porcentaje,
        precioUsd = casa.precio,
        fechaPrecio = casa.fechaPrecio,
    )
    dolares.objetivos.forEachIndexed { indice, objetivo ->
        val meta = objetivo.metaUsd?.takeIf { it > 0.0 && !objetivo.fondo }
        val fraccion = meta?.let { (objetivo.monto / it).toFloat().coerceIn(0f, 1f) }
        val porcentaje = meta?.let { objetivo.monto / it * 100.0 }
        val faltan = meta?.let { it - objetivo.monto }
        metas += MetaResumen(
            id = objetivo.id,
            nombre = objetivo.nombre,
            inicial = objetivo.nombre.first().uppercaseChar().toString(),
            tono = tonoMeta(indice + 2),
            clase = if (objetivo.fondo) ClaseMeta.Gustos else ClaseMeta.Fondo,
            montoPesos = null,
            montoUsd = objetivo.monto,
            metaPesos = null,
            metaUsd = meta,
            fraccion = fraccion,
            porcentaje = porcentaje,
            faltanPesos = null,
            faltanUsd = faltan,
            vsCosto = null,
        )
    }
    return metas
}

private fun colchonDe(ahorros: Ahorros): ColchonUi {
    val pesos = pesosSiFinito(ahorros.colchonPesos)
    val meta = pesosSiFinito(ahorros.metaColchon)?.takeIf { it > 0L }
    val donde = ahorros.dondeColchon?.takeIf { it.isNotBlank() }
    if (pesos == null || meta == null) {
        return ColchonUi(pesos, meta, diferencia = null, fraccion = null, porcentaje = null, donde = donde)
    }
    val diferencia = meta - pesos
    val fraccion = (pesos.toFloat() / meta.toFloat()).coerceIn(0f, 1f)
    val porcentaje = pesos.toDouble() / meta.toDouble() * 100.0
    return ColchonUi(pesos, meta, diferencia, fraccion, porcentaje, donde)
}

private fun casaDe(ahorros: Ahorros): CasaUi {
    val mercado = finito(ahorros.voogMercadoUsd)
    val costo = finito(ahorros.voogCostoUsd)
    val papeles = finito(ahorros.voogCuotapartes)?.takeIf { it > 0.0 }
    val resultado = if (mercado != null && costo != null) mercado - costo else null
    val porcentaje = if (costo != null && costo > 0.0 && mercado != null) {
        (mercado - costo) / costo * 100.0
    } else {
        null
    }
    val precio = if (mercado != null && papeles != null) mercado / papeles else null
    return CasaUi(
        mercado = mercado,
        costo = costo,
        resultado = resultado,
        porcentaje = porcentaje,
        cuotapartes = papeles,
        precio = precio,
        donde = ahorros.dondeVoog?.takeIf { it.isNotBlank() },
        fechaPrecio = ahorros.fechaPrecioVoog,
        metaUsd = ahorros.metaCasaUsd?.takeIf { it.isFinite() },
    )
}

private fun dolaresDe(ahorros: Ahorros): DolaresUi {
    val porId = ahorros.asignacionUsdc.associateBy { it.fondo }
    val total = centavos(ahorros.usdcTotal)
    val objetivos = OBJETIVOS.map { definicion ->
        val asignacion = porId[definicion.id]
        ObjetivoUi(
            id = definicion.id,
            nombre = definicion.nombre,
            monto = desdeCentavos(centavos(asignacion?.monto ?: 0.0)),
            fondo = definicion.fondo,
            metaUsd = asignacion?.metaUsd?.takeIf { it.isFinite() },
        )
    }
    val asignado = objetivos.sumOf { centavos(it.monto) }
    return DolaresUi(
        total = desdeCentavos(total),
        sinAsignar = desdeCentavos(total - asignado),
        objetivos = objetivos,
        donde = ahorros.dondeUsdc?.takeIf { it.isNotBlank() },
    )
}

private val simbolosAr = DecimalFormatSymbols(Locale.forLanguageTag("es-AR")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

private val usdFmt = DecimalFormat("#,##0.00", simbolosAr).apply {
    roundingMode = RoundingMode.HALF_UP
}

private val usdEnteroFmt = DecimalFormat("#,##0", simbolosAr)

private val papelesFmt = DecimalFormat("#,##0.########", simbolosAr).apply {
    roundingMode = RoundingMode.HALF_UP
}

/** "US$1.204,22". El signo queda adelante. */
internal fun dolares(valor: Double): String = moneda("US$", valor, usdFmt)

/** "US$120" si no hay centavos, "US$120,50" si los hay. */
internal fun dolaresCortos(valor: Double): String {
    if (!valor.isFinite()) return "US$—"
    val redondeado = BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP)
    if (redondeado.stripTrailingZeros().scale() > 0) return dolares(valor)
    val numero = redondeado.setScale(0, RoundingMode.UNNECESSARY).longValueExact()
    val cuerpo = usdEnteroFmt.format(kotlin.math.abs(numero))
    return if (valor < 0.0) "−US$$cuerpo" else "US$$cuerpo"
}

internal fun porcentajeEntero(valor: Double): Int =
    BigDecimal.valueOf(valor).setScale(0, RoundingMode.HALF_UP).toInt()

internal fun mesDeAporte(aporte: AporteMes): String = nombreDeMes(aporte.mes)

internal fun mesDeLlegada(fecha: LocalDate): String {
    val nombre = nombreDeMes(fecha.monthValue).lowercase(Locale.forLanguageTag("es-AR"))
    return "$nombre ${fecha.year}"
}

internal fun montoConSigno(neto: Long): String =
    if (neto < 0L) pesos(neto) else "+${pesos(neto)}"

/** "USDC 400,00". */
internal fun usdc(valor: Double): String = moneda("USDC ", valor, usdFmt)

/** Cuotapartes, sin inventar decimales de más. */
internal fun papeles(valor: Double): String = papelesFmt.format(valor)

/** "67,3%" o "−3,7%". */
internal fun porcentajeFirmado(valor: Double): String {
    val texto = porcentaje(valor)
    return if (valor < 0.0) "−$texto%" else "$texto%"
}

/** "10/11", como en el detalle de Casa. */
internal fun fechaCorta(fecha: LocalDate): String {
    val dia = fecha.dayOfMonth.toString().padStart(2, '0')
    val mes = fecha.monthValue.toString().padStart(2, '0')
    return "$dia/$mes"
}

/** Tipo de cambio en pesos, con centavos. */
internal fun tipoCambioTexto(valor: Double): String {
    val cuerpo = usdFmt.format(kotlin.math.abs(valor))
    return if (valor < 0.0) "−$$cuerpo" else "$$cuerpo"
}

internal fun pesosDe(valor: Long): String = pesos(valor)

private fun moneda(prefijo: String, valor: Double, formato: DecimalFormat): String {
    if (!valor.isFinite()) return "${prefijo}—"
    val cuerpo = formato.format(kotlin.math.abs(valor))
    return if (valor < 0.0) "−$prefijo$cuerpo" else "$prefijo$cuerpo"
}

private fun finito(valor: Double): Double? = valor.takeIf { it.isFinite() }

private fun suma(a: Double, b: Double): Double? {
    if (!a.isFinite() || !b.isFinite()) return null
    return a + b
}

private fun pesosSiFinito(valor: Double): Long? = if (valor.isFinite()) pesosEnteros(valor) else null

private fun centavos(valor: Double): Long {
    if (!valor.isFinite()) return 0L
    return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
}

private fun desdeCentavos(centavos: Long): Double = BigDecimal.valueOf(centavos, 2).toDouble()
