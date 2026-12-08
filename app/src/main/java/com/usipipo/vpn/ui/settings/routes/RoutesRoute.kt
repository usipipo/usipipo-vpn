package com.usipipo.vpn.ui.settings.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer

/** Enruta la subpantalla de Rutas con su ViewModel. */
@Composable
fun RoutesRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<RoutesViewModel>(
        factory = viewModelFactory { initializer { RoutesViewModel(container.appSettings) } },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    RoutesScreen(
        mode = state.mode,
        entries = state.entries,
        onModeChange = vm::setMode,
        onAdd = vm::add,
        onRemove = vm::remove,
        onBack = onBack,
    )
}
