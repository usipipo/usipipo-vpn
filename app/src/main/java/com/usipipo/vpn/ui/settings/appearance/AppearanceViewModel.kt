package com.usipipo.vpn.ui.settings.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Estado de la subpantalla de apariencia. */
data class AppearanceUiState(
    val themeMode: ThemeMode,
    val animationsEnabled: Boolean,
    val dynamicColor: Boolean,
)

/**
 * Ajustes de apariencia: modo de tema, animaciones y color dinámico.
 *
 * El estado se mantiene vivo con los cambios del almacen: al cambiar una
 * preferencia, la pantalla y el tema de la app reaccionan de inmediato.
 */
class AppearanceViewModel(private val appSettings: AppSettings) : ViewModel() {

    /** Estado actual de los ajustes de apariencia. */
    val uiState: StateFlow<AppearanceUiState> = appSettings.observe { readState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = readState(),
        )

    /** Elige el modo de tema. */
    fun setThemeMode(mode: ThemeMode) {
        appSettings.themeMode = mode.key
    }

    /** Activa o desactiva las animaciones. */
    fun setAnimationsEnabled(enabled: Boolean) {
        appSettings.animationsEnabled = enabled
    }

    /** Activa o desactiva el color dinámico (Material You). */
    fun setDynamicColor(enabled: Boolean) {
        appSettings.dynamicColor = enabled
    }

    private fun readState(): AppearanceUiState = AppearanceUiState(
        themeMode = ThemeMode.fromKey(appSettings.themeMode),
        animationsEnabled = appSettings.animationsEnabled,
        dynamicColor = appSettings.dynamicColor,
    )
}
