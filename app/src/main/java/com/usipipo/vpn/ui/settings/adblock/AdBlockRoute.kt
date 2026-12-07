package com.usipipo.vpn.ui.settings.adblock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer

/** Enruta la subpantalla de Bloqueo de anuncios con su ViewModel. */
@Composable
fun AdBlockRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<AdBlockViewModel>(
        factory = viewModelFactory { initializer { AdBlockViewModel(container.appSettings) } },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    AdBlockScreen(
        preset = state.preset,
        onSelect = vm::select,
        onBack = onBack,
    )
}
