package com.gacorvalan.ratti.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gacorvalan.ratti.BuildConfig
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

/** Ver planillas, sin poder editarlas. */
internal const val PLANILLAS_SOLO_LECTURA =
    "https://www.googleapis.com/auth/spreadsheets.readonly"

private val Context.sesionGoogleDataStore by preferencesDataStore(name = "sesion_google")
private val EMAIL_SESION = stringPreferencesKey("email")
private val NOMBRE_PILA_SESION = stringPreferencesKey("nombre_pila")

internal data class SesionGoogle(
    val email: String?,
    val nombrePila: String?,
    val aviso: AvisoLogin,
    val ocupado: Boolean,
    val inicializando: Boolean,
    val restaurando: Boolean,
    val entrar: () -> Unit,
    val salir: () -> Unit,
    val requiereReingreso: () -> Unit,
)

@Composable
internal fun rememberSesionGoogle(): SesionGoogle {
    val context = LocalContext.current
    val contextApp = remember(context) { context.applicationContext }
    val alcance = rememberCoroutineScope()
    var email by remember { mutableStateOf<String?>(null) }
    var nombrePila by remember { mutableStateOf<String?>(null) }
    var aviso by rememberSaveable(stateSaver = AvisoLoginSaver) {
        mutableStateOf(AvisoLogin.Ninguno)
    }
    var restaurando by remember { mutableStateOf(false) }
    var mailPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var nombrePendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var inicializando by remember { mutableStateOf(true) }
    val enCurso = remember { AtomicBoolean(false) }

    LaunchedEffect(contextApp) {
        try {
            val cuenta = contextApp.cuentaSesionGuardada() ?: return@LaunchedEffect
            restaurando = true
            val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
            if (clientId.isBlank()) {
                aviso = AvisoLogin.Error
                return@LaunchedEffect
            }
            val actividad = context.buscarActividad()
            if (actividad == null) {
                aviso = AvisoLogin.Error
                return@LaunchedEffect
            }
            when (autorizarEnSilencio(actividad)) {
                RestauracionPlanillas.Autorizada,
                RestauracionPlanillas.SinConexion -> {
                    email = cuenta.email
                    nombrePila = cuenta.nombrePila
                    aviso = AvisoLogin.Ninguno
                }
                RestauracionPlanillas.RequierePermiso -> {
                    contextApp.borrarEmailSesion()
                    aviso = AvisoLogin.SinPermiso
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            aviso = AvisoLogin.Error
        } finally {
            restaurando = false
            inicializando = false
        }
    }

    val permiso = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { resultado ->
        enCurso.set(false)
        val mail = mailPendiente
        val nombre = nombrePendiente
        mailPendiente = null
        nombrePendiente = null
        when (val lectura = leerResultadoPermiso(context, resultado)) {
            PermisoPlanillas.Concedido -> {
                if (mail.isNullOrBlank()) {
                    ocupado = false
                    email = null
                    nombrePila = null
                    aviso = avisoDe(FalloSesion.SinPermiso)
                } else {
                    alcance.launch {
                        try {
                            contextApp.guardarCuentaSesion(mail, nombre)
                            email = mail
                            nombrePila = nombre
                            aviso = AvisoLogin.Ninguno
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            email = null
                            nombrePila = null
                            aviso = avisoDe(FalloSesion.Otro)
                        } finally {
                            ocupado = false
                        }
                    }
                }
            }
            is PermisoPlanillas.Fallo -> {
                ocupado = false
                email = null
                nombrePila = null
                aviso = avisoDe(lectura.fallo)
            }
        }
    }

    return SesionGoogle(
        email = email,
        nombrePila = nombrePila,
        aviso = aviso,
        ocupado = ocupado,
        inicializando = inicializando,
        restaurando = restaurando,
        entrar = entrar@{
            if (inicializando || ocupado || !enCurso.compareAndSet(false, true)) return@entrar
            email = null
            nombrePila = null
            aviso = AvisoLogin.Ninguno
            ocupado = true
            val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
            if (clientId.isBlank()) {
                enCurso.set(false)
                ocupado = false
                aviso = avisoDe(FalloSesion.Otro)
                return@entrar
            }
            val actividad = context.buscarActividad()
            if (actividad == null) {
                enCurso.set(false)
                ocupado = false
                aviso = avisoDe(FalloSesion.Otro)
                return@entrar
            }
            alcance.launch {
                val cuenta = try {
                    entrarConGoogle(actividad, clientId)
                } catch (e: CancellationException) {
                    enCurso.set(false)
                    throw e
                } catch (e: Exception) {
                    enCurso.set(false)
                    ocupado = false
                    email = null
                    nombrePila = null
                    aviso = avisoDe(falloInicio(e))
                    return@launch
                }
                mailPendiente = cuenta.email
                nombrePendiente = cuenta.nombrePila
                try {
                    val autorizacion = Identity.getAuthorizationClient(actividad)
                        .authorize(solicitudPlanillas())
                        .awaitEnActividad(actividad)
                    when {
                        autorizacion.hasResolution() -> {
                            val pendiente = autorizacion.pendingIntent
                            if (pendiente == null) {
                                enCurso.set(false)
                                mailPendiente = null
                                nombrePendiente = null
                                ocupado = false
                                email = null
                                nombrePila = null
                                aviso = avisoDe(FalloSesion.Otro)
                            } else {
                                try {
                                    permiso.launch(
                                        IntentSenderRequest.Builder(pendiente.intentSender).build(),
                                    )
                                } catch (_: Exception) {
                                    enCurso.set(false)
                                    mailPendiente = null
                                    nombrePendiente = null
                                    ocupado = false
                                    email = null
                                    nombrePila = null
                                    aviso = avisoDe(FalloSesion.Otro)
                                }
                            }
                        }
                        autorizacion.puedeLeerPlanillas() -> {
                            enCurso.set(false)
                            mailPendiente = null
                            nombrePendiente = null
                            try {
                                contextApp.guardarCuentaSesion(cuenta.email, cuenta.nombrePila)
                                ocupado = false
                                email = cuenta.email
                                nombrePila = cuenta.nombrePila
                                aviso = AvisoLogin.Ninguno
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                ocupado = false
                                email = null
                                nombrePila = null
                                aviso = avisoDe(FalloSesion.Otro)
                            }
                        }
                        else -> {
                            enCurso.set(false)
                            mailPendiente = null
                            nombrePendiente = null
                            ocupado = false
                            email = null
                            nombrePila = null
                            aviso = avisoDe(FalloSesion.SinPermiso)
                        }
                    }
                } catch (e: CancellationException) {
                    enCurso.set(false)
                    throw e
                } catch (e: Exception) {
                    enCurso.set(false)
                    mailPendiente = null
                    nombrePendiente = null
                    ocupado = false
                    email = null
                    nombrePila = null
                    aviso = avisoDe(falloPermiso(e))
                }
            }
        },
        salir = {
            alcance.launch {
                var falloPersistencia = false
                try {
                    contextApp.borrarEmailSesion()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    falloPersistencia = true
                }
                cerrarSesionGoogle(contextApp)
                enCurso.set(false)
                mailPendiente = null
                nombrePendiente = null
                ocupado = false
                email = null
                nombrePila = null
                aviso = if (falloPersistencia) AvisoLogin.Error else AvisoLogin.SesionCerrada
            }
        },
        requiereReingreso = {
            alcance.launch {
                var falloPersistencia = false
                try {
                    contextApp.borrarEmailSesion()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    falloPersistencia = true
                }
                enCurso.set(false)
                mailPendiente = null
                nombrePendiente = null
                ocupado = false
                email = null
                nombrePila = null
                aviso = if (falloPersistencia) AvisoLogin.Error else AvisoLogin.SinPermiso
            }
        },
    )
}

private data class CuentaSesionPersistida(
    val email: String,
    val nombrePila: String?,
)

private suspend fun Context.cuentaSesionGuardada(): CuentaSesionPersistida? {
    val preferencias = sesionGoogleDataStore.data.first()
    val email = preferencias[EMAIL_SESION]
        ?.trim()
        ?.takeIf(String::isNotEmpty)
        ?: return null
    return CuentaSesionPersistida(
        email = email,
        nombrePila = preferencias[NOMBRE_PILA_SESION]?.trim()?.takeIf(String::isNotEmpty),
    )
}

private suspend fun Context.guardarCuentaSesion(email: String, nombrePila: String?) {
    sesionGoogleDataStore.edit { preferencias ->
        preferencias[EMAIL_SESION] = email
        nombrePila
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.let { preferencias[NOMBRE_PILA_SESION] = it }
            ?: preferencias.remove(NOMBRE_PILA_SESION)
    }
}

private suspend fun Context.borrarEmailSesion() {
    sesionGoogleDataStore.edit { preferencias ->
        preferencias.remove(EMAIL_SESION)
        preferencias.remove(NOMBRE_PILA_SESION)
    }
}

private sealed interface RestauracionPlanillas {
    data object Autorizada : RestauracionPlanillas
    data object SinConexion : RestauracionPlanillas
    data object RequierePermiso : RestauracionPlanillas
}

private suspend fun autorizarEnSilencio(actividad: Activity): RestauracionPlanillas {
    return try {
        val autorizacion = Identity.getAuthorizationClient(actividad)
            .authorize(solicitudPlanillas())
            .awaitEnActividad(actividad)
        if (!autorizacion.hasResolution() && autorizacion.puedeLeerPlanillas()) {
            RestauracionPlanillas.Autorizada
        } else {
            RestauracionPlanillas.RequierePermiso
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (e.codigoApi() == CODIGO_RED) {
            RestauracionPlanillas.SinConexion
        } else {
            RestauracionPlanillas.RequierePermiso
        }
    }
}

private data class CuentaGoogle(
    val email: String,
    val nombrePila: String?,
)

private suspend fun entrarConGoogle(context: Context, webClientId: String): CuentaGoogle {
    val opcion = GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build()
    val pedido = GetCredentialRequest.Builder()
        .addCredentialOption(opcion)
        .build()
    val resultado = CredentialManager.create(context).getCredential(
        context = context,
        request = pedido,
    )
    val credencial = resultado.credential
    if (credencial !is CustomCredential ||
        credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        throw GoogleSignInException()
    }
    val google = try {
        GoogleIdTokenCredential.createFrom(credencial.data)
    } catch (_: GoogleIdTokenParsingException) {
        throw GoogleSignInException()
    }
    val email = google.email?.trim()?.takeIf { it.isNotEmpty() }
        ?: throw GoogleSignInException()
    return CuentaGoogle(
        email = email,
        nombrePila = nombrePilaGoogle(google.givenName, google.displayName),
    )
}

internal fun nombrePilaGoogle(givenName: String?, displayName: String?): String? {
    val nombre = givenName
        ?.trim()
        ?.takeIf(String::isNotEmpty)
        ?: displayName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.firstOrNull()
            ?.takeIf(String::isNotEmpty)
    return nombre?.split(Regex("\\s+"))?.firstOrNull()?.takeIf(String::isNotEmpty)
}

private suspend fun cerrarSesionGoogle(context: Context) {
    try {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
    }
}

private fun solicitudPlanillas(): AuthorizationRequest =
    AuthorizationRequest.builder()
        .setRequestedScopes(listOf(Scope(PLANILLAS_SOLO_LECTURA)))
        .build()

private sealed interface PermisoPlanillas {
    data object Concedido : PermisoPlanillas
    data class Fallo(val fallo: FalloSesion) : PermisoPlanillas
}

private fun leerResultadoPermiso(context: Context, resultado: ActivityResult): PermisoPlanillas {
    val data = resultado.data
    if (resultado.resultCode != Activity.RESULT_OK || data == null) {
        return PermisoPlanillas.Fallo(FalloSesion.Cancelado)
    }
    return try {
        val autorizacion = Identity.getAuthorizationClient(context)
            .getAuthorizationResultFromIntent(data)
        if (autorizacion.puedeLeerPlanillas()) {
            PermisoPlanillas.Concedido
        } else {
            PermisoPlanillas.Fallo(FalloSesion.SinPermiso)
        }
    } catch (e: ApiException) {
        PermisoPlanillas.Fallo(falloPermiso(e))
    }
}

private fun AuthorizationResult.puedeLeerPlanillas(): Boolean {
    return puedeLeerPlanillas(accessToken, grantedScopes)
}

internal fun puedeLeerPlanillas(
    accessToken: String?,
    grantedScopes: Iterable<String>,
): Boolean {
    if (accessToken.isNullOrBlank()) return false
    val alcances = grantedScopes.toList()
    if (alcances.isEmpty()) return true
    return alcances.any { it == PLANILLAS_SOLO_LECTURA }
}

/**
 * Token vigente para leer planillas. No abre la pantalla de Google: si hay que
 * aceptar el permiso otra vez, falla y la UI pide entrar de nuevo.
 */
internal suspend fun tokenParaLeerPlanillas(context: Context): String {
    val actividad = context.buscarActividad()
        ?: throw TokenPlanillasException(hayQueAceptar = true)
    try {
        val autorizacion = Identity.getAuthorizationClient(actividad)
            .authorize(solicitudPlanillas())
            .awaitEnActividad(actividad)
        val token = autorizacion.accessToken?.takeIf { it.isNotBlank() }
        if (autorizacion.hasResolution() || token == null || !autorizacion.puedeLeerPlanillas()) {
            throw TokenPlanillasException(hayQueAceptar = true)
        }
        return token
    } catch (e: CancellationException) {
        throw e
    } catch (e: TokenPlanillasException) {
        throw e
    } catch (e: Exception) {
        if (e.codigoApi() == CODIGO_RED) throw TokenPlanillasException(sinConexion = true)
        throw TokenPlanillasException(hayQueAceptar = true)
    }
}

internal class TokenPlanillasException(
    val sinConexion: Boolean = false,
    val hayQueAceptar: Boolean = false,
) : Exception()

private fun falloInicio(error: Throwable): FalloSesion {
    return when (error) {
        is GetCredentialCancellationException -> FalloSesion.Cancelado
        is GetCredentialException -> when (error.codigoApi()) {
            CODIGO_RED -> FalloSesion.Red
            CODIGO_CANCELADO, CODIGO_CANCELADO_SESION -> FalloSesion.Cancelado
            else -> FalloSesion.Otro
        }
        else -> when (error.codigoApi()) {
            CODIGO_RED -> FalloSesion.Red
            CODIGO_CANCELADO, CODIGO_CANCELADO_SESION -> FalloSesion.Cancelado
            else -> FalloSesion.Otro
        }
    }
}

private fun falloPermiso(error: Throwable): FalloSesion = when (error.codigoApi()) {
    CODIGO_RED -> FalloSesion.Red
    CODIGO_CANCELADO, CODIGO_CANCELADO_SESION -> FalloSesion.Cancelado
    else -> FalloSesion.Otro
}

private fun Throwable.codigoApi(): Int? {
    var actual: Throwable? = this
    while (actual != null) {
        if (actual is ApiException) return actual.statusCode
        actual = actual.cause
    }
    return null
}

private fun Context.buscarActividad(): Activity? {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is Activity) return actual
        actual = actual.baseContext
    }
    return null
}

private suspend fun <T> Task<T>.awaitEnActividad(actividad: Activity): T =
    suspendCancellableCoroutine { continuacion ->
        addOnCompleteListener(actividad) { tarea ->
            if (!continuacion.isActive) return@addOnCompleteListener
            val fallo = tarea.exception
            when {
                tarea.isSuccessful -> continuacion.resume(tarea.result)
                fallo != null -> continuacion.resumeWithException(fallo)
                else -> continuacion.cancel()
            }
        }
    }

private class GoogleSignInException : Exception()

private val AvisoLoginSaver = Saver<AvisoLogin, String>(
    save = { it.name },
    restore = { AvisoLogin.valueOf(it) },
)

private const val CODIGO_RED = 7
private const val CODIGO_CANCELADO = 16
private const val CODIGO_CANCELADO_SESION = 12501
