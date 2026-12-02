package com.usipipo.vpn.ui.settings.adblock

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AdBlockRoute(
    viewModel: AdBlockViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AdBlockScreen(
        viewModel = viewModel,
        onBack = onBack,
        modifier = modifier,
    )
}
