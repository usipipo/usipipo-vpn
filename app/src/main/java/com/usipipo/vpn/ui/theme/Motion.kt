package com.usipipo.vpn.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * `null` = leer el ajuste del sistema; un valor fijo permite previsualizar ambos modos
 * en @Preview y probar el camino reducido sin cambiar ajustes del teléfono.
 */
val LocalReduceMotion = staticCompositionLocalOf<Boolean?> { null }

@Composable
fun rememberReduceMotion(): Boolean {
    LocalReduceMotion.current?.let { return it }
    val context = LocalContext.current
    var reduce by remember { mutableStateOf(systemReducesMotion(context)) }
    // Antes se leia una sola vez: apagar las animaciones del sistema con la app abierta no
    // tenia efecto hasta reiniciarla.
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduce = systemReducesMotion(context)
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        reduce = systemReducesMotion(context)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return reduce
}

private fun systemReducesMotion(context: Context): Boolean =
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f

/**
 * Combina el ajuste de animaciones del usuario con la reducción de movimiento del
 * sistema: si el usuario apaga las animaciones, se apagan aunque el sistema no las
 * reduzca.
 */
fun effectiveReduceMotion(animationsEnabled: Boolean, systemReducesMotion: Boolean): Boolean =
    !animationsEnabled || systemReducesMotion

/** Versión componible de [effectiveReduceMotion]. */
@Composable
fun rememberEffectiveReduceMotion(animationsEnabled: Boolean): Boolean =
    effectiveReduceMotion(animationsEnabled, rememberReduceMotion())

/**
 * Tiempos y resortes del movimiento de la app.
 *
 * Un solo sitio decide cuánto dura cada transición: las duraciones en línea se
 * toleran en el código viejo, pero el código nuevo usa estas constantes.
 */
object MotionTokens {
    /** Transiciones cortas: iconos que cambian de estado. */
    const val FAST = 150

    /** Transiciones normales: colores y Crossfade. */
    const val NORMAL = 300

    /** Transiciones largas: entrances de pantalla. */
    const val SLOW = 500

    /** Rebote del pop: damping bajo = rebote visible, sin ser un muelle. */
    const val POP_DAMPING_RATIO = 0.5f

    /** Rigidez del pop: más alta, más rápido. */
    const val POP_STIFFNESS = 400f

    /** Duración efectiva: cero si el movimiento está reducido. */
    fun duration(baseMillis: Int, reduceMotion: Boolean): Int =
        if (reduceMotion) 0 else baseMillis
}

/**
 * Transición compartida (fade + scale) para AnimatedContent. Un solo sitio decide
 * la duración y el comportamiento con movimiento reducido.
 *
 * `animationSpec` permite cambiar solo la curva/duración (p. ej. un spring) sin
 * tocar el esqueleto de la transición.
 */
@Composable
fun <T> fadeScaleTransitionSpec(
    durationMillis: Int = MotionTokens.NORMAL,
    animationSpec: FiniteAnimationSpec<Float>? = null,
    initialScale: Float = 0.85f,
    targetScale: Float = 0.85f,
): AnimatedContentTransitionScope<T>.() -> ContentTransform {
    val reduceMotion = rememberReduceMotion()
    return {
        if (reduceMotion) {
            EnterTransition.None togetherWith ExitTransition.None
        } else {
            val spec = animationSpec ?: tween(durationMillis)
            (fadeIn(spec) + scaleIn(spec, initialScale = initialScale))
                .togetherWith(fadeOut(spec) + scaleOut(spec, targetScale = targetScale))
        }
    }
}

/**
 * Progreso infinito (de 0 a 1) que se congela cuando la app pasa a segundo plano.
 *
 * `cycleMillis` es la duración de un tramo: con `reverse` el progreso hace el viaje
 * de ida y vuelta (respiración, dos tramos) y sin él vuelve a 0 al terminar (ondas,
 * un tramo). Al pausar, el bucle se cancela y la animación retoma desde el valor
 * congelado al volver, sin dar un salto.
 */
@Composable
fun rememberInfiniteProgress(
    cycleMillis: Int,
    running: Boolean = true,
    reverse: Boolean = false,
    easing: Easing = LinearEasing,
): State<Float> {
    return animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = if (running) {
            infiniteRepeatable(
                animation = tween(durationMillis = cycleMillis, easing = easing),
                repeatMode = if (reverse) RepeatMode.Reverse else RepeatMode.Restart,
            )
        } else {
            tween(durationMillis = 0)
        },
    )
}
