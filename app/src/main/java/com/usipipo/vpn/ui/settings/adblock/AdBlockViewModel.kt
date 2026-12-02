package com.usipipo.vpn.ui.settings.adblock

import androidx.lifecycle.ViewModel
import com.usipipo.vpn.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel para la pantalla de bloqueo de anuncios por DNS.
 * Gestiona el preset seleccionado (desactivado, AdGuard, AdGuard familia).
 */
class AdBlockViewModel(private val appSettings: AppSettings) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    data class UiState(
        val preset: String = AppSettings.DEFAULT_ADBLOCK_PRESET,
    )

    init {
        loadState()
    }

    private fun loadState() {
        _uiState.value = UiState(preset = appSettings.adBlockPreset)
    }

    fun setPreset(preset: String) {
        appSettings.adBlockPreset = preset
        _uiState.value = _uiState.value.copy(preset = preset)
    }
}
