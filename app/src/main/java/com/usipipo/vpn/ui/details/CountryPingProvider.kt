package com.usipipo.vpn.ui.details

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer

/**
 * El ping de país vive en la Activity: lo comparten Inicio y Detalles.
 *
 * La consulta de país ocurre al conectar, no solo al abrir Detalles, así que el
 * ViewModel se crea en la raíz y de ahí se pasa a quien lo use.
 */
@Composable
fun countryPingViewModel(container: AppContainer): CountryPingViewModel = viewModel<CountryPingViewModel>(
    factory = viewModelFactory {
        initializer {
            CountryPingViewModel(
                store = container.configStore,
                tunnelManager = container.tunnelManager,
                countryRepository = container.countryRepository,
                pingRepository = container.pingRepository,
            )
        }
    },
)
