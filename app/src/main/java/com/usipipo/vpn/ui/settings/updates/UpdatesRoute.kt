package com.usipipo.vpn.ui.settings.updates

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.R
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.update.UpdateStatus

/**
 * Subpantalla de Actualizaciones con su ViewModel.
 *
 * Patrón de [com.usipipo.vpn.ui.settings.homescreen.HomeScreenSettingsRoute]: el
 * ViewModel no depende de Android, así que el texto de los mensajes se resuelve aquí.
 */
@Composable
fun UpdatesRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<UpdatesViewModel>(
        factory = viewModelFactory {
            initializer {
                UpdatesViewModel(
                    appSettings = container.appSettings,
                    stateStore = container.updateStateStore,
                    currentVersion = container.currentVersion,
                    checkForUpdates = { container.checkForUpdates(force = true) },
                )
            }
        },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // isChecking es la señal: dos comprobaciones con el mismo resultado darían el
    // mismo lastResult y el StateFlow conflaría la igualdad, sin segundo aviso.
    LaunchedEffect(state.isChecking) {
        if (!state.isChecking) {
            state.lastResult?.let { status ->
                snackbarHostState.showSnackbar(
                    context.getString(mensajeResultado(status)),
                )
            }
        }
    }

    UpdatesScreen(
        currentVersion = state.currentVersion,
        autoCheck = state.autoCheck,
        isChecking = state.isChecking,
        postponedVersion = state.postponedVersion,
        snackbarHostState = snackbarHostState,
        onAutoCheckChange = vm::setAutoCheck,
        onCheckNow = vm::checkNow,
        onClearPostponed = vm::clearPostponed,
        onOpenReleaseHistory = { abrirHistorial(context) },
        onBack = onBack,
    )
}

/** Mensaje del resultado: la UI no interpreta los tipos sellados. */
@StringRes
private fun mensajeResultado(status: UpdateStatus): Int = when (status) {
    is UpdateStatus.UpdateAvailable -> R.string.updates_available
    UpdateStatus.Postponed -> R.string.update_status_postponed
    UpdateStatus.Failed -> R.string.update_status_error
    // Sin release nueva y throttle son el mismo mensaje para el usuario.
    UpdateStatus.UpToDate, UpdateStatus.SkippedThrottled -> R.string.update_status_ok
}

/** «Ver historial de versiones»: abre la release en el navegador; la app no instala nada. */
private fun abrirHistorial(context: Context) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL)))
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Actualizar", context.getString(R.string.update_no_browser))
    }
}

private const val URL = "https://github.com/usipipo/usipipo-vpn/releases/latest"