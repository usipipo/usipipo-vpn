package com.usipipo.vpn.ui.settings.diagnostics

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.R
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.ui.diagnostics.DiagnosticsViewModel
import com.usipipo.vpn.ui.diagnostics.DiagnosticsScreen
import com.usipipo.vpn.update.UpdateStatus

/**
 * Subpantalla de Diagnóstico con su ViewModel.
 *
 * El texto de los mensajes se resuelve en [DiagnosticsScreen] itself; esta ruta solo
 * ensambla dependencias y expone la comprobación de actualizaciones.
 */
@Composable
fun DiagnosticsRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<DiagnosticsViewModel>(
        factory = viewModelFactory {
            initializer {
                DiagnosticsViewModel(
                    app = container.appContext,
                    settings = container.diagnosticsSettings,
                    tunnelManager = container.tunnelManager,
                    store = container.configStore,
                )
            }
        },
    )
    val context = LocalContext.current

    DiagnosticsScreen(
        vm = vm,
        onCheckUpdates = { container.checkForUpdates(force = true) },
    )
}
