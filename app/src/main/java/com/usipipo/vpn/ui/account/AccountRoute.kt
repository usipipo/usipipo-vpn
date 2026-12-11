package com.usipipo.vpn.ui.account

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.Composable
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.data.UsipipoApiRepository

/**
 * Ruta de navegación de la pantalla de Cuenta.
 *
 * Construye el [AccountViewModel] con las dependencias del [AppContainer] y expone
 * [AccountScreen]. Al cerrar sesion (`onDone`) el llamante vuelve a Ajustes.
 *
 * @param container contenedor de dependencias de la app.
 * @param onDone se invoca al cerrar sesion.
 */
@Composable
fun AccountRoute(
    container: AppContainer,
    onDone: () -> Unit,
) {
    val viewModel = viewModel<AccountViewModel>(
        factory = viewModelFactory {
            initializer {
                AccountViewModel(
                    repository = container.usipipoApiRepository,
                    appSettings = container.appSettings,
                    configStore = container.configStore,
                )
            }
        },
    )
    AccountScreen(controller = viewModel, onDone = onDone)
}
