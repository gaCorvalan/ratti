package com.gacorvalan.ratti.verify

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.gacorvalan.ratti.ui.ahorros.AhorrosScreen
import com.gacorvalan.ratti.ui.ahorros.ejemploConTipoDeCambio
import com.gacorvalan.ratti.ui.historial.DatosHistorial
import com.gacorvalan.ratti.ui.historial.DetalleCiclo
import com.gacorvalan.ratti.ui.historial.ElegirComparacionCaptura
import com.gacorvalan.ratti.ui.historial.ElegirMesCaptura
import com.gacorvalan.ratti.ui.historial.HistorialContenido
import com.gacorvalan.ratti.ui.inicio.ContenidoInicio
import com.gacorvalan.ratti.ui.inicio.DatosEjemplo
import com.gacorvalan.ratti.ui.sobra.sobraEjemploPreview
import com.gacorvalan.ratti.ui.tarjeta.OrdenResumen
import com.gacorvalan.ratti.ui.tarjeta.PestanaTarjeta
import com.gacorvalan.ratti.ui.tarjeta.TipoItem
import com.gacorvalan.ratti.ui.tarjeta.VistaPreview
import com.gacorvalan.ratti.ui.tarjeta.ejemploVisa
import com.gacorvalan.ratti.ui.theme.RattiTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w390dp-h844dp-mdpi")
class CapturasPantallasTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun inicio() {
        capturar("inicio") {
            ContenidoInicio(
                estado = DatosEjemplo.inicio,
                modifier = Modifier.fillMaxSize(),
                onTarjeta = {},
                onVerTodos = {},
                onSobraSueldo = {},
                onSalir = {},
                aviso = null,
                sobraSueldo = sobraEjemploPreview(),
            )
        }
    }

    @Test
    fun tarjeta() {
        capturar("tarjeta") {
            VistaPreview(ejemploVisa, PestanaTarjeta.Resumen)
        }
    }

    @Test
    fun tarjetaTipoAbierta() {
        capturar("tarjeta-tipo-abierto") {
            VistaPreview(ejemploVisa, PestanaTarjeta.Resumen, OrdenResumen.Tipo)
        }
    }

    @Test
    fun tarjetaTipoPlegada() {
        capturar("tarjeta-tipo-plegado") {
            VistaPreview(
                ejemploVisa,
                PestanaTarjeta.Resumen,
                OrdenResumen.Tipo,
                setOf(TipoItem.Fijo, TipoItem.Suscripcion),
            )
        }
    }

    @Test
    fun ahorros() {
        capturar("ahorros") {
            AhorrosScreen(
                resumen = ejemploConTipoDeCambio(),
                onColchon = {},
                onCasa = {},
                onDolares = {},
            )
        }
    }

    @Test
    fun historial() {
        capturar("historial") {
            HistorialContenido(ciclos = DatosHistorial.ciclos)
        }
    }

    @Test
    fun historialDetalle() {
        capturar("historial-detalle") {
            HistorialContenido(ciclos = DatosHistorial.ciclos, mesInicial = "noviembre")
        }
    }

    @Test
    fun historialComparar() {
        capturar("historial-comparar") {
            HistorialContenido(
                ciclos = DatosHistorial.ciclos,
                mesInicial = "noviembre",
                compararInicial = "octubre",
            )
        }
    }

    @Test
    fun historialNegativo() {
        capturar("historial-negativo") {
            DetalleCiclo(
                ciclo = DatosHistorial.ciclos.first { it.id == "septiembre" },
                onVolver = {},
                puedeComparar = true,
            )
        }
    }

    @Test
    fun historialElegirMes() {
        capturar("historial-elegir-mes") {
            ElegirMesCaptura(DatosHistorial.ciclos, "noviembre")
        }
    }

    @Test
    fun historialElegirComparar() {
        val ciclos = DatosHistorial.ciclos
        capturar("historial-elegir-comparar") {
            ElegirComparacionCaptura(
                ciclos = ciclos,
                referencia = ciclos.first { it.id == "noviembre" },
                elegidoId = "octubre",
            )
        }
    }

    @Test
    fun inicioSinAhorro() {
        capturar("inicio-sin-ahorro") {
            ContenidoInicio(
                estado = DatosEjemplo.inicio,
                modifier = Modifier.fillMaxSize(),
                onTarjeta = {},
                onVerTodos = {},
                onSobraSueldo = {},
                onSalir = {},
                aviso = null,
                sobraSueldo = sobraEjemploPreview().copy(ahorroDelMesArs = null),
            )
        }
    }

    private fun capturar(nombre: String, contenido: @Composable () -> Unit) {
        compose.setContent {
            RattiTheme {
                contenido()
            }
        }
        compose.waitForIdle()
        val dir = File(System.getProperty("ratti.capturas.dir") ?: "verify-output")
        dir.mkdirs()
        val archivo = File(dir, "$nombre.png")
        compose.onRoot().captureRoboImage(archivo.absolutePath)
        val bitmap = BitmapFactory.decodeFile(archivo.absolutePath)
        check(bitmap != null) { "No pude leer ${archivo.absolutePath}" }
        assertEquals(390, bitmap.width)
        assertEquals(844, bitmap.height)
    }
}
