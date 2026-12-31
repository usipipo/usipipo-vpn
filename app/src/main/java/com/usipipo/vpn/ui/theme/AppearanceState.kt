package com.usipipo.vpn.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.PaletteVariant
import com.usipipo.vpn.settings.ThemeMode

/** Aspecto visual elegido por el usuario: tema, animaciones, paleta y color dinámico. */
@Immutable
data class AppearanceState(
    val themeMode: ThemeMode,
    val animationsEnabled: Boolean,
    val palette: PaletteVariant,
    val dynamicColor: Boolean,
)

private fun AppSettings.readAppearance(): AppearanceState = AppearanceState(
    themeMode = ThemeMode.fromKey(themeMode),
    animationsEnabled = animationsEnabled,
    palette = PaletteVariant.fromKey(palette),
    dynamicColor = dynamicColor,
)

/**
 * Lee el aspecto visual del almacén y lo mantiene al día: cada cambio de tema,
 * animaciones, paleta o color dinámico se aplica de inmediato, sin reiniciar la app.
 *
 * Usa [AppSettings.observe]: el flujo registra su propio listener antes de leer, así que
 * un cambio que llega mientras se suscribe ya no se pierde.
 */
@Composable
fun rememberAppearanceState(appSettings: AppSettings): AppearanceState {
    val flow = remember(appSettings) { appSettings.observe { appSettings.readAppearance() } }
    val state by flow.collectAsStateWithLifecycle(initial = appSettings.readAppearance())
    return state
}
