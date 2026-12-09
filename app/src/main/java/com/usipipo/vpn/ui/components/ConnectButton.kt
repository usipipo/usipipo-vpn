package com.usipipo.vpn.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.usipipo.vpn.R
import com.usipipo.vpn.domain.TunnelState
import com.usipipo.vpn.domain.isActive
import com.usipipo.vpn.ui.theme.AtmospherePhase
import com.usipipo.vpn.ui.theme.LocalReduceMotion
import com.usipipo.vpn.ui.theme.LocalStatusColors
import com.usipipo.vpn.ui.theme.MotionTokens
import com.usipipo.vpn.ui.theme.UsipipoTheme
import com.usipipo.vpn.ui.theme.rememberInfiniteProgress
import com.usipipo.vpn.ui.theme.atmospherePhase
import com.usipipo.vpn.ui.theme.rememberReduceMotion

@Composable
fun ConnectButton(
    state: TunnelState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = LocalStatusColors.current
    val container by animateColorAsState(
        targetValue = when (state) {
            is TunnelState.Connected -> status.connected
            is TunnelState.NoResponse, is TunnelState.Failed -> status.error
            else -> status.idle
        },
        animationSpec = tween(durationMillis = 300),
        label = "connectContainer",
    )
    val actionLabel = stringResource(if (state.isActive) R.string.disconnect else R.string.connect)
    val reduceMotion = rememberReduceMotion()
    // Las animaciones infinitas se congelan en segundo plano: al volver, el bucle retoma
    // desde el valor congelado en lugar de dar un salto.
    val lifecycleOwner = LocalLifecycleOwner.current
    var enPrimerPlano by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> enPrimerPlano = true
                Lifecycle.Event.ON_PAUSE -> enPrimerPlano = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val animacionActiva = enPrimerPlano && !reduceMotion
    val phase = atmospherePhase(state)
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    // Temblor: una sola vez al entrar en Alert (y nunca con movimiento reducido).
    // `rememberSaveable` con clave por estado de error evita repetirlo al rotar a mitad del fallo.
    val offsetX = remember { Animatable(0f) }
    // El efecto solo se relanza al cambiar `phase`: sin esto leia el `reduceMotion` con el que
    // arranco y no veia el cambio de ajuste (animaciones apagadas con la app abierta).
    val reduceMotionActual by rememberUpdatedState(reduceMotion)
    var shook by rememberSaveable(state is TunnelState.NoResponse || state is TunnelState.Failed) {
        mutableStateOf(false)
    }
    LaunchedEffect(phase) {
        if (phase == AtmospherePhase.Alert && !shook && !reduceMotionActual) {
            shook = true
            val amplitude = with(density) { 10.dp.toPx() }
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    0f at 0
                    -amplitude at 60
                    amplitude at 120
                    -amplitude * 0.7f at 180
                    amplitude * 0.7f at 240
                    -amplitude * 0.3f at 300
                    0f at 360
                },
            )
        }
        if (phase != AtmospherePhase.Alert) {
            shook = false
            // Salir de Alert a mitad del temblor cancela `animateTo` y deja el offset
            // congelado; devolverlo al centro garantiza que el botón no quede descentrado.
            offsetX.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .size(200.dp)
            .graphicsLayer { translationX = offsetX.value },
        contentAlignment = Alignment.Center,
    ) {
        Halo(color = container, phase = phase, reduceMotion = reduceMotion, running = animacionActiva)
        if (phase == AtmospherePhase.Drifting && animacionActiva) {
            ExpandingRing(color = container)
        }
        if (phase == AtmospherePhase.Flowing && animacionActiva) {
            ConnectionWaves(color = container)
        }
        Surface(
            onClick = {
                if (state.isActive) {
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOff)
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                }
                onClick()
            },
            enabled = enabled,
            shape = CircleShape,
            color = container,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(168.dp)
                .alpha(if (enabled) 1f else 0.5f),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AnimatedContent(
                    targetState = state is TunnelState.Connected,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn(tween(200)) + scaleIn(
                                animationSpec = spring<Float>(
                                    dampingRatio = MotionTokens.POP_DAMPING_RATIO,
                                    stiffness = MotionTokens.POP_STIFFNESS,
                                ),
                                initialScale = 0.8f,
                            ))
                                .togetherWith(
                                    fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.8f),
                                )
                        }
                    },
                    label = "connectIcon",
                ) { connected ->
                    Icon(
                        painter = painterResource(
                            if (connected) R.drawable.ic_shield_check else R.drawable.ic_power,
                        ),
                        contentDescription = actionLabel,
                        modifier = Modifier.size(72.dp),
                    )
                }
            }
        }
    }
}

/** Halo que respira tras el botón; con `reduceMotion` o en segundo plano queda estático y no se crea ninguna transición infinita. */
@Composable
private fun Halo(color: Color, phase: AtmospherePhase, reduceMotion: Boolean, running: Boolean) {
    // Valores estáticos: los de Calm, salvo Flowing (respiración detenida en su punto alto).
    val staticScale = if (phase == AtmospherePhase.Flowing) 1.04f else 1f
    val staticAlpha = if (phase == AtmospherePhase.Flowing) 0.65f else 0.35f

    val scale: Float
    val alpha: Float
    if (reduceMotion || !running || phase == AtmospherePhase.Calm || phase == AtmospherePhase.Alert) {
        scale = staticScale
        alpha = staticAlpha
    } else if (phase == AtmospherePhase.Drifting) {
        // Respiración corta: sube y baja en un ciclo de 1.2 s.
        val progress = rememberInfiniteProgress(
            cycleMillis = 1200,
            running = running,
            reverse = true,
            easing = FastOutSlowInEasing,
        )
        scale = 1f + 0.14f * progress.value
        alpha = 0.35f
    } else {
        // Flowing: respiración lenta de escala y opacidad.
        val progress = rememberInfiniteProgress(
            cycleMillis = 4000,
            running = running,
            reverse = true,
            easing = FastOutSlowInEasing,
        )
        scale = 1f + 0.04f * progress.value
        alpha = 0.50f + 0.15f * progress.value
    }

    Box(
        modifier = Modifier
            .size(188.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(color.copy(alpha = alpha), CircleShape),
    )
}

/** Ondas que salen del bot?n mientras el t?nel est? conectado. */
private const val WAVE_COUNT = 3
private const val WAVE_PERIOD_MS = 3000
private val WAVE_START_RADIUS = 84.dp
private val WAVE_END_RADIUS = 134.dp

/** Avance (0 hasta 1, sin llegar a 1) de la onda [index] de [count], desfasadas por igual. */
internal fun waveFraction(progress: Float, index: Int, count: Int): Float =
    (progress + index.toFloat() / count) % 1f

/**
 * Tres aros que salen del borde del bot?n y se desvanecen (3 s, desfasados 1 s),
 * como en la versi?n de Windows. Solo con `Flowing` y sin `reduceMotion`. Se dibujan
 * fuera de los 200 dp del contenedor, que no recorta.
 */
@Composable
private fun ConnectionWaves(color: Color) {
    val progress = rememberInfiniteProgress(cycleMillis = WAVE_PERIOD_MS)
    Box(
        modifier = Modifier
            .size(200.dp)
            .drawBehind {
                val start = WAVE_START_RADIUS.toPx()
                val end = WAVE_END_RADIUS.toPx()
                repeat(WAVE_COUNT) { index ->
                    val t = waveFraction(progress.value, index, WAVE_COUNT)
                    drawCircle(
                        color = color.copy(alpha = 0.5f * (1f - t)),
                        radius = start + (end - start) * t,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            },
    )
}

/** Aro que se expande y se desvanece mientras conecta; solo con `Drifting` y sin `reduceMotion`. */
@Composable
private fun ExpandingRing(color: Color) {
    val progress = rememberInfiniteProgress(cycleMillis = 1200)
    Box(
        modifier = Modifier
            .size(168.dp)
            .graphicsLayer {
                val factor = 1f + 0.30f * progress.value
                scaleX = factor
                scaleY = factor
            }
            .background(color.copy(alpha = 0.35f * (1f - progress.value)), CircleShape),
    )
}

@Preview(name = "Desconectado")
@Preview(name = "Desconectado oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewDesconectado() {
    UsipipoTheme {
        Surface {
            ConnectButton(state = TunnelState.Disconnected, enabled = true, onClick = {})
        }
    }
}

@Preview(name = "Conectando")
@Preview(name = "Conectando oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewConectando() {
    UsipipoTheme {
        Surface {
            ConnectButton(state = TunnelState.Connecting("preview"), enabled = true, onClick = {})
        }
    }
}

@Preview(name = "Conectado")
@Preview(name = "Conectado oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewConectado() {
    UsipipoTheme {
        Surface {
            ConnectButton(state = TunnelState.Connected("preview"), enabled = true, onClick = {})
        }
    }
}

@Preview(name = "Sin respuesta")
@Preview(name = "Sin respuesta oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewSinRespuesta() {
    UsipipoTheme {
        Surface {
            ConnectButton(state = TunnelState.NoResponse("preview"), enabled = true, onClick = {})
        }
    }
}

@Preview(name = "Fallo")
@Preview(name = "Fallo oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewFallo() {
    UsipipoTheme {
        Surface {
            ConnectButton(state = TunnelState.Failed("preview"), enabled = true, onClick = {})
        }
    }
}

@Preview(name = "Conectando (movimiento reducido)")
@Preview(
    name = "Conectando (movimiento reducido) oscuro",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PreviewConectandoReducido() {
    UsipipoTheme {
        CompositionLocalProvider(LocalReduceMotion provides true) {
            Surface {
                ConnectButton(state = TunnelState.Connecting("preview"), enabled = true, onClick = {})
            }
        }
    }
}
