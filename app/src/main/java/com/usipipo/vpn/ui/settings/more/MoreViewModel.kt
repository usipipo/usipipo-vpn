package com.usipipo.vpn.ui.settings.more

import android.content.Context
import androidx.lifecycle.ViewModel

/** ViewModel de la pantalla Más: solo lectura de strings, versión y enlaces. */
class MoreViewModel(
    private val context: Context,
) : ViewModel() {

    val btcAddress: String
        get() = context.getString(R.string.donate_btc_address)

    val lightningAddress: String
        get() = context.getString(R.string.donate_lightning_address)

    val appVersion: String
        get() =
            runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
                .getOrNull() ?: "—"
}
