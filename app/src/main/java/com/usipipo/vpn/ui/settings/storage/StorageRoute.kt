package com.usipipo.vpn.ui.settings.storage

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
import com.usipipo.vpn.data.emptyDir
import com.usipipo.vpn.diagnostics.AppLog
import java.io.File

/**
 * Subpantalla de Almacenamiento con su ViewModel.
 *
 * El texto del resultado se resuelve aquí para que el ViewModel no dependa de Android.
 */
@Composable
fun StorageRoute(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val vm = viewModel<StorageViewModel>(
        factory = viewModelFactory {
            initializer {
                StorageViewModel(
                    sizes = {
                        StorageSizes.read(
                            configsDir = File(container.appContext.filesDir, "configs"),
                            cacheDir = container.appContext.cacheDir,
                        )
                    },
                    onClearLog = { AppLog.clear() },
                    onClearCache = {
                        container.configStore.clearGeoCache()
                        emptyDir(container.appContext.cacheDir)
                    },
                    onWipeAll = { container.wipeAll().isSuccess },
                )
            }
        },
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    StorageScreen(
        profilesBytes = state.profilesBytes,
        logBytes = state.logBytes,
        tempBytes = state.tempBytes,
        busy = state.busy,
        wipeWord = state.wipeWord,
        wipeReady = state.wipeReady,
        message = messageText(context, state.message),
        onClearLog = vm::clearLog,
        onClearCache = vm::clearCache,
        onWipeWordChange = vm::onWipeWordChange,
        onWipeAll = vm::wipeAll,
        onMessageShown = vm::consumeMessage,
        onBack = onBack,
    )
}

/** Texto del mensaje de resultado: la UI no interpreta los tipos sellados. */
private fun messageText(context: Context, message: StorageMessage?): String? =
    when (message) {
        null -> null
        StorageMessage.LogCleared -> context.getString(R.string.storage_log_cleared)
        StorageMessage.CacheCleared -> context.getString(R.string.storage_cache_cleared)
        StorageMessage.Wiped -> context.getString(R.string.storage_wiped)
        StorageMessage.Failed -> context.getString(R.string.storage_failed)
    }
