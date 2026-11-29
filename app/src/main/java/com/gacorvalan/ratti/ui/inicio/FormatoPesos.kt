package com.gacorvalan.ratti.ui.inicio

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val simbolosAr = DecimalFormatSymbols(Locale.forLanguageTag("es-AR")).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

private val pesosFmt = DecimalFormat("#,##0", simbolosAr)

private val porcentajeFmt = DecimalFormat("#,##0.0", simbolosAr).apply {
    roundingMode = RoundingMode.HALF_UP
}

/** "$279.251", sin decimales y sin espacio después del peso. El signo queda adelante. */
internal fun pesos(valor: Long): String {
    val cuerpo = pesosFmt.format(kotlin.math.abs(valor))
    return if (valor < 0) "−$$cuerpo" else "$$cuerpo"
}

/** Pesos enteros, redondeo half-up. Un valor que no es finito cuenta como cero. */
internal fun pesosEnteros(valor: Double): Long {
    if (!valor.isFinite()) return 0L
    return BigDecimal.valueOf(valor).setScale(0, RoundingMode.HALF_UP).longValueExact()
}

/** "21,5" o "35" si el decimal es cero. Sin el símbolo de porcentaje. */
internal fun porcentaje(valor: Double): String {
    val texto = porcentajeFmt.format(kotlin.math.abs(valor))
    return if (texto.endsWith(",0")) texto.dropLast(2) else texto
}

internal fun saludoInicio(nombrePila: String?): String {
    val nombre = nombrePila?.trim()?.takeIf(String::isNotEmpty)
        ?: return "HOLA."
    return "HOLA, ${nombre.uppercase(Locale.forLanguageTag("es-AR"))}."
}

internal fun montoPrincipalSaldo(estado: EstadoInicio): String =
    pesos(if (estado.excedido) estado.gastadoSobreTope else estado.queda)

internal fun textoPieGasto(estado: EstadoInicio): String {
    val verbo = if (estado.excedido) "Gastaste" else "Usaste"
    return "$verbo ${pesos(estado.usado)} de ${pesos(estado.tope)}"
}

internal fun textoPiePorcentaje(estado: EstadoInicio): String {
    val porcentaje = valorPiePorcentaje(estado)
    return if (estado.excedido) "$porcentaje% DEL TOPE" else "QUEDA $porcentaje%"
}

internal fun valorPiePorcentaje(estado: EstadoInicio): String {
    if (!estado.excedido) {
        val porcentaje = porcentaje(estado.porcentajeRestante)
        return if (estado.porcentajeRestante < 0.0) "−$porcentaje" else porcentaje
    }
    if (estado.tope <= 0L) return "0"
    val porcentajeGastado = (estado.usado.toDouble() / estado.tope * 100.0).let {
        kotlin.math.round(it)
    }
    return porcentaje(porcentajeGastado)
}
