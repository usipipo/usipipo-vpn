package com.usipipo.vpn.ui.importer

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer

/** Pantalla Importar con su ViewModel. */
@Composable
fun ImportRoute(
    container: AppContainer,
    onDone: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    val vm = viewModel<ImportViewModel>(
        factory = viewModelFactory {
            initializer { ImportViewModel(container.configImporter, container.configStore) }
        },
    )

    ImportScreen(vm = vm, onDone = onDone, onOpenAccount = onOpenAccount)
}
