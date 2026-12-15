package com.gacorvalan.ratti.ui.sobra

import com.gacorvalan.ratti.datos.modelo.ModeloFinanzas
import com.gacorvalan.ratti.datos.modelo.TarjetasCicloCerrado
import com.gacorvalan.ratti.ui.inicio.pesosEnteros
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

internal enum class EstadoSobraSueldo {
    Normal,
    CambioDeCiclo,
    DiaDeCobro,
    EnRojo,
    SinSueldo,
    DatoIncompleto,
    Cargando,
}

internal enum class ConceptoSobra {
    Sueldo,
    Visa,
    Amex,
    TarjetasYGastos,
    Vivienda,
    GastosNoTarjeta,
    Reintegros,
}

internal enum class TipoImporteSobra {
    Ingreso,
    Gasto,
    Reintegro,
}

internal enum class ColorPuntoSobra {
    Cobalto,
    Rosa,
    Naranja,
    Teal,
    Tinta,
    Lima,
}

internal data class LineaSobra(
    val concepto: ConceptoSobra,
    val detalle: String,
    /** Importe positivo; el signo se decide por [tipo]. */
    val importe: Long?,
    val tipo: TipoImporteSobra,
    val color: ColorPuntoSobra,
)

internal data class SobraSueldoVista(
    val estado: EstadoSobraSueldo,
    val hoy: LocalDate,
    val actualizado: LocalDate,
    val cierre: LocalDate,
    val inicioCiclo: LocalDate?,
    val fechaCobro: LocalDate?,
    val sueldo: Long?,
    val vivienda: Long?,
    val lineasActuales: List<LineaSobra>,
    val lineasCicloCerrado: List<LineaSobra>,
    val sobraSiguiente: Long?,
    val sobraAnterior: Long?,
    val gastosConocidos: Long?,
    /** Ahorro del mes ARS del ciclo que se está mirando. Vacío en la planilla queda nulo. */
    val ahorroDelMesArs: Long? = null,
) {
    val mesActual: String get() = nombreMes(YearMonth.from(cierre))
    val mesSiguiente: String get() = nombreMes(YearMonth.from(cierre).plusMonths(1))
    val fechaCortaCierre: String get() = fechaCorta(cierre)
    val fechaCortaInicio: String get() = inicioCiclo?.let(::fechaCorta).orEmpty()
    val fechaActualizacion: String get() = fechaLarga(actualizado)
    val esDiaDeCobro: Boolean get() = fechaCobro == hoy
}

internal fun sobraSueldoDe(
    finanzas: ModeloFinanzas,
    hoy: LocalDate,
): SobraSueldoVista {
    val ciclo = finanzas.ciclo
    val datos = finanzas.sobraSueldo
    val inicioCiclo = datos.inicioCiclo
    val sueldoOriginal = datos.sueldo
    val sueldo = sueldoOriginal?.let(::pesosEnteros)
    val viviendaOriginal = datos.vivienda
    val vivienda = datos.vivienda?.let(::pesosEnteros)
    val visaActualOriginal = finanzas.tarjetas
        .firstOrNull { it.marca.equals("Visa", ignoreCase = true) }
        ?.total
    val amexActualOriginal = finanzas.tarjetas
        .firstOrNull { it.marca.equals("Amex", ignoreCase = true) }
        ?.total
    val visaActual = visaActualOriginal?.let(::pesosEnteros)
    val amexActual = amexActualOriginal?.let(::pesosEnteros)
    val totalTarjetasActualesOriginal = if (visaActualOriginal != null && amexActualOriginal != null) {
        visaActualOriginal + amexActualOriginal
    } else {
        finanzas.tarjetas.sumOf { it.total }
    }
    val tarjetasCerradas = datos.tarjetasCicloCerrado
    val totalCerrado = tarjetasCerradas?.totalOriginal()
    val gastosNoTarjeta = datos.gastosNoTarjetaCiclo?.let(::pesosEnteros)
    val reintegros = datos.reintegrosCiclo?.let(::pesosEnteros)
    val mainAmount = if (sueldoOriginal != null && viviendaOriginal != null) {
        pesosEnteros(sueldoOriginal - totalTarjetasActualesOriginal - viviendaOriginal)
    } else null
    val previousAmount = if (
        sueldoOriginal != null && viviendaOriginal != null && totalCerrado != null &&
        datos.gastosNoTarjetaCiclo != null && datos.reintegrosCiclo != null
    ) {
        pesosEnteros(
            sueldoOriginal - totalCerrado - viviendaOriginal -
                datos.gastosNoTarjetaCiclo + datos.reintegrosCiclo,
        )
    } else null
    val estado = when {
        sueldo == null -> EstadoSobraSueldo.SinSueldo
        mainAmount == null -> EstadoSobraSueldo.DatoIncompleto
        datos.fechaCobro == hoy -> EstadoSobraSueldo.DiaDeCobro
        hoy == inicioCiclo -> EstadoSobraSueldo.CambioDeCiclo
        mainAmount < 0L -> EstadoSobraSueldo.EnRojo
        else -> EstadoSobraSueldo.Normal
    }

    val lineasActuales = buildList {
        add(
            LineaSobra(
                ConceptoSobra.Sueldo,
                "Estimado según el último dato de la planilla",
                sueldo,
                TipoImporteSobra.Ingreso,
                ColorPuntoSobra.Cobalto,
            ),
        )
        if (visaActual != null) {
            add(lineaTarjeta(ConceptoSobra.Visa, visaActual, ColorPuntoSobra.Rosa, ciclo.cierre))
        }
        if (amexActual != null) {
            add(lineaTarjeta(ConceptoSobra.Amex, amexActual, ColorPuntoSobra.Naranja, ciclo.cierre))
        }
        add(
            LineaSobra(
                ConceptoSobra.Vivienda,
                "Alquiler y servicios",
                vivienda,
                TipoImporteSobra.Gasto,
                ColorPuntoSobra.Teal,
            ),
        )
    }

    val lineaCicloCerrado = lineasTarjetasCerradas(tarjetasCerradas, ciclo.cierre.minusMonths(1))
    val lineasCicloAnterior = buildList {
        add(
            LineaSobra(
                ConceptoSobra.Sueldo,
                datos.fechaCobro?.let { "Según el último dato · ${fechaCorta(it)}" }
                    ?: "Estimado según el último dato de la planilla",
                sueldo,
                TipoImporteSobra.Ingreso,
                ColorPuntoSobra.Cobalto,
            ),
        )
        addAll(lineaCicloCerrado)
        add(
            LineaSobra(
                ConceptoSobra.Vivienda,
                "Alquiler y servicios",
                vivienda,
                TipoImporteSobra.Gasto,
                ColorPuntoSobra.Teal,
            ),
        )
        add(
            LineaSobra(
                ConceptoSobra.GastosNoTarjeta,
                inicioCiclo?.let { "Desde el ${fechaCorta(it)} · por ahora" }
                    ?: "En este ciclo · por ahora",
                gastosNoTarjeta,
                TipoImporteSobra.Gasto,
                ColorPuntoSobra.Tinta,
            ),
        )
        add(
            LineaSobra(
                ConceptoSobra.Reintegros,
                inicioCiclo?.let { "Lo que te devuelven desde el ${fechaCorta(it)}" }
                    ?: "Lo que te devuelven en este ciclo",
                reintegros,
                TipoImporteSobra.Reintegro,
                ColorPuntoSobra.Lima,
            ),
        )
    }

    val gastosConocidos = if (viviendaOriginal != null) {
        pesosEnteros(totalTarjetasActualesOriginal + viviendaOriginal)
    } else null
    return SobraSueldoVista(
        estado = estado,
        hoy = hoy,
        actualizado = finanzas.fechaLectura,
        cierre = ciclo.cierre,
        inicioCiclo = inicioCiclo,
        fechaCobro = datos.fechaCobro,
        sueldo = sueldo,
        vivienda = vivienda,
        lineasActuales = lineasActuales,
        lineasCicloCerrado = lineasCicloAnterior,
        sobraSiguiente = mainAmount,
        sobraAnterior = previousAmount,
        gastosConocidos = gastosConocidos,
        ahorroDelMesArs = finanzas.historial
            .firstOrNull { it.codigo == ciclo.codigo }
            ?.ahorro?.ahorroArs
            ?.takeIf { it.isFinite() }
            ?.let(::pesosEnteros),
    )
}

private fun TarjetasCicloCerrado.totalOriginal(): Double? = when {
    separado -> visa!! + amex!!
    combinado != null -> combinado
    else -> null
}

private fun lineasTarjetasCerradas(
    tarjetas: TarjetasCicloCerrado?,
    cierreAnterior: LocalDate,
): List<LineaSobra> {
    if (tarjetas == null) return emptyList()
    return if (tarjetas.separado) {
        listOf(
            lineaTarjetaCerrada(
                ConceptoSobra.Visa,
                pesosEnteros(tarjetas.visa!!),
                ColorPuntoSobra.Rosa,
                cierreAnterior,
            ),
            lineaTarjetaCerrada(
                ConceptoSobra.Amex,
                pesosEnteros(tarjetas.amex!!),
                ColorPuntoSobra.Naranja,
                cierreAnterior,
            ),
        )
    } else {
        tarjetas.combinado?.let {
            listOf(
                LineaSobra(
                    ConceptoSobra.TarjetasYGastos,
                    "Resumen del ciclo cerrado · ${fechaCorta(cierreAnterior)}",
                    pesosEnteros(it),
                    TipoImporteSobra.Gasto,
                    ColorPuntoSobra.Rosa,
                ),
            )
        }.orEmpty()
    }
}

private fun lineaTarjeta(
    concepto: ConceptoSobra,
    importe: Long,
    color: ColorPuntoSobra,
    cierre: LocalDate,
) = LineaSobra(
    concepto = concepto,
    detalle = "Lo que llevás en el resumen · cierra el ${fechaCorta(cierre)}",
    importe = importe,
    tipo = TipoImporteSobra.Gasto,
    color = color,
)

private fun lineaTarjetaCerrada(
    concepto: ConceptoSobra,
    importe: Long,
    color: ColorPuntoSobra,
    cierre: LocalDate,
) = LineaSobra(
    concepto = concepto,
    detalle = "Resumen cerrado el ${fechaCorta(cierre)}",
    importe = importe,
    tipo = TipoImporteSobra.Gasto,
    color = color,
)

private fun nombreMes(mes: YearMonth): String = NOMBRES_MES[mes.monthValue - 1]

internal fun rotuloMayusculas(plantilla: String, vararg valores: String): String =
    plantilla.format(*valores).uppercase(Locale.forLanguageTag("es-AR"))

private fun fechaCorta(fecha: LocalDate): String =
    "${fecha.dayOfMonth.toString().padStart(2, '0')}/${fecha.monthValue.toString().padStart(2, '0')}"

private fun fechaLarga(fecha: LocalDate): String =
    "${fechaCorta(fecha)}/${fecha.year}"

private val NOMBRES_MES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
)

internal fun sobraEjemploPreview(): SobraSueldoVista {
    val hoy = LocalDate.of(2026, 11, 29)
    val cierre = LocalDate.of(2026, 12, 26)
    val inicio = LocalDate.of(2026, 11, 27)
    val sueldo = 2_623_722L
    val vivienda = 497_935L
    val visaActual = 485_682L
    val amexActual = 123_363L
    val resumenActual = listOf(
        LineaSobra(
            ConceptoSobra.Sueldo,
            "Estimado según el último recibo · 03/01",
            sueldo,
            TipoImporteSobra.Ingreso,
            ColorPuntoSobra.Cobalto,
        ),
        LineaSobra(
            ConceptoSobra.Visa,
            "Lo que llevás en este resumen · cierra el 26/12",
            visaActual,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Rosa,
        ),
        LineaSobra(
            ConceptoSobra.Amex,
            "Lo que llevás en este resumen · cierra el 26/12",
            amexActual,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Naranja,
        ),
        LineaSobra(
            ConceptoSobra.Vivienda,
            "Alquiler y servicios",
            vivienda,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Teal,
        ),
    )
    val resumenAnterior = listOf(
        LineaSobra(
            ConceptoSobra.Sueldo,
            "Estimado según el último recibo · 03/12",
            sueldo,
            TipoImporteSobra.Ingreso,
            ColorPuntoSobra.Cobalto,
        ),
        LineaSobra(
            ConceptoSobra.Visa,
            "Resumen cerrado el 26/11 · vence el 11/12",
            729_564L,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Rosa,
        ),
        LineaSobra(
            ConceptoSobra.Amex,
            "Resumen cerrado el 26/11 · vence el 12/12",
            692_819L,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Naranja,
        ),
        LineaSobra(
            ConceptoSobra.Vivienda,
            "Alquiler y servicios",
            vivienda,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Teal,
        ),
        LineaSobra(
            ConceptoSobra.GastosNoTarjeta,
            "Desde el 27/11 · por ahora",
            0L,
            TipoImporteSobra.Gasto,
            ColorPuntoSobra.Tinta,
        ),
        LineaSobra(
            ConceptoSobra.Reintegros,
            "Lo que te devuelven desde el 27/11",
            0L,
            TipoImporteSobra.Reintegro,
            ColorPuntoSobra.Lima,
        ),
    )
    return SobraSueldoVista(
        estado = EstadoSobraSueldo.Normal,
        hoy = hoy,
        actualizado = hoy,
        cierre = cierre,
        inicioCiclo = inicio,
        fechaCobro = LocalDate.of(2026, 12, 3),
        sueldo = sueldo,
        vivienda = vivienda,
        lineasActuales = resumenActual,
        lineasCicloCerrado = resumenAnterior,
        sobraSiguiente = 1_516_742L,
        sobraAnterior = 703_404L,
        gastosConocidos = 1_106_980L,
        ahorroDelMesArs = 900_000L,
    )
}
