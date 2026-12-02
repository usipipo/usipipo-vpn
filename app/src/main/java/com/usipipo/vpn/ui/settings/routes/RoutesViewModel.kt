package com.usipipo.vpn.ui.settings.routes

import androidx.lifecycle.ViewModel
import com.usipipo.vpn.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel para la pantalla de túnel dividido por rutas.
 * Gestiona el modo (todo excepto / solo elegidas) y las entradas de ruta.
 */
class RoutesViewModel(private val appSettings: AppSettings) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    data class UiState(
        val mode: String = AppSettings.DEFAULT_ROUTES_MODE,
        val entries: String = "",
        val entriesCount: Int = 0,
    )

    init {
        loadState()
    }

    private fun loadState() {
        val entries = appSettings.routesEntries
        _uiState.value = UiState(
            mode = appSettings.routesMode,
            entries = entries,
            entriesCount = entries.split(',').count { it.trim().isNotEmpty() },
        )
    }

    fun setMode(mode: String) {
        appSettings.routesMode = mode
        _uiState.value = _uiState.value.copy(mode = mode)
    }

    fun setEntries(entries: String) {
        appSettings.routesEntries = entries
        _uiState.value = _uiState.value.copy(
            entries = entries,
            entriesCount = entries.split(',').count { it.trim().isNotEmpty() },
        )
    }
}
