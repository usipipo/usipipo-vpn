package com.usipipo.vpn.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.R
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.ui.components.UsipipoBottomBar
import com.usipipo.vpn.ui.configs.ConfigsRoute
import com.usipipo.vpn.ui.details.countryPingViewModel
import com.usipipo.vpn.ui.home.HomeRoute
import com.usipipo.vpn.ui.importer.ImportRoute
import com.usipipo.vpn.ui.nav.MainTab
import com.usipipo.vpn.ui.nav.backTarget
import com.usipipo.vpn.ui.settings.SettingsNavigation
import com.usipipo.vpn.ui.settings.SettingsRoute
import com.usipipo.vpn.ui.theme.rememberReduceMotion
import com.usipipo.vpn.ui.update.UpdateDialog
import com.usipipo.vpn.update.UpdateFlow
import com.usipipo.vpn.update.UpdatePhase
import com.usipipo.vpn.update.UpdateStatus

/** Navegación por pestañas con barra inferior. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsipipoRoot(
    container: AppContainer,
    initialTab: MainTab = MainTab.Home,
    initialShowDetails: Boolean = false,
) {
    var tab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var showDetails by rememberSaveable(initialShowDetails) { mutableStateOf(initialShowDetails) }
    val updateStatus by container.updateStatus.collectAsStateWithLifecycle()
    val updatePhase by UpdateFlow.phase.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Vive a nivel raiz: la consulta de pais ocurre al conectar, no solo al abrir Detalles.
    val countryPingVm = countryPingViewModel(container)

    // El ping solo corre con la app en primer plano: en segundo plano consume bateria
    // y consulta un tunel que puede no estar activo. La geolocalizacion del endpoint
    // tambien: solo se consulta en primer plano (y si el tunel ya estaba conectado,
    // la consulta espera a que la app vuelva a primer plano).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    countryPingVm.setAppForeground(true)
                    countryPingVm.setDetailsVisible(showDetails)
                }
                Lifecycle.Event.ON_STOP -> {
                    countryPingVm.setAppForeground(false)
                    countryPingVm.setDetailsVisible(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Versión cuya ventana ya se cerró (descarte o descarga): no reaparece.
    var handledUpdate by rememberSaveable { mutableStateOf<String?>(null) }

    // Subpantalla de Ajustes abierta (null = se está en la lista de secciones).
    var settingsRoute by rememberSaveable { mutableStateOf<SettingsRoute?>(null) }

    BackHandler(enabled = backTarget(tab) != null) {
        backTarget(tab)?.let { tab = it }
    }
    BackHandler(enabled = showDetails) { showDetails = false }
    BackHandler(enabled = settingsRoute != null) { settingsRoute = null }

    val reduceMotion = rememberReduceMotion()

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
        ) {
            AnimatedContent(
                targetState = tab,
                // Sin weight(1f) cada pantalla, que usa fillMaxSize(), se come todo el
                // alto de la columna y la barra inferior se queda con altura cero.
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    if (reduceMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(animationSpec = tween(durationMillis = 250)) togetherWith
                            fadeOut(animationSpec = tween(durationMillis = 250))
                    }
                },
                label = "tab",
            ) { target ->
                when (target) {
                    MainTab.Home -> HomeRoute(
                        container = container,
                        countryPingVm = countryPingVm,
                        showDetails = showDetails,
                        onOpenDetails = { showDetails = true },
                        onCloseDetails = { showDetails = false },
                        onImport = { tab = MainTab.Import },
                        onOpenProfiles = { tab = MainTab.Profiles },
                    )

                    MainTab.Settings -> SettingsNavigation(
                        container = container,
                        currentRoute = settingsRoute,
                        onRouteChange = { settingsRoute = it },
                    )

                    MainTab.Profiles -> ConfigsRoute(
                        container = container,
                        onImport = { tab = MainTab.Import },
                    )

                    MainTab.Import -> ImportRoute(
                        container = container,
                        onDone = { tab = MainTab.Home },
                    )
                }
            }

            // En una subpantalla de Ajustes se oculta la barra inferior: es el patrón
            // de "más opciones" de los ajustes del sistema.
            if (!WindowInsets.isImeVisible && settingsRoute == null) {
                UsipipoBottomBar(
                    tab = tab,
                    onTabClick = {
                        tab = it
                        showDetails = false
                    },
                )
            }
        }
    }

    val available = updateStatus as? UpdateStatus.UpdateAvailable

    // Aviso de actualización disponible, además del diálogo. Al tocar el aviso se abre
    // la app; el diálogo aparece solo porque el estado de actualización sigue vigente.
    LaunchedEffect(available) {
        val aviso = available ?: return@LaunchedEffect
        container.notificationsManager.publishUpdateAvailable(aviso.info.version.toString())
    }

    // El diálogo sigue visible mientras haya una actualización en curso (descarga, permiso o
    // error), aunque el usuario ya lo hubiera cerrado antes.
    if (available != null && (handledUpdate != available.info.version.toString() || updatePhase != UpdatePhase.Idle)) {
        val runner = container.updateRunner
        UpdateDialog(
            info = available.info,
            phase = updatePhase,
            onUpdate = { runner.start(available.info) },
            onBrowser = {
                // Abrir la página también cierra la ventana: no se pospone la versión (R12 solo
                // pospone con «Más tarde»), pero al volver del navegador no reaparece.
                handledUpdate = available.info.version.toString()
                runner.reset()
                openRelease(context, available.info.htmlUrl)
            },
            onPostpone = { container.postponeUpdate(available.info.version) },
            onDismiss = {
                handledUpdate = available.info.version.toString()
                runner.reset()
            },
            onCancel = runner::cancel,
            onOpenSettings = {
                openInstallPermissionSettings(context)
                // Al volver, el diálogo queda en reposo y basta pulsar «Actualizar» otra vez.
                runner.reset()
            },
        )
    }
}

/** Abre «Instalar apps desconocidas» de uSipipo VPN, la pantalla donde se concede el permiso. */
private fun openInstallPermissionSettings(context: Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
        )
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Actualizar", "No se pudo abrir el ajuste de instalar apps desconocidas", e)
    }
}

/** «Descargar con el navegador»: abre la release en el navegador. */
private fun openRelease(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Actualizar", context.getString(R.string.update_no_browser))
    }
}
