package com.gacorvalan.ratti.ui.tarjeta

import kotlin.math.abs

/**
 * Dónde está la pestaña Tarjetas.
 * [tarjetaId] nulo significa la primera tarjeta, en el orden de la planilla.
 * La pestaña no se ata a la tarjeta: deslizar cambia el id y deja [pestana].
 */
internal data class EstadoTarjetas(
    val tarjetaId: String?,
    val pestana: PestanaTarjeta,
)

internal enum class PestanaTarjeta { Resumen, Consumos, Cuotas }

internal data class TarjetaNav(
    val id: String,
)

/** Entrar desde la tab bar. Siempre la primera tarjeta y Resumen. No recuerda la última. */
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
    return 0
}

internal enum class SeccionPrincipal { Inicio, Tarjetas, Ahorros, Historial }

/** Atrás del sistema. Desde Tarjetas vuelve a Inicio. Las otras pestañas no se mueven. */
internal fun seccionTrasAtras(seccion: SeccionPrincipal): SeccionPrincipal? =
    if (seccion == SeccionPrincipal.Tarjetas) SeccionPrincipal.Inicio else null

/**
 * Ancho del punto, en dp. Con dos o más: activo 20, inactivo 8, y 14 a mitad de camino.
 * Con una sola tarjeta es un círculo de 8 (Figma 792:113), no la pastilla de 20.
 */
internal fun anchoPunto(distanciaPaginas: Float, cantidad: Int): Float {
    if (cantidad < 2) return 8f
    val peso = (1f - abs(distanciaPaginas)).coerceIn(0f, 1f)
    return 8f + 12f * peso
}

/**
 * Opacidad del punto. Activo 1, inactivo 0,3.
 * A mitad del desliz el que se va queda en 0,65 y el que entra en 0,50 (Figma 746:1710).
 * [haciaAdelante] es el sentido del dedo: el punto que entra es el que está de ese lado.
 * Entre las tres paradas de Figma (0,3 quieto, 0,5 a mitad, 1 al llegar) la opacidad del que entra es lineal.
 */
internal fun opacidadPunto(distanciaPaginas: Float, haciaAdelante: Boolean): Float {
    val peso = (1f - abs(distanciaPaginas)).coerceIn(0f, 1f)
    val seVa = 0.3f + 0.7f * peso
    val entra = distanciaPaginas != 0f &&
        if (haciaAdelante) distanciaPaginas > 0f else distanciaPaginas < 0f
    if (!entra) return seVa
    return if (peso <= 0.5f) 0.3f + 0.4f * peso else peso
}
