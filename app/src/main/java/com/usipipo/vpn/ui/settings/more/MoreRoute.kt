package com.usipipo.vpn.ui.settings.more

import androidx.compose.runtime.Composable

/** Enruta la subpantalla Más con su ViewModel y los callbacks de acción. */
@Composable
fun MoreRoute(
    viewModel: MoreViewModel,
    onReportIssue: () -> Unit,
    onInviteFriends: () -> Unit,
    onCopyBtc: (address: String) -> Unit,
    onCopyLightning: (address: String) -> Unit,
    onAbout: () -> Unit,
    onBack: () -> Unit,
) {
    MoreScreen(
        btcAddress = viewModel.btcAddress,
        lightningAddress = viewModel.lightningAddress,
        appVersion = viewModel.appVersion,
        onReportIssue = onReportIssue,
        onInviteFriends = onInviteFriends,
        onCopyBtc = onCopyBtc,
        onCopyLightning = onCopyLightning,
        onAbout = onAbout,
        onBack = onBack,
    )
}
