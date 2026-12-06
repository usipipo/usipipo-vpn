package com.usipipo.vpn.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.usipipo.vpn.AppContainer
import com.usipipo.vpn.R
import com.usipipo.vpn.data.emptyDir
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.domain.TunnelState
import com.usipipo.vpn.ui.components.UsipipoBottomBar
import com.usipipo.vpn.ui.configs.ConfigsScreen
import com.usipipo.vpn.ui.settings.SettingsRoute
import com.usipipo.vpn.ui.settings.SettingsScreen
import com.usipipo.vpn.ui.settings.SettingsViewModel
import com.usipipo.vpn.ui.settings.homescreen.HomeScreenSettingsRoute
import com.usipipo.vpn.ui.settings.homescreen.HomeScreenSettingsViewModel
import com.usipipo.vpn.ui.settings.routes.RoutesRoute
import com.usipipo.vpn.ui.settings.routes.RoutesViewModel
import com.usipipo.vpn.ui.settings.updates.UpdatesRoute
import com.usipipo.vpn.ui.settings.updates.UpdatesViewModel
import com.usipipo.vpn.ui.settings.adblock.AdBlockRoute
import com.usipipo.vpn.ui.settings.adblock.AdBlockViewModel
import com.usipipo.vpn.ui.settings.about.AboutScreen
import com.usipipo.vpn.ui.settings.storage.StorageRoute
import com.usipipo.vpn.ui.settings.storage.StorageSizes
import com.usipipo.vpn.ui.settings.storage.StorageViewModel
import com.usipipo.vpn.ui.settings.appearance.AppearanceRoute
import com.usipipo.vpn.ui.settings.appearance.AppearanceViewModel
import com.usipipo.vpn.ui.settings.backup.BackupRoute
import com.usipipo.vpn.ui.settings.backup.BackupViewModel
import com.usipipo.vpn.ui.settings.bubble.TrafficBubbleRoute
import com.usipipo.vpn.ui.settings.bubble.TrafficBubbleViewModel
import com.usipipo.vpn.ui.settings.notifications.NotificationsRoute
import com.usipipo.vpn.ui.settings.notifications.NotificationsViewModel
import com.usipipo.vpn.ui.settings.security.SecurityRoute
import com.usipipo.vpn.ui.settings.security.SecurityViewModel
import com.usipipo.vpn.ui.details.CountryPingViewModel
import com.usipipo.vpn.ui.details.DetailsScreen
import com.usipipo.vpn.ui.details.StatsViewModel
import com.usipipo.vpn.ui.home.HomeScreen
import com.usipipo.vpn.ui.home.HomeViewModel
import com.usipipo.vpn.ui.importer.ImportScreen
import com.usipipo.vpn.ui.importer.ImportViewModel
import com.usipipo.vpn.ui.nav.MainTab
import com.usipipo.vpn.ui.nav.backTarget
import com.usipipo.vpn.ui.theme.rememberReduceMotion
import com.usipipo.vpn.ui.update.UpdateDialog
import com.usipipo.vpn.update.UpdateFlow
import com.usipipo.vpn.update.UpdatePhase
import com.usipipo.vpn.update.UpdateStatus
import java.io.File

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

    val settingsVm = remember {
        SettingsViewModel(container.appSettings) {
            StorageSizes.read(
                configsDir = File(container.appContext.filesDir, "configs"),
                cacheDir = container.appContext.cacheDir,
            ).totalBytes
        }
    }

    // Subpantalla de Ajustes abierta (null = se está en la lista de secciones).
    var settingsRoute by rememberSaveable { mutableStateOf<SettingsRoute?>(null) }

    BackHandler(enabled = backTarget(tab) != null) {
        backTarget(tab)?.let { tab = it }
    }
    BackHandler(enabled = showDetails) { showDetails = false }
    BackHandler(enabled = settingsRoute != null) { settingsRoute = null }

    val reduceMotion = rememberReduceMotion()
    val noBrowser = context.getString(R.string.err_no_browser)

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
                    MainTab.Home -> {
                        val homeVm = homeViewModel(container)
                        val stats by statsViewModel(container).ui.collectAsStateWithLifecycle()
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
                                onClose = { showDetails = false },
                                onDisconnect = { homeVm.disconnect() },
                                onRename = { name -> homeVm.rename(activeId.orEmpty(), name) },
                            )
                        } else {
                            HomeScreen(
                                vm = homeVm,
                                stats = stats,
                                onImport = { tab = MainTab.Import },
                                onOpenProfiles = { tab = MainTab.Profiles },
                                onOpenDetails = { showDetails = true },
                            )
                        }
                    }

                    MainTab.Settings -> AnimatedContent(
                        targetState = settingsRoute,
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
                        if (route == null) {
                            SettingsScreen(
                                viewModel = settingsVm,
                                // Cada sección se activa en la fase que la implementa:
                                // hasta entonces tocar su fila no lleva a ninguna parte.
                                onSectionClick = { clicked ->
                                    if (clicked == SettingsRoute.Appearance ||
                                        clicked == SettingsRoute.Security ||
                                        clicked == SettingsRoute.Notifications ||
                                        clicked == SettingsRoute.TrafficBubble ||
                                        clicked == SettingsRoute.Backup ||
                                        clicked == SettingsRoute.Storage ||
                                        clicked == SettingsRoute.HomeScreen ||
                                        clicked == SettingsRoute.Updates ||
                                        clicked == SettingsRoute.Routes ||
                                        clicked == SettingsRoute.AdBlock ||
                                        clicked == SettingsRoute.About
                                    ) {
                                        settingsRoute = clicked
                                    }
                                },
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
                        } else if (route == SettingsRoute.Appearance) {
                            AppearanceRoute(
                                viewModel = appearanceViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Security) {
                            SecurityRoute(
                                viewModel = securityViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Notifications) {
                            NotificationsRoute(
                                viewModel = notificationsViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.TrafficBubble) {
                            TrafficBubbleRoute(
                                viewModel = trafficBubbleViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Backup) {
                            BackupRoute(
                                viewModel = backupViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Storage) {
                            StorageRoute(
                                viewModel = storageViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.HomeScreen) {
                            HomeScreenSettingsRoute(
                                viewModel = homeScreenSettingsViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Updates) {
                            UpdatesRoute(
                                viewModel = updatesViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.Routes) {
                            RoutesRoute(
                                viewModel = routesViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.AdBlock) {
                            AdBlockRoute(
                                viewModel = adBlockViewModel(container),
                                onBack = { settingsRoute = null },
                            )
                        } else if (route == SettingsRoute.About) {
                            AboutScreen(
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
                                onBack = { settingsRoute = null },
                            )
                        }
                    }

                    MainTab.Profiles -> ConfigsScreen(
                        vm = homeViewModel(container),
                        onImport = { tab = MainTab.Import },
                    )

                    MainTab.Import -> ImportScreen(
                        vm = importViewModel(container),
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

@Composable
private fun statsViewModel(container: AppContainer): StatsViewModel = viewModel(
    factory = viewModelFactory {
        initializer { StatsViewModel(container.configStore, container.tunnelManager) }
    },
)

@Composable
private fun appearanceViewModel(container: AppContainer): AppearanceViewModel = viewModel(
    factory = viewModelFactory {
        initializer { AppearanceViewModel(container.appSettings) }
    },
)

@Composable
private fun securityViewModel(container: AppContainer): SecurityViewModel = viewModel(
    factory = viewModelFactory {
        initializer { SecurityViewModel(container.appSettings) }
    },
)

/**
 * El permiso de notificaciones lo decide el sistema: se lee al construir el estado
 * y al volver a la app, no se guarda en ajustes.
 */
@Composable
private fun notificationsViewModel(container: AppContainer): NotificationsViewModel = viewModel(
    factory = viewModelFactory {
        initializer {
            NotificationsViewModel(container.appSettings) {
                ContextCompat.checkSelfPermission(
                    container.appContext,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    },
)

/**
 * El permiso de superposición lo concede el sistema (API 23+): se lee al construir
 * el estado y al volver a la app, no se guarda en ajustes.
 */
@Composable
private fun trafficBubbleViewModel(container: AppContainer): TrafficBubbleViewModel = viewModel(
    factory = viewModelFactory {
        initializer {
            TrafficBubbleViewModel(container.appSettings) {
                Settings.canDrawOverlays(container.appContext)
            }
        }
    },
)

@Composable
private fun backupViewModel(container: AppContainer): BackupViewModel = viewModel(
    factory = viewModelFactory {
        initializer { BackupViewModel(container.configStore, container.appSettings) }
    },
)

/**
 * Almacenamiento: el tamaño se mide al entrar, no en vivo. El registro y la caché
 * cambian cuando el usuario los borra, y eso ya refresca el resumen.
 */
@Composable
private fun homeScreenSettingsViewModel(container: AppContainer): HomeScreenSettingsViewModel = viewModel(
    factory = viewModelFactory {
        initializer { HomeScreenSettingsViewModel(container.appSettings) }
    },
)

@Composable
private fun routesViewModel(container: AppContainer): RoutesViewModel = viewModel(
    factory = viewModelFactory {
        initializer { RoutesViewModel(container.appSettings) }
    },
)

/**
 * Actualizaciones: la comprobación entra por constructor para que el ViewModel no
 * dependa de Android.
 */
@Composable
private fun updatesViewModel(container: AppContainer): UpdatesViewModel = viewModel(
    factory = viewModelFactory {
        initializer {
            UpdatesViewModel(
                appSettings = container.appSettings,
                stateStore = container.updateStateStore,
                currentVersion = container.currentVersion,
                checkForUpdates = { container.checkForUpdates(force = true) },
            )
        }
    },
)

@Composable
private fun adBlockViewModel(container: AppContainer): AdBlockViewModel = viewModel(
    factory = viewModelFactory {
        initializer { AdBlockViewModel(container.appSettings) }
    },
)

@Composable
private fun storageViewModel(container: AppContainer): StorageViewModel = viewModel(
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

@Composable
private fun homeViewModel(container: AppContainer): HomeViewModel = viewModel(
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

@Composable
private fun countryPingViewModel(container: AppContainer): CountryPingViewModel = viewModel(
    factory = viewModelFactory {
        initializer {
            CountryPingViewModel(
                store = container.configStore,
                tunnelManager = container.tunnelManager,
                countryRepository = container.countryRepository,
                pingRepository = container.pingRepository,
            )
        }
    },
)

@Composable
private fun importViewModel(container: AppContainer): ImportViewModel = viewModel(
    factory = viewModelFactory {
        initializer { ImportViewModel(container.configImporter, container.configStore) }
    },
)
