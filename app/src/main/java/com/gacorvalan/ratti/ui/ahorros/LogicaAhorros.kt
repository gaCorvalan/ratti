package com.gacorvalan.ratti.ui.ahorros

import com.gacorvalan.ratti.datos.normalizar
import com.gacorvalan.ratti.datos.modelo.MovimientoAhorro
import com.gacorvalan.ratti.ui.inicio.pesosEnteros
import java.time.LocalDate
import java.time.YearMonth

internal enum class TonoMeta { Teal, Pink, Tangerine, Lime, Cobalt }

private val TONOS = listOf(
    TonoMeta.Teal,
    TonoMeta.Pink,
    TonoMeta.Tangerine,
    TonoMeta.Lime,
    TonoMeta.Cobalt,
)

/** Colchón, Casa y después los fondos, en ese orden. El color da vueltas. */
internal fun tonoMeta(indice: Int): TonoMeta = TONOS[indice.floorMod(TONOS.size)]

private fun Int.floorMod(otro: Int): Int = ((this % otro) + otro) % otro

internal val HITOS = listOf(25, 50, 75, 100)

internal data class ClaveHito(val metaId: String, val porcentaje: Int)

internal data class ChipHito(
    val porcentaje: Int,
    /** Fondo negro y letra blanca. El pendiente va al revés. */
    val listo: Boolean,
    /** Solo el hito más alto ya alcanzado dice «LISTO». */
    val palabraListo: Boolean,
)

internal data class MemoriaHitos(
    val vistos: Set<String> = emptySet(),
    val inicializada: Boolean = false,
)

internal data class DecisionFestejo(
    val mostrar: ClaveHito?,
    val memoria: MemoriaHitos,
)

internal data class AporteMes(
    val anio: Int,
    val mes: Int,
    val neto: Long,
    /** El hito que se cruzó en ese mes, si hubo uno. */
    val hito: Int?,
)

internal data class RitmoColchon(
    val meses: Int,
    val llegada: LocalDate,
    val promedio: Long,
)

internal data class HistoriaAhorros(
    val esteMes: Long?,
    val mesesSeguidos: Int?,
    val ritmo: RitmoColchon?,
    val aportes: List<AporteMes>,
)

internal fun claveDe(hito: ClaveHito): String = "${hito.metaId}:${hito.porcentaje}"

/**
 * La primera vez que la app ve los hitos, los anota como ya vistos y no festeja:
 * cruzarlos quedó en el pasado. Después, cada hito nuevo se anuncia una sola vez,
 * el de mayor porcentaje primero.
 */
internal fun decidirFestejo(memoria: MemoriaHitos, alcanzados: List<ClaveHito>): DecisionFestejo {
    if (!memoria.inicializada) {
        return DecisionFestejo(
            mostrar = null,
            memoria = MemoriaHitos(
                vistos = alcanzados.map(::claveDe).toSet(),
                inicializada = true,
            ),
        )
    }
    val nuevo = alcanzados.filter { claveDe(it) !in memoria.vistos }
    val elegido = nuevo.maxWithOrNull(
        compareBy<ClaveHito> { it.porcentaje }.thenBy { -alcanzados.indexOf(it) },
    ) ?: return DecisionFestejo(mostrar = null, memoria = memoria)
    return DecisionFestejo(
        mostrar = elegido,
        memoria = memoria.copy(vistos = memoria.vistos + claveDe(elegido)),
    )
}

internal fun chipsHito(fraccion: Float?): List<ChipHito> {
    if (fraccion == null) return emptyList()
    val alto = HITOS.filter { fraccion + 0.0001f >= it / 100f }.maxOrNull()
    return HITOS.map { hito ->
        ChipHito(
            porcentaje = hito,
            listo = alto != null && hito <= alto,
            palabraListo = hito == alto,
        )
    }
}

internal fun hitosAlcanzados(metaId: String, fraccion: Float?): List<ClaveHito> =
    chipsHito(fraccion).filter { it.listo }.map { ClaveHito(metaId, it.porcentaje) }

/**
 * Aportes del colchón mes a mes. Un ajuste de saldo no es un aporte: corrige
 * el número a mano. Una compra o una asignación mueven plata que ya estaba.
 * Un retiro resta. Sin esos movimientos, la lista queda vacía.
 */
internal fun aportesColchon(movimientos: List<MovimientoAhorro>, meta: Long?): List<AporteMes> {
    val flujos = movimientos.mapNotNull { movimiento ->
        if (!esColchon(movimiento)) return@mapNotNull null
        val firmado = flujoFirmado(movimiento) ?: return@mapNotNull null
        movimiento.fecha to firmado
    }.sortedBy { it.first }
    if (flujos.isEmpty()) return emptyList()
    val porMes = flujos.groupBy { YearMonth.from(it.first) }
    var acumulado = 0.0
    return porMes.keys.sorted().mapNotNull { ym ->
        val antes = acumulado
        val suma = porMes.getValue(ym).sumOf { it.second }
        acumulado += suma
        val neto = pesosEnteros(suma)
        if (neto == 0L) return@mapNotNull null
        AporteMes(ym.year, ym.monthValue, neto, hitoCruzado(antes, acumulado, meta))
    }.asReversed()
}

internal fun historiaDe(
    movimientos: List<MovimientoAhorro>,
    hoy: LocalDate,
    tipoCambio: Double?,
    metaColchon: Long?,
    faltanteColchon: Long?,
): HistoriaAhorros {
    val aportes = aportesColchon(movimientos, metaColchon)
    return HistoriaAhorros(
        esteMes = pesosDelMes(movimientos, hoy, tipoCambio),
        mesesSeguidos = rachaMeses(movimientos, hoy, tipoCambio),
        ritmo = ritmoColchon(aportes, hoy, faltanteColchon),
        aportes = aportes,
    )
}

/**
 * Promedio de los últimos 3 meses calendario del colchón. Hace falta que
 * el primer aporte sea anterior o igual al inicio de esa ventana: si no,
 * no decimos «últimos 3 meses». Con promedio cero o negativo no hay llegada.
 */
internal fun ritmoColchon(aportes: List<AporteMes>, hoy: LocalDate, faltante: Long?): RitmoColchon? {
    if (faltante == null || faltante <= 0L || aportes.isEmpty()) return null
    val fin = YearMonth.from(hoy)
    val inicio = fin.minusMonths(2)
    val primero = aportes.minOf { YearMonth.of(it.anio, it.mes) }
    if (primero > inicio) return null
    val porMes = aportes.associate { YearMonth.of(it.anio, it.mes) to it.neto }
    val suma = (0L..2L).sumOf { porMes[fin.minusMonths(it)] ?: 0L }
    val promedio = suma / 3
    if (promedio <= 0L) return null
    val meses = ((faltante + promedio - 1) / promedio).toInt()
    if (meses !in 1..600) return null
    return RitmoColchon(meses, hoy.plusMonths(meses.toLong()), promedio)
}

private fun hitoCruzado(antes: Double, despues: Double, meta: Long?): Int? {
    if (meta == null || meta <= 0L) return null
    val previos = HITOS.filter { antes / meta >= it / 100.0 }.toSet()
    return HITOS.filter { despues / meta >= it / 100.0 && it !in previos }.maxOrNull()
}

private fun pesosDelMes(movimientos: List<MovimientoAhorro>, hoy: LocalDate, tipoCambio: Double?): Long? {
    val nets = netsPorMes(movimientos, tipoCambio) ?: return null
    val pesos = nets[YearMonth.from(hoy)] ?: return null
    return pesos.takeIf { it > 0L }
}

private fun rachaMeses(movimientos: List<MovimientoAhorro>, hoy: LocalDate, tipoCambio: Double?): Int? {
    val nets = netsPorMes(movimientos, tipoCambio) ?: return null
    var cursor = YearMonth.from(hoy)
    var n = 0
    while ((nets[cursor] ?: 0L) > 0L) {
        n += 1
        cursor = cursor.minusMonths(1)
        if (n > 600) break
    }
    return n.takeIf { it > 0 }
}

/**
 * Neto de plata nueva por mes, en pesos. Un dólar se pasa con el tipo de
 * cambio de hoy. Si falta el cambio y hay dólares, no inventamos el peso.
 */
private fun netsPorMes(movimientos: List<MovimientoAhorro>, tipoCambio: Double?): Map<YearMonth, Long>? {
    val acumulado = HashMap<YearMonth, Double>()
    for (movimiento in movimientos) {
        val firmado = flujoFirmado(movimiento) ?: continue
        val enPesos = aPesos(movimiento, firmado, tipoCambio) ?: return null
        val mes = YearMonth.from(movimiento.fecha)
        acumulado[mes] = (acumulado[mes] ?: 0.0) + enPesos
    }
    return acumulado.mapValues { pesosEnteros(it.value) }
}

private fun aPesos(movimiento: MovimientoAhorro, firmado: Double, tipoCambio: Double?): Double? {
    if (esPesos(movimiento)) return firmado
    val cambio = tipoCambio?.takeIf { it.isFinite() && it > 0.0 } ?: return null
    return firmado * cambio
}

private fun flujoFirmado(movimiento: MovimientoAhorro): Double? {
    if (!movimiento.monto.isFinite()) return null
    if (esAjuste(movimiento.tipo) || esMovimientoInterno(movimiento.tipo)) return null
    return if (esRetiro(movimiento.tipo)) -kotlin.math.abs(movimiento.monto) else movimiento.monto
}

private fun esColchon(movimiento: MovimientoAhorro): Boolean {
    val bolsillo = normalizar(movimiento.bolsillo)
    val objetivo = normalizar(movimiento.objetivo.orEmpty())
    return bolsillo == "ars" || objetivo == "colchon"
}

private fun esPesos(movimiento: MovimientoAhorro): Boolean {
    val unidad = normalizar(movimiento.unidad.orEmpty())
    return esColchon(movimiento) || unidad == "ars"
}

private fun esAjuste(tipo: String): Boolean = "ajuste" in normalizar(tipo)

private fun esRetiro(tipo: String): Boolean = normalizar(tipo).startsWith("retiro")

private fun esMovimientoInterno(tipo: String): Boolean {
    val texto = normalizar(tipo)
    return "compra" in texto || "asignacion" in texto || texto == "uso" || texto.startsWith("uso ")
}
