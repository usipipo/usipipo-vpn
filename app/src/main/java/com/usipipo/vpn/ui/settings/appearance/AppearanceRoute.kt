package com.usipipo.vpn.ui.settings.appearance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer

/**
 * Enruta la subpantalla de Apariencia con su ViewModel: mantiene el estado vivo
 * y avisa de cada cambio del usuario.
 */
@Composable
fun AppearanceRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<AppearanceViewModel>(
        factory = viewModelFactory { initializer { AppearanceViewModel(container.appSettings) } },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    AppearanceScreen(
        themeMode = state.themeMode,
        animationsEnabled = state.animationsEnabled,
        palette = state.palette,
        dynamicColor = state.dynamicColor,
        onThemeModeChange = vm::setThemeMode,
        onAnimationsChange = vm::setAnimationsEnabled,
        onPaletteChange = vm::setPalette,
        onDynamicColorChange = vm::setDynamicColor,
        onBack = onBack,
    )
}
