package com.gacorvalan.ratti.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gacorvalan.ratti.R
import com.gacorvalan.ratti.auth.AccionLogin
import com.gacorvalan.ratti.auth.AvisoLogin
import com.gacorvalan.ratti.auth.PieLogin
import com.gacorvalan.ratti.auth.pantallaAcceso
import com.gacorvalan.ratti.ui.theme.RattiColor
import com.gacorvalan.ratti.ui.theme.RattiRadius
import com.gacorvalan.ratti.ui.theme.RattiSpace
import com.gacorvalan.ratti.ui.theme.RattiTheme
import com.gacorvalan.ratti.ui.theme.RattiType

private val GoogleBorde = Color(0xFF747775)
private val GoogleTexto = Color(0xFF1F1F1F)
private val AvisoShape = RoundedCornerShape(16.dp)
private val GoogleLabel = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.sp,
)

@Composable
internal fun PantallaAcceso(
    aviso: AvisoLogin,
    entrando: Boolean,
    onContinuar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pantalla = pantallaAcceso(aviso, entrando)
    val insetAbajo = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val abajo = maxOf(40.dp, insetAbajo)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RattiColor.Cream)
            .statusBarsPadding()
            .padding(horizontal = RattiSpace.screenMargin)
            .padding(top = 32.dp, bottom = abajo),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo_acceso),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .width(220.dp)
                    .height(86.5.dp),
            )
            TextoAcceso(
                titulo = R.string.acceso_titulo,
                cuerpo = R.string.acceso_subtitulo,
                tituloStyle = RattiType.loginTitle,
                cuerpoStyle = RattiType.loginSubtitle,
            )
        }
        Spacer(Modifier.height(RattiSpace.sectionGap))
        Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap)) {
            AvisoAcceso(pantalla.aviso)
            when (pantalla.accion) {
                AccionLogin.Reintentar -> BotonReintentar(onContinuar)
                AccionLogin.Google -> BotonGoogle(entrando = false, onClick = onContinuar)
                AccionLogin.Entrando -> BotonGoogle(entrando = true, onClick = {})
            }
            Text(
                text = stringResource(
                    when (pantalla.pie) {
                        PieLogin.Permiso -> R.string.acceso_pie_permiso
                        PieLogin.SigueFallando -> R.string.acceso_pie_fallo
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
                style = RattiType.loginFootnote,
                color = RattiColor.Ink60,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TextoAcceso(
    titulo: Int,
    cuerpo: Int,
    tituloStyle: TextStyle,
    cuerpoStyle: TextStyle,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RattiSpace.sectionGap)) {
        Text(
            text = stringResource(titulo),
            style = tituloStyle,
            color = RattiColor.Ink,
        )
        Text(
            text = stringResource(cuerpo),
            style = cuerpoStyle,
            color = RattiColor.Ink80,
        )
    }
}

@Composable
private fun AvisoAcceso(aviso: AvisoLogin) {
    val copia = copiaAviso(aviso)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (aviso != AvisoLogin.Ninguno) {
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                } else {
                    Modifier
                },
            )
            .border(2.dp, RattiColor.Ink, AvisoShape)
            .background(RattiColor.White, AvisoShape)
            .padding(RattiSpace.cardPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Image(
            painter = painterResource(copia.icono),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(copia.titulo),
                style = RattiType.loginAvisoTitle,
                color = RattiColor.Ink,
            )
            Text(
                text = stringResource(copia.cuerpo),
                style = RattiType.loginAvisoBody,
                color = RattiColor.Ink80,
            )
        }
    }
}

private data class CopiaAviso(
    val icono: Int,
    val titulo: Int,
    val cuerpo: Int,
)

private fun copiaAviso(aviso: AvisoLogin): CopiaAviso = when (aviso) {
    AvisoLogin.Error -> CopiaAviso(
        R.drawable.ic_aviso_error,
        R.string.acceso_error_titulo,
        R.string.acceso_error_cuerpo,
    )
    AvisoLogin.SinConexion -> CopiaAviso(
        R.drawable.ic_aviso_red,
        R.string.acceso_red_titulo,
        R.string.acceso_red_cuerpo,
    )
    AvisoLogin.Cancelado -> CopiaAviso(
        R.drawable.ic_aviso_cancelado,
        R.string.acceso_cancelado_titulo,
        R.string.acceso_cancelado_cuerpo,
    )
    AvisoLogin.SinPermiso -> CopiaAviso(
        R.drawable.ic_aviso_permiso,
        R.string.acceso_permiso_titulo,
        R.string.acceso_permiso_cuerpo,
    )
    AvisoLogin.SesionCerrada -> CopiaAviso(
        R.drawable.ic_aviso_salida,
        R.string.acceso_salida_titulo,
        R.string.acceso_salida_cuerpo,
    )
    AvisoLogin.Ninguno -> CopiaAviso(
        R.drawable.ic_aviso_seguridad,
        R.string.acceso_seguridad_titulo,
        R.string.acceso_seguridad_cuerpo,
    )
}

@Composable
private fun BotonGoogle(entrando: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(RattiRadius.full)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(forma)
            .border(1.dp, GoogleBorde, forma)
            .background(RattiColor.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !entrando,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_google_g),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = stringResource(if (entrando) R.string.entrando else R.string.continuar_google),
            style = GoogleLabel,
            color = GoogleTexto,
        )
        if (entrando) {
            SpinnerAcceso()
        }
    }
}

@Composable
private fun SpinnerAcceso() {
    val giro by rememberInfiniteTransition(label = "entrando").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 800, easing = LinearEasing)),
        label = "giro",
    )
    Image(
        painter = painterResource(R.drawable.ic_login_spinner),
        contentDescription = null,
        modifier = Modifier
            .size(18.dp)
            .graphicsLayer { rotationZ = giro },
    )
}

@Composable
private fun BotonReintentar(onClick: () -> Unit) {
    val forma = RoundedCornerShape(RattiRadius.full)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(forma)
            .background(RattiColor.Cobalt)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.reintentar),
            style = RattiType.loginRetry,
            color = RattiColor.White,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoBienvenidaPreview() {
    PreviewAcceso(AvisoLogin.Ninguno, entrando = false)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoEntrandoPreview() {
    PreviewAcceso(AvisoLogin.Ninguno, entrando = true)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoErrorPreview() {
    PreviewAcceso(AvisoLogin.Error, entrando = false)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoRedPreview() {
    PreviewAcceso(AvisoLogin.SinConexion, entrando = false)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoCanceladoPreview() {
    PreviewAcceso(AvisoLogin.Cancelado, entrando = false)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoPermisoPreview() {
    PreviewAcceso(AvisoLogin.SinPermiso, entrando = false)
}

@Preview(showBackground = true, backgroundColor = 0xFFF8F4EB, widthDp = 390, heightDp = 844)
@Composable
private fun PantallaAccesoSalidaPreview() {
    PreviewAcceso(AvisoLogin.SesionCerrada, entrando = false)
}

@Composable
private fun PreviewAcceso(aviso: AvisoLogin, entrando: Boolean) {
    RattiTheme {
        PantallaAcceso(aviso = aviso, entrando = entrando, onContinuar = {})
    }
}
