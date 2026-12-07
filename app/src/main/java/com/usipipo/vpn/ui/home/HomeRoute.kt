package com.usipipo.vpn.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.domain.TunnelState
import com.usipipo.vpn.ui.details.CountryPingViewModel
import com.usipipo.vpn.ui.details.DetailsScreen
import com.usipipo.vpn.ui.details.StatsViewModel

/**
 * Pantalla de Inicio con su ViewModel: la tarjeta del perfil activo y, encima,
 * la pantalla de Detalles.
 *
 * El `HomeViewModel` es el mismo que usa Configuraciones: el almacén de ViewModels
 * es el de la Activity, así que la clase decide la instancia.
 */
@Composable
fun HomeRoute(
    container: AppContainer,
    countryPingVm: CountryPingViewModel,
    showDetails: Boolean,
    onOpenDetails: () -> Unit,
    onCloseDetails: () -> Unit,
    onImport: () -> Unit,
    onOpenProfiles: () -> Unit,
) {
    val homeVm = viewModel<HomeViewModel>(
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
    val statsVm = viewModel<StatsViewModel>(
        factory = viewModelFactory {
            initializer { StatsViewModel(container.configStore, container.tunnelManager) }
        },
    )
    val stats by statsVm.ui.collectAsStateWithLifecycle()
    val countryPing by countryPingVm.ui.collectAsStateWithLifecycle()
    val homeState by homeVm.uiState.collectAsStateWithLifecycle()
    val activeId = (homeState.tunnel as? TunnelState.Connected)?.configId
    val activeConfig = homeState.configs.firstOrNull { it.id == activeId }

    // El ping solo corre mientras Detalles esta visible.
    LaunchedEffect(showDetails) { countryPingVm.setDetailsVisible(showDetails) }
    DisposableEffect(Unit) {
        onDispose { countryPingVm.setDetailsVisible(false) }
    }

    if (showDetails) {
        DetailsScreen(
            config = activeConfig,
            tunnel = homeState.tunnel,
            stats = stats,
            countryPing = countryPing,
            onClose = onCloseDetails,
            onDisconnect = { homeVm.disconnect() },
            onRename = { name -> homeVm.rename(activeId.orEmpty(), name) },
        )
    } else {
        HomeScreen(
            vm = homeVm,
            stats = stats,
            onImport = onImport,
            onOpenProfiles = onOpenProfiles,
            onOpenDetails = onOpenDetails,
        )
    }
}
