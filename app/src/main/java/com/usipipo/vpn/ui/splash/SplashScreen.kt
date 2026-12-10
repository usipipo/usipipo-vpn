package com.usipipo.vpn.ui.splash

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.usipipo.vpn.R
import com.usipipo.vpn.ui.components.AppLogo
import com.usipipo.vpn.ui.theme.UsipipoTheme

private const val SPLASH_MILLIS = 2000
private val LOGO_SIZE = 104.dp
private val BAR_WIDTH = 300.dp

/**
 * Pantalla de carga al arrancar: logo, titular, subtitulo y barra de progreso.
 *
 * Se despide sola tras `SPLASH_MILLIS` avisando con [onFinished]. Los colores salen del
 * tema activo (MaterialTheme), así que la pantalla cambia con el modo claro/oscuro y la
 * paleta seleccionada en Ajustes > Apariencia.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var started: Boolean by remember { mutableStateOf<Boolean>(false) }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = SPLASH_MILLIS),
        label = "splashProgress",
    )
    LaunchedEffect(Unit) {
        started = true
        // `delay` no bloquea el hilo principal: la barra de progreso sigue animandose.
        delay(SPLASH_MILLIS.toLong())
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppLogo(size = LOGO_SIZE)
            Spacer(modifier = Modifier.size(24.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.size(40.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.width(BAR_WIDTH),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
        ) {
            Text(
                text = stringResource(R.string.splash_copyright),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Carga claro", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Carga oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashScreenPreview() {
    UsipipoTheme {
        SplashScreen(onFinished = {})
    }
}
