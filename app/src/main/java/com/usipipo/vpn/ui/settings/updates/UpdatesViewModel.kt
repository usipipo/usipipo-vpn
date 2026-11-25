package com.usipipo.vpn.ui.settings.updates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.update.UpdateStateStore
import com.usipipo.vpn.update.UpdateStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la sección de actualizaciones. */
data class UpdatesUiState(
    val currentVersion: String,
    val autoCheck: Boolean,
    val isChecking: Boolean,
    val lastResult: UpdateStatus?,
    val postponedVersion: String?,
)

/**
 * Sección de actualizaciones: comprobación automática al arrancar, versión
 * pospuesta y comprobación manual. La comprobación entra por constructor, así que
 * el ViewModel no depende de Android.
 */
class UpdatesViewModel(
    private val appSettings: AppSettings,
    private val stateStore: UpdateStateStore,
    currentVersion: String,
    private val checkForUpdates: suspend () -> UpdateStatus,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UpdatesUiState(
            currentVersion = currentVersion,
            autoCheck = appSettings.updateAutoCheck,
            isChecking = false,
            lastResult = null,
            // El store no avisa de cambios: la versión pospuesta se lee al crear el estado.
            postponedVersion = stateStore.skippedVersion,
        )
    )

    /** Estado actual de la sección de actualizaciones. */
    val uiState: StateFlow<UpdatesUiState> = _uiState.asStateFlow()

    /** Activa o desactiva la comprobación automática al arrancar. */
    fun setAutoCheck(enabled: Boolean) {
        appSettings.updateAutoCheck = enabled
        _uiState.update { it.copy(autoCheck = enabled) }
    }

    /** Olvida la versión pospuesta: se vuelve a avisar de ella. */
    fun clearPostponed() {
        stateStore.skippedVersion = null
        _uiState.update { it.copy(postponedVersion = null) }
    }

    /** Comprueba si hay una versión más nueva. */
    fun checkNow() {
        _uiState.update { it.copy(isChecking = true) }
        viewModelScope.launch {
            val status = checkForUpdates()
            _uiState.update { it.copy(isChecking = false, lastResult = status) }
        }
    }
}