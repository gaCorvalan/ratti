package com.gacorvalan.ratti.auth

internal enum class AvisoLogin {
    Ninguno,
    Error,
    SinConexion,
    Cancelado,
    SinPermiso,
    SesionCerrada,
}

internal enum class FalloSesion {
    Red,
    Cancelado,
    SinPermiso,
    Otro,
}

internal fun avisoDe(fallo: FalloSesion): AvisoLogin = when (fallo) {
    FalloSesion.Red -> AvisoLogin.SinConexion
    FalloSesion.Cancelado -> AvisoLogin.Cancelado
    FalloSesion.SinPermiso -> AvisoLogin.SinPermiso
    FalloSesion.Otro -> AvisoLogin.Error
}

internal enum class AccionLogin {
    Google,
    Entrando,
    Reintentar,
}

internal enum class PieLogin {
    Permiso,
    SigueFallando,
}

internal data class PantallaAcceso(
    val aviso: AvisoLogin,
    val accion: AccionLogin,
    val pie: PieLogin,
)

internal fun pantallaAcceso(aviso: AvisoLogin, entrando: Boolean): PantallaAcceso {
    if (entrando) {
        return PantallaAcceso(AvisoLogin.Ninguno, AccionLogin.Entrando, PieLogin.Permiso)
    }
    val accion = when (aviso) {
        AvisoLogin.Error, AvisoLogin.SinConexion -> AccionLogin.Reintentar
        else -> AccionLogin.Google
    }
    val pie = when (aviso) {
        AvisoLogin.Error, AvisoLogin.SinConexion -> PieLogin.SigueFallando
        else -> PieLogin.Permiso
    }
    return PantallaAcceso(aviso, accion, pie)
}
