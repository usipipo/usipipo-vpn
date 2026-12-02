package com.usipipo.vpn.ui.settings.routes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RoutesRoute(
    viewModel: RoutesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RoutesScreen(
        viewModel = viewModel,
        onBack = onBack,
        modifier = modifier,
    )
}
