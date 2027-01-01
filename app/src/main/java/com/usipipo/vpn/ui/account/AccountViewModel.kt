package com.usipipo.vpn.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.data.UsipipoApiRepository
import com.usipipo.vpn.domain.AuthSession
import com.usipipo.vpn.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de Cuenta: sesion de usipipo-ctrl, descarga del .conf y cierre
 * de sesion. Toda la logica de negocio vive aqui; la pantalla solo observa [ui] y llama a
 * las acciones.
 *
 * El JWT y el plan se persisten en [AppSettings]; el .conf descargado se guarda cifrado en
 * [ConfigStore] (reutiliza EncryptedFileConfigStore de la app).
 */
class AccountViewModel(
    private val repository: UsipipoApiRepository,
    private val appSettings: AppSettings,
    private val configStore: ConfigStore,
) : ViewModel(), AccountUiController {

    private val _ui = MutableStateFlow(AccountUiState(session = sessionFromSettings()))
    override val ui: StateFlow<AccountUiState> = _ui.asStateFlow()

    /** Sesion actual reconstruida de los ajustes (persiste entre reinicios de la app). */
    private fun sessionFromSettings(): AuthSession? {
        val token = appSettings.authToken
        return if (token.isNotBlank()) {
            AuthSession(
                email = appSettings.authEmail,
                token = token,
                plan = appSettings.authPlan,
                isPremium = appSettings.authPlan == "paid",
            )
        } else {
            null
        }
    }

    /**
     * Camino de login compartido por [login] y por la auto-login de [register]: guarda el
     * JWT, activa la suscripcion (plan free, Phase 0) y emite la sesion.
     *
     * @param autoRegister si la llamada vino de un registro, el error de login tras un
     *            registro exitoso muestra el mensaje de "Cuenta creada" en lugar del error
     *            crudo del repositorio.
     */
    private suspend fun performLogin(email: String, password: String, autoRegister: Boolean) {
        _ui.value = _ui.value.copy(isLoading = true, error = null)
        repository.login(email, password).fold(
            onSuccess = { token ->
                appSettings.authToken = token
                appSettings.authEmail = email
                repository.activateSubscription(email).fold(
                    onSuccess = { appSettings.authPlan = "free" },
                    onFailure = { /* sin bloquear el login: queda el plan free (Phase 0) */ },
                )
                val plan = appSettings.authPlan
                _ui.value = _ui.value.copy(
                    isLoading = false,
                    session = AuthSession(email, token, plan, plan == "paid"),
                )
            },
            onFailure = { e ->
                _ui.value = _ui.value.copy(
                    isLoading = false,
                    error = if (autoRegister) "Cuenta creada. Inicia sesión para obtener tu .conf." else errorMessage(e),
                )
            },
        )
    }

    /** Inicia sesion: valida credenciales, guarda JWT/email/plan y emite la sesion. */
    override fun login(email: String, password: String) = viewModelScope.launch {
        performLogin(email, password, autoRegister = false)
    }

    /** Registra una cuenta nueva, luego inicia sesion automaticamente (spec: login implícito). */
    override fun register(email: String, password: String) = viewModelScope.launch {
        _ui.value = _ui.value.copy(isLoading = true, error = null)
        repository.register(email, password).fold(
            onSuccess = { performLogin(email, password, autoRegister = true) },
            onFailure = { e ->
                _ui.value = _ui.value.copy(
                    isLoading = false,
                    error = errorMessage(e),
                )
            },
        )
    }

    /** Descarga el .conf de la peer activa y lo guarda cifrado en el almacén. */
    override fun fetchVpnConfig() = viewModelScope.launch {
        val token = appSettings.authToken
        if (token.isBlank()) {
            _ui.value = _ui.value.copy(error = "Inicia sesion primero")
            return@launch
        }
        _ui.value = _ui.value.copy(isLoading = true, error = null)
        repository.getVpnConfig(token).fold(
            onSuccess = { conf ->
                configStore.add("usipipo-${appSettings.authEmail}", conf).fold(
                    onSuccess = { saved ->
                        _ui.value = _ui.value.copy(isLoading = false)
                        viewModelScope.launch { configStore.setFavorite(saved.id, true) }
                    },
                    onFailure = { _ ->
                        _ui.value = _ui.value.copy(
                            isLoading = false,
                            error = "No se pudo guardar el .conf",
                        )
                    },
                )
            },
            onFailure = { e ->
                _ui.value = _ui.value.copy(
                    isLoading = false,
                    error = errorMessage(e),
                )
            },
        )
    }

    /** Cierra sesion: borra token, email y plan de los ajustes y emite sesion nula. */
    override fun logout() {
        appSettings.clearAuth()
        _ui.value = _ui.value.copy(session = null, error = null)
    }

    private fun errorMessage(e: Throwable): String =
        when (e) {
            is java.net.UnknownHostException, is java.io.IOException -> "Sin conexión a internet"
            else -> "Error inesperado"
        }

    /** Estado de pantalla: sesion, carga y mensaje de error. */
    data class AccountUiState(
        val session: AuthSession? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
    )
}
