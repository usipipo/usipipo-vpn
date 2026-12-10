package com.usipipo.vpn.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.R
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.ui.openExternalLink
import com.usipipo.vpn.ui.settings.about.AboutScreen
import com.usipipo.vpn.ui.settings.adblock.AdBlockRoute
import com.usipipo.vpn.ui.settings.appearance.AppearanceRoute
import com.usipipo.vpn.ui.settings.backup.BackupRoute
import com.usipipo.vpn.ui.settings.bubble.TrafficBubbleRoute
import com.usipipo.vpn.ui.settings.diagnostics.DiagnosticsRoute
import com.usipipo.vpn.ui.settings.homescreen.HomeScreenSettingsRoute
import com.usipipo.vpn.ui.settings.notifications.NotificationsRoute
import com.usipipo.vpn.ui.settings.routes.RoutesRoute
import com.usipipo.vpn.ui.settings.security.SecurityRoute
import com.usipipo.vpn.ui.account.AccountRoute
import com.usipipo.vpn.ui.settings.storage.StorageRoute
import com.usipipo.vpn.ui.settings.storage.StorageSizes
import com.usipipo.vpn.ui.settings.updates.UpdatesRoute
import com.usipipo.vpn.ui.theme.rememberReduceMotion
import java.io.File

/**
 * Navegación dentro de Ajustes: la lista de secciones y sus subpantallas.
 *
 * El `when` es exhaustivo: si mañana aparece una ruta nueva en `SettingsRoute` y no
 * se le da pantalla, no compila.
 */
@Composable
fun SettingsNavigation(
    container: AppContainer,
    currentRoute: SettingsRoute?,
    onRouteChange: (SettingsRoute?) -> Unit,
) {
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()
    val noBrowser = context.getString(R.string.err_no_browser)
    val settingsVm = remember {
        SettingsViewModel(container.appSettings) {
            StorageSizes.read(
                configsDir = File(container.appContext.filesDir, "configs"),
                cacheDir = container.appContext.cacheDir,
            ).totalBytes
        }
    }

    AnimatedContent(
        targetState = currentRoute,
        // Entrar a una subpantalla y volver a la lista no tenia transicion:
        // el contenido cambiaba de golpe. Entra desde la derecha, vuelve
        // desde la izquierda; con movimiento reducido, sin animacion.
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val sentido = if (initialState == null) 1 else -1
                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 8 * sentido }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 8 * sentido })
            }
        },
        label = "settingsRoute",
    ) { route ->
        when (route) {
            null -> SettingsScreen(
                viewModel = settingsVm,
                onSectionClick = onRouteChange,
                version = container.currentVersion,
                onReportProblem = {
                    openExternalLink(
                        context,
                        context.getString(R.string.link_telegram_group),
                        noBrowser,
                    )
                },
                onInviteFriends = {
                    shareApp(context, context.getString(R.string.settings_more_invite_message))
                },
            )

            SettingsRoute.Appearance -> AppearanceRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Security -> SecurityRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Notifications -> NotificationsRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.TrafficBubble -> TrafficBubbleRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Backup -> BackupRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Storage -> StorageRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Diagnosis -> DiagnosticsRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.HomeScreen -> HomeScreenSettingsRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Updates -> UpdatesRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Routes -> RoutesRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.AdBlock -> AdBlockRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.About -> AboutScreen(
                version = container.currentVersion,
                onOpenCompany = {
                    openExternalLink(
                        context,
                        context.getString(R.string.link_github_profile),
                        noBrowser,
                    )
                },
                onOpenRate = {
                    openExternalLink(
                        context,
                        context.getString(R.string.link_github_repo),
                        noBrowser,
                    )
                },
                onOpenTelegramGroup = {
                    openExternalLink(
                        context,
                        context.getString(R.string.link_telegram_group),
                        noBrowser,
                    )
                },
                onOpenTelegramChannel = {
                    openExternalLink(
                        context,
                        context.getString(R.string.link_telegram_channel),
                        noBrowser,
                    )
                },
                onBack = { onRouteChange(null) },
            )

            SettingsRoute.Account -> AccountRoute(
                container = container,
                onBack = { onRouteChange(null) },
            )
        }
    }
}

/** «Invitar amigos»: comparte el enlace de la última release por cualquier app del sistema. */
private fun shareApp(context: Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(Intent.createChooser(intent, null))
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Más", "No se encontró ninguna app para compartir el enlace")
    }
}
