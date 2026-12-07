package com.usipipo.vpn.ui.configs

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.ui.home.HomeViewModel

/**
 * Pantalla Configuraciones con su ViewModel.
 *
 * Comparte el `HomeViewModel` con Inicio: el almacén de ViewModels es el de la
 * Activity, así que la misma clase devuelve siempre la misma instancia.
 */
@Composable
fun ConfigsRoute(
    container: AppContainer,
    onImport: () -> Unit,
) {
    val vm = viewModel<HomeViewModel>(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    container.configStore,
                    container.tunnelManager,
                    container.tunnelConnector,
                    container.configTextReader,
                    container.serverLocator,
                )
            }
        },
    )

    ConfigsScreen(vm = vm, onImport = onImport)
}
