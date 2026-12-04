package com.gacorvalan.ratti.ui.tarjeta

import kotlin.math.abs

/**
 * Dónde está la pestaña Tarjetas.
 * [tarjetaId] nulo significa la Visa (o la primera, si no hay Visa).
 * La pestaña no se ata a la tarjeta: deslizar cambia el id y deja [pestana].
 */
internal data class EstadoTarjetas(
    val tarjetaId: String?,
    val pestana: PestanaTarjeta,
)

internal enum class PestanaTarjeta { Resumen, Consumos, Cuotas }

internal data class TarjetaNav(
    val id: String,
    val marca: String,
)

/** Entrar desde la tab bar. Siempre Visa y Resumen. No recuerda la última. */
internal fun entradaDesdeTabBar(): EstadoTarjetas =
    EstadoTarjetas(tarjetaId = null, pestana = PestanaTarjeta.Resumen)

/** Tocar una tarjeta en Inicio. Abre esa tarjeta, en Resumen. */
internal fun entradaDesdeInicio(tarjetaId: String): EstadoTarjetas =
    EstadoTarjetas(tarjetaId = tarjetaId, pestana = PestanaTarjeta.Resumen)

/** Deslizar el hero. La pestaña de abajo se queda. */
internal fun alCambiarTarjeta(estado: EstadoTarjetas, tarjetaId: String): EstadoTarjetas =
    estado.copy(tarjetaId = tarjetaId)

/**
 * Índice de la tarjeta visible, o null si no hay que mostrar hero
 * (no hay tarjetas, o el id pedido no está).
 */
internal fun indiceVisible(tarjetas: List<TarjetaNav>, elegidaId: String?): Int? {
    if (tarjetas.isEmpty()) return null
    if (elegidaId != null) {
        val indice = tarjetas.indexOfFirst { it.id == elegidaId }
        return indice.takeIf { it >= 0 }
    }
    val visa = tarjetas.indexOfFirst { it.marca.equals("Visa", ignoreCase = true) }
    return if (visa >= 0) visa else 0
}

internal enum class SeccionPrincipal { Inicio, Tarjetas, Ahorros, Historial }

/** Atrás del sistema. Desde Tarjetas vuelve a Inicio. Las otras pestañas no se mueven. */
internal fun seccionTrasAtras(seccion: SeccionPrincipal): SeccionPrincipal? =
    if (seccion == SeccionPrincipal.Tarjetas) SeccionPrincipal.Inicio else null

/** Ancho del punto, en dp. Activo 20, inactivo 8, y 14 a mitad de camino. */
internal fun anchoPunto(distanciaPaginas: Float): Float {
    val peso = (1f - abs(distanciaPaginas)).coerceIn(0f, 1f)
    return 8f + 12f * peso
}

/** Opacidad del punto. Activo 1, inactivo 0,3. A mitad de camino, 0,65. */
internal fun opacidadPunto(distanciaPaginas: Float): Float {
    val peso = (1f - abs(distanciaPaginas)).coerceIn(0f, 1f)
    return 0.3f + 0.7f * peso
}
