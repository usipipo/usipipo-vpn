package com.usipipo.vpn.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.ThemeMode

/** Aspecto visual elegido por el usuario: tema, animaciones y color dinámico. */
@Immutable
data class AppearanceState(
    val themeMode: ThemeMode,
    val animationsEnabled: Boolean,
    val dynamicColor: Boolean,
)

private fun AppSettings.readAppearance(): AppearanceState = AppearanceState(
    themeMode = ThemeMode.fromKey(themeMode),
    animationsEnabled = animationsEnabled,
    dynamicColor = dynamicColor,
)

/**
 * Lee el aspecto visual del almacén y lo mantiene al día: cada cambio de tema,
 * animaciones o color dinámico se aplica de inmediato, sin reiniciar la app.
 *
 * Usa [AppSettings.observe]: el flujo registra su propio listener antes de leer, así que
 * un cambio que llega mientras se suscribe ya no se pierde.
 */
@Composable
fun rememberAppearanceState(appSettings: AppSettings): AppearanceState {
    val flow = remember(appSettings) { appSettings.observe { appSettings.readAppearance() } }
    val state by flow.collectAsState(initial = appSettings.readAppearance())
    return state
}
