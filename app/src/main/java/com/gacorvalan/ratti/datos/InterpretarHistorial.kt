package com.gacorvalan.ratti.datos

import com.gacorvalan.ratti.datos.modelo.AhorroDelMes
import com.gacorvalan.ratti.datos.modelo.GastoCategoria
import com.gacorvalan.ratti.datos.modelo.MesHistorial

internal val CATEGORIAS = listOf(
    "Fijos",
    "Suscripciones",
    "Super",
    "Comida fuera",
    "Ocio",
    "Transporte",
    "Mascotas",
    "Casa/hogar",
    "Salud",
    "Extraordinario",
    "Otros",
)

private val COLUMNAS_HISTORIAL = mapOf(
    "ciclo" to 0,
    "inicio" to 1,
    "cierre" to 2,
    "estado" to 3,
    "tope" to 4,
    "gasto bruto" to 7,
    "gasto neto" to 9,
) + CATEGORIAS.mapIndexed { indice, nombre -> normalizar(nombre) to (14 + indice) }

internal fun interpretarHistorial(
    historial: Grilla,
    categoriasResumen: Grilla,
    codigoActual: String,
): List<MesHistorial> {
    val tabla = historial.tabla("ciclo", "tope", "gasto neto")
        ?: Tabla(COLUMNAS_HISTORIAL, historial.filas.drop(4))
    val colCiclo = tabla.columna("ciclo")
    val colInicio = tabla.columna("inicio")
    val colCierre = tabla.columna("cierre")
    val colEstado = tabla.columna("estado")
    val colTope = tabla.columna("tope")
    val colNeto = tabla.columna("gasto neto")
    val colBruto = tabla.columna("gasto bruto")
    val columnasCategoria = CATEGORIAS.associateWith { tabla.columna(normalizar(it)) }
    val respaldo = categoriasDelResumen(categoriasResumen)
    return tabla.filasDatos.mapNotNull { fila ->
        val codigo = codigoCiclo(tabla.texto(fila, colCiclo).orEmpty()) ?: return@mapNotNull null
        val categorias = columnasCategoria.map { (nombre, columna) ->
            nombre to tabla.numero(fila, columna)
        }
        val sinDesglose = categorias.all { it.second == null }
        val montos = if (sinDesglose && codigo == codigoActual && respaldo.isNotEmpty()) {
            respaldo
        } else {
            categorias.map { (nombre, monto) -> GastoCategoria(nombre, monto ?: 0.0) }
        }
        val neto = tabla.numero(fila, colNeto)
        val bruto = tabla.numero(fila, colBruto)
        val (otrosArs, otrosUsdc) = otrosDebitos(tabla, fila)
        MesHistorial(
            codigo = codigo,
            nombreMes = nombreDeCodigo(codigo),
            cierre = tabla.fecha(fila, colCierre),
            estado = tabla.texto(fila, colEstado).orEmpty(),
            gasto = neto ?: bruto ?: 0.0,
            tope = tabla.numero(fila, colTope) ?: 0.0,
            categorias = montos,
            inicio = tabla.fecha(fila, colInicio),
            ahorro = AhorroDelMes(
                sueldoArs = tabla.numero(fila, tabla.columna("sueldo ars")),
                sueldoUsdc = tabla.numero(fila, tabla.columna("sueldo usdc")),
                alquiler = tabla.numero(fila, tabla.columna("alquiler parte")),
                tarjetas = tabla.numero(fila, tabla.columna("tarjetas pagadas (ciclo anterior)")),
                imprevistos = tabla.numero(fila, tabla.columna("imprevistos de ahorros")),
                ahorroArs = tabla.numero(fila, tabla.columna("ahorro del mes ars")),
                ahorroUsdc = tabla.numero(fila, tabla.columna("ahorro del mes usdc")),
                otrosArs = otrosArs,
                otrosUsdc = otrosUsdc,
            ),
        )
    }.sortedBy { it.codigo }
}

/**
 * «Otros débitos del mes (extra)» es una sola columna.
 * Un número es pesos. Si el texto trae USDC, se parten las dos monedas.
 */
private fun otrosDebitos(tabla: Tabla, fila: List<ValorCrudo?>): Pair<Double?, Double?> {
    val columna = tabla.columna("otros debitos del mes (extra)") ?: return null to null
    val valor = fila.getOrNull(columna)
    val texto = textoPlano(valor)
    if (texto != null && "usdc" in normalizar(texto)) {
        val partes = texto.split('+', '＋')
        val pesos = partes.getOrNull(0)?.let(::numeroSinMoneda)
        val dolares = partes.drop(1).firstOrNull()?.let(::numeroSinMoneda)
            ?: if (partes.size == 1) numeroSinMoneda(texto) else null
        return if (partes.size >= 2) pesos to dolares else null to dolares
    }
    return numeroDe(valor) to null
}

/** El parser compartido deja la C de USDC. Acá se saca la palabra antes de leer el número. */
private fun numeroSinMoneda(texto: String): Double? =
    parsearNumeroArgentino(texto.replace(Regex("(?i)usdc"), ""))

private fun categoriasDelResumen(grilla: Grilla): List<GastoCategoria> {
    val tabla = grilla.tabla("categoria", "total") ?: return emptyList()
    val colCategoria = tabla.columna("categoria")
    val colTotal = tabla.columna("total")
    val conocidas = CATEGORIAS.associateBy { normalizar(it) }
    val porNombre = LinkedHashMap<String, Double>()
    for (fila in tabla.filasDatos) {
        val nombre = tabla.texto(fila, colCategoria) ?: continue
        val canonico = conocidas[normalizar(nombre)] ?: continue
        val total = tabla.numero(fila, colTotal) ?: continue
        porNombre.putIfAbsent(canonico, total)
    }
    if (porNombre.isEmpty()) return emptyList()
    return CATEGORIAS.map { nombre -> GastoCategoria(nombre, porNombre[nombre] ?: 0.0) }
}
