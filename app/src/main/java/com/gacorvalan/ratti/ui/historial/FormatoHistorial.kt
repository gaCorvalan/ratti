package com.gacorvalan.ratti.ui.historial

import com.gacorvalan.ratti.ui.inicio.pesos
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val simbolosAr = DecimalFormatSymbols(Locale.forLanguageTag("es-AR")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

private val porcentajeFmt = DecimalFormat("#,##0.0", simbolosAr).apply {
    roundingMode = RoundingMode.HALF_UP
}

private val localeEs = Locale.forLanguageTag("es-AR")

private val siglas = mapOf(
    "enero" to "ENE",
    "febrero" to "FEB",
    "marzo" to "MAR",
    "abril" to "ABR",
    "mayo" to "MAY",
    "junio" to "JUN",
    "julio" to "JUL",
    "agosto" to "AGO",
    "septiembre" to "SEP",
    "octubre" to "OCT",
    "noviembre" to "NOV",
    "diciembre" to "DIC",
)

private fun porcentaje(valor: Double): String = porcentajeFmt.format(valor)

/** "JUN" para el eje del gráfico. */
internal fun siglaMes(mes: String): String =
    siglas[mes.trim().lowercase(localeEs)]
        ?: mes.trim().take(3).uppercase(localeEs)

/** "NOVIEMBRE · CIERRA 26/11". */
internal fun pastillaCiclo(mes: String, cierre: String): String {
    val titulo = mes.uppercase(localeEs)
    if (cierre.isBlank()) return titulo
    return "$titulo · CIERRA $cierre"
}

/** "78%" contra el tope, sin decimales. */
internal fun textoPorcentajeTope(ciclo: CicloHistorial): String = "${ciclo.porcentajeEntero}%"

/** "15,3%" de la categoría contra el tope del ciclo. */
internal fun textoPorcentajeCategoria(monto: Long, tope: Long): String =
    "${porcentaje(porcentajeCategoria(monto, tope))}%"

/** "de $1.300.000  ·  te quedan $279.251". */
internal fun subtituloHero(ciclo: CicloHistorial): String {
    val verbo = if (ciclo.excedido) "te pasaste" else "te quedan"
    val delta = pesos(kotlin.math.abs(ciclo.queda))
    return "de ${pesos(ciclo.tope)}  ·  $verbo $delta"
}

internal fun textoUsaste(ciclo: CicloHistorial): String =
    "Usaste ${pesos(ciclo.gasto)} de ${pesos(ciclo.tope)}"

internal fun marcaSemaforo(ciclo: CicloHistorial): String {
    val pct = porcentaje(porcentajeMarca(ciclo.gasto, ciclo.tope))
    return if (ciclo.excedido) "TE PASASTE $pct%" else "QUEDA $pct%"
}

private val unDecimal = DecimalFormat("#,##0.0", simbolosAr).apply {
    roundingMode = RoundingMode.HALF_UP
}

private val entero = DecimalFormat("#,##0", simbolosAr)

/** "590 USDC". El signo menos, si hay, va adelante y sin peso. */
internal fun textoUsdc(valor: Long): String {
    val cuerpo = entero.format(kotlin.math.abs(valor))
    return if (valor < 0) "−$cuerpo USDC" else "$cuerpo USDC"
}

/** "$450.000 + 600 USDC". Si falta una moneda, no se inventa. Si faltan las dos, null. */
internal fun textoArsYUsdc(ars: Long?, usdc: Long?): String? {
    val partes = listOfNotNull(ars?.let(::pesos), usdc?.let(::textoUsdc))
    return partes.joinToString(" + ").ifEmpty { null }
}

internal fun textoMonto(ars: Long?, usdc: Long? = null): String =
    textoArsYUsdc(ars, usdc) ?: "sin dato"

/** Línea bajo el mes. Nula cuando el ahorro en pesos es negativo: ahí va la pastilla. */
internal fun textoLineaAhorro(ciclo: CicloHistorial): String? {
    val ahorro = ciclo.ahorro
    if (ahorro.faltante) return null
    val montos = textoArsYUsdc(ahorro.ahorroArs, ahorro.ahorroUsdc) ?: return "Ahorro: sin dato en la planilla"
    val verbo = if (ciclo.actual) "Ahorraste hasta hoy" else "Ahorraste"
    return "$verbo $montos"
}

/** "Este mes faltaron $90.000". Nula si el ahorro en pesos no es negativo. */
internal fun textoFaltante(ciclo: CicloHistorial): String? {
    val ars = ciclo.ahorro.ahorroArs ?: return null
    if (ars >= 0L) return null
    return "Este mes faltaron ${pesos(-ars)}"
}

internal fun mesAnterior(mes: String): String {
    val indice = com.gacorvalan.ratti.datos.NOMBRES_MES.indexOfFirst {
        it.equals(mes, ignoreCase = true)
    }
    if (indice < 0) return "el ciclo anterior"
    val previo = com.gacorvalan.ratti.datos.NOMBRES_MES[(indice + 11) % 12]
    return previo.lowercase(localeEs)
}

internal data class TicketAhorro(
    val sueldo: String,
    val alquiler: String,
    val etiquetaTarjetas: String,
    val tarjetas: String,
    val imprevistos: String,
    val otros: String,
    val etiquetaResultado: String,
    val resultado: String,
    val faltante: Boolean,
    val nota: String?,
)

internal fun ticketDe(ciclo: CicloHistorial): TicketAhorro {
    val ahorro = ciclo.ahorro
    val nota = if (ahorro.faltante && (ahorro.ahorroUsdc ?: 0L) > 0L) {
        "En dólares ahorraste ${textoUsdc(ahorro.ahorroUsdc ?: 0L)}."
    } else {
        null
    }
    return TicketAhorro(
        sueldo = textoMonto(ahorro.sueldoArs, ahorro.sueldoUsdc),
        alquiler = textoMonto(ahorro.alquiler),
        etiquetaTarjetas = "− Tarjetas de ${mesAnterior(ciclo.mes)}",
        tarjetas = textoMonto(ahorro.tarjetas),
        imprevistos = textoMonto(ahorro.imprevistos),
        otros = textoMonto(ahorro.otrosArs, ahorro.otrosUsdc),
        etiquetaResultado = if (ahorro.faltante) "Este mes faltaron" else "Ahorraste",
        resultado = if (ahorro.faltante) {
            pesos(-(ahorro.ahorroArs ?: 0L))
        } else {
            textoMonto(ahorro.ahorroArs, ahorro.ahorroUsdc)
        },
        faltante = ahorro.faltante,
        nota = nota,
    )
}

/** "+$70.000" o "−$70.000". El cero no lleva signo de más. */
internal fun textoDiferencia(valor: Long): String =
    if (valor > 0L) "+${pesos(valor)}" else pesos(valor)

internal fun textoDiferenciaUsdc(valor: Long): String =
    if (valor > 0L) "+${textoUsdc(valor)}" else textoUsdc(valor)

internal data class ComparacionCategoria(
    val nombre: String,
    val abierto: Long,
    val comparado: Long,
) {
    val diferencia: Long get() = abierto - comparado
}

internal data class ComparacionMeses(
    val diferenciaGasto: Long,
    val fraseGasto: String,
    val mostrarAhorro: Boolean,
    val diferenciaAhorroArs: Long,
    val diferenciaAhorroUsdc: Long?,
    val fraseAhorro: String,
    val categorias: List<ComparacionCategoria>,
)

/**
 * El porcentaje del gasto sale del mes contra el que se compara.
 * Si ese gasto es $0, queda la diferencia en pesos y no hay porcentaje.
 * El bloque de ahorro se esconde si a alguno de los dos le falta el ahorro en pesos.
 */
internal fun compararMeses(abierto: CicloHistorial, comparado: CicloHistorial): ComparacionMeses {
    val diferencia = abierto.gasto - comparado.gasto
    val porcentaje = if (comparado.gasto == 0L) {
        null
    } else {
        kotlin.math.abs(diferencia).toDouble() * 100.0 / comparado.gasto.toDouble()
    }
    val nombres = (abierto.categorias.map { it.nombre } + comparado.categorias.map { it.nombre })
        .distinct()
    val categorias = nombres.map { nombre ->
        ComparacionCategoria(
            nombre = nombre,
            abierto = montoDe(abierto, nombre),
            comparado = montoDe(comparado, nombre),
        )
    }.filter { it.abierto != 0L || it.comparado != 0L }
        .sortedWith(compareByDescending<ComparacionCategoria> { it.abierto }.thenByDescending { it.comparado })
    val arsAbierto = abierto.ahorro.ahorroArs
    val arsComparado = comparado.ahorro.ahorroArs
    val mostrarAhorro = arsAbierto != null && arsComparado != null
    val diffArs = if (mostrarAhorro) arsAbierto - arsComparado else 0L
    val usdcAbierto = abierto.ahorro.ahorroUsdc
    val usdcComparado = comparado.ahorro.ahorroUsdc
    val diffUsdc = if (usdcAbierto != null && usdcComparado != null) {
        usdcAbierto - usdcComparado
    } else {
        null
    }
    return ComparacionMeses(
        diferenciaGasto = diferencia,
        fraseGasto = fraseGasto(diferencia, porcentaje, comparado.mes),
        mostrarAhorro = mostrarAhorro,
        diferenciaAhorroArs = diffArs,
        diferenciaAhorroUsdc = diffUsdc,
        fraseAhorro = fraseAhorro(diffArs, diffUsdc, comparado.mes),
        categorias = categorias,
    )
}

/** El ciclo inmediatamente anterior, o el más cercano si ese no está. */
internal fun cicloParaComparar(ciclos: List<CicloHistorial>, id: String): CicloHistorial? {
    val indice = ciclos.indexOfFirst { it.id == id }
    if (indice < 0 || ciclos.size < 2) return null
    return ciclos.getOrNull(indice + 1) ?: ciclos.getOrNull(indice - 1)
}

internal fun puedeComparar(ciclos: List<CicloHistorial>): Boolean = ciclos.size >= 2

private fun montoDe(ciclo: CicloHistorial, nombre: String): Long =
    ciclo.categorias.firstOrNull { it.nombre == nombre }?.monto ?: 0L

private fun fraseGasto(diferencia: Long, porcentaje: Double?, mes: String): String = when {
    diferencia == 0L -> "Mismo gasto"
    porcentaje == null && diferencia < 0L -> "menos que en $mes"
    porcentaje == null && diferencia > 0L -> "más que en $mes"
    diferencia < 0L -> "${unDecimal.format(porcentaje ?: 0.0)}% menos que en $mes"
    else -> "${unDecimal.format(porcentaje ?: 0.0)}% más que en $mes"
}

private fun fraseAhorro(diffArs: Long, diffUsdc: Long?, mes: String): String {
    val sentido = when {
        diffArs > 0L -> "más"
        diffArs < 0L -> "menos"
        (diffUsdc ?: 0L) > 0L -> "más"
        (diffUsdc ?: 0L) < 0L -> "menos"
        else -> null
    }
    return if (sentido == null) "Mismo ahorro" else "Ahorraste $sentido que en $mes"
}

/** Lo que lee el lector de pantalla: el ciclo, el gasto, el porcentaje y el ahorro. */
internal fun descripcionMes(ciclo: CicloHistorial): String {
    val ahorro = textoFaltante(ciclo) ?: textoLineaAhorro(ciclo).orEmpty()
    return "${ciclo.frase}. ${pesos(ciclo.gasto)}. ${textoPorcentajeTope(ciclo)}. $ahorro"
}
