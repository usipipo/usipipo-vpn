package com.usipipo.vpn

import android.content.Context
import com.usipipo.vpn.data.ConfigImporter
import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.data.ConfigTextReader
import com.usipipo.vpn.data.EncryptedFileConfigStore
import com.usipipo.vpn.data.KeystoreCrypto
import com.usipipo.vpn.data.StorageWipe
import com.usipipo.vpn.data.UsipipoApiClient
import com.usipipo.vpn.data.UsipipoApiRepository
import com.usipipo.vpn.data.geo.CountryRepository
import com.usipipo.vpn.data.geo.GeoLocator
import com.usipipo.vpn.data.geo.IpinfoLiteClient
import com.usipipo.vpn.data.geo.IpwhoIsClient
import com.usipipo.vpn.data.geo.PingRepository
import com.usipipo.vpn.data.geo.ServerLocator
import com.usipipo.vpn.data.installedPackages
import com.usipipo.vpn.diagnostics.AppLog
import com.usipipo.vpn.notifications.NotificationsManager
import com.usipipo.vpn.diagnostics.DeviceInfo
import com.usipipo.vpn.diagnostics.DiagnosticsSettings
import com.usipipo.vpn.quickconnect.AndroidTunnelConnector
import com.usipipo.vpn.quickconnect.AndroidVpnPermissionChecker
import com.usipipo.vpn.quickconnect.QuickConnectController
import com.usipipo.vpn.quickconnect.TunnelConnector
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.tunnel.TunnelForegroundService
import com.usipipo.vpn.tunnel.TunnelManager
import com.usipipo.vpn.tunnel.WireGuardTunnelManager
import com.usipipo.vpn.update.ApkInstaller
import com.usipipo.vpn.update.ApkVerifier
import com.usipipo.vpn.update.GitHubReleaseSource
import com.usipipo.vpn.update.PrefsUpdateStateStore
import com.usipipo.vpn.update.UpdateChecker
import com.usipipo.vpn.update.UpdateDownloader
import com.usipipo.vpn.update.UpdateFlow
import com.usipipo.vpn.update.UpdateInstallRunner
import com.usipipo.vpn.update.UpdateStateStore
import com.usipipo.vpn.update.UpdateStatus
import com.usipipo.vpn.update.Version
import com.usipipo.vpn.widget.SharedPreferencesWidgetStateStore
import com.usipipo.vpn.widget.UsipipoTileService
import com.usipipo.vpn.widget.UsipipoWidgetRenderer
import com.usipipo.vpn.widget.WidgetUpdater
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Contenedor de dependencias manual: suficiente para una app de tres pantallas. */
class AppContainer(context: Context) {

    val appContext: Context = context.applicationContext
    internal val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val configStore: ConfigStore by lazy {
        EncryptedFileConfigStore(
            dir = File(appContext.filesDir, "configs"),
            crypto = KeystoreCrypto(),
        )
    }

    val configImporter: ConfigImporter by lazy { ConfigImporter() }

    val usipipoApiClient: UsipipoApiClient by lazy { UsipipoApiClient }

    /** Repositorio de la API de usipipo-ctrl: reusa el HttpClient compartido de [usipipoApiClient]. */
    val usipipoApiRepository: UsipipoApiRepository by lazy {
        UsipipoApiRepository(usipipoApiClient.client)
    }

    val diagnosticsSettings: DiagnosticsSettings by lazy { DiagnosticsSettings(appContext) }

    // Lazy: la librería nativa de WireGuard solo se carga cuando se necesita.
    val tunnelManager: TunnelManager by lazy { WireGuardTunnelManager(appContext, applicationScope) }

    val tunnelConnector: TunnelConnector by lazy {
        AndroidTunnelConnector { configId -> TunnelForegroundService.start(appContext, configId) }
    }

    val quickConnectController: QuickConnectController by lazy {
        QuickConnectController(
            store = configStore,
            tunnelManager = tunnelManager,
            permissionChecker = AndroidVpnPermissionChecker(appContext),
            scope = applicationScope,
            connector = tunnelConnector,
        )
    }

    /**
     * Mantiene el widget y el mosaico al día: redibuja solo cuando cambia el estado del túnel.
     */
    val widgetUpdater: WidgetUpdater by lazy {
        WidgetUpdater(
            scope = applicationScope,
            states = quickConnectController.state,
            renderWidget = { UsipipoWidgetRenderer(appContext).render(it) },
            refreshTile = { UsipipoTileService.requestRefresh(appContext) },
            store = SharedPreferencesWidgetStateStore(appContext),
        )
    }

    /**
     * Repositorio de geolocalización de país con caché de 30 días.
     *
     * Proveedor principal: IPinfo Lite (sin límite de cuota, con token). Respaldo:
     * ipwho.is (HTTPS sin token), que solo entra si el principal falla.
     */
    val countryRepository: CountryRepository by lazy {
        CountryRepository(
            configStore,
            GeoLocator(
                primary = IpinfoLiteClient(token = BuildConfig.IPINFO_TOKEN),
                fallback = IpwhoIsClient(),
            ),
        )
    }

    /** Repositorio de ping nativo con fallback a isReachable. */
    val pingRepository: PingRepository by lazy { PingRepository() }

    /** Posición del servidor conectado, solo para iluminar el mapa del Inicio. */
    val serverLocator: ServerLocator by lazy { ServerLocator(configStore) }

    val updateStateStore: UpdateStateStore by lazy { PrefsUpdateStateStore.create(appContext) }

    /** Ajustes globales de la app (tema, animaciones, paleta, …). */
    val appSettings: AppSettings by lazy { AppSettings.create(appContext) }

    /**
     * Borrado completo de los datos: caché y ajustes. Los nombres de los ficheros de
     * preferencias se conocen aquí, que es el único sitio que ve todas las dependencias.
     */
    private val storageWipe: StorageWipe by lazy {
        StorageWipe(
            cacheDir = appContext.cacheDir,
            prefsByName = { name -> appContext.getSharedPreferences(name, Context.MODE_PRIVATE) },
            prefNames = listOf(
                AppSettings.PREFS_NAME,
                DiagnosticsSettings.PREFS_NAME,
                PrefsUpdateStateStore.PREFS_NAME,
                SharedPreferencesWidgetStateStore.PREFERENCES_NAME,
            ),
        )
    }

    /**
     * Deja la app como recién instalada: ajustes, caché, registro y perfiles.
     *
     * Devuelve fallo si algo no se pudo borrar, y en ese caso no toca nada más: es
     * mejor una app a medias que una app que dice haber borrado y no lo hizo.
     */
    suspend fun wipeAll(): Result<Unit> {
        val borrado = storageWipe.run()
        if (borrado.isSuccess) {
            // El registro se trunca, no se borra el fichero: AppLog lo tiene abierto.
            AppLog.clear()
            // Los perfiles se borran por el almacén y no borrando el directorio: así
            // su estado en memoria queda coherente con lo que hay en disco.
            configStore.configs.value.forEach { configStore.remove(it.id) }
        }
        return borrado
    }

    /**
     * Avisos propios de la app: estado del túnel con tráfico, desconexión o fallo y
     * actualización disponible. No sustituye a la notificación del servicio en primer
     * plano, que Android exige mientras el túnel esté activo.
     */
    val notificationsManager: NotificationsManager by lazy {
        NotificationsManager(appContext, appSettings)
    }

    val updateChecker: UpdateChecker by lazy {
        UpdateChecker(source = GitHubReleaseSource(), store = updateStateStore)
    }

    /**
     * Actualiza la app desde dentro: descarga el APK del release, lo verifica y lo instala.
     * Publica sus etapas en [UpdateFlow.phase], que consume el diálogo de actualización.
     */
    val updateRunner: UpdateInstallRunner by lazy {
        val downloader = UpdateDownloader()
        UpdateInstallRunner(
            scope = applicationScope,
            phase = UpdateFlow.phase,
            canInstall = { appContext.packageManager.canRequestPackageInstalls() },
            destination = { File(appContext.cacheDir, "updates/uSipipo-VPN-v${it.version}.apk") },
            download = { url, dest, expected, onProgress -> downloader.download(url, dest, expected, onProgress) },
            verify = { file, sha256 -> ApkVerifier.verify(appContext, file, sha256) },
            install = { ApkInstaller.install(appContext, it) },
            log = { message, error ->
                if (error == null) AppLog.i(TAG_ACTUALIZAR, message) else AppLog.w(TAG_ACTUALIZAR, message, error)
            },
        )
    }

    /**
     * Lee los `.conf` listos para el túnel, con las apps excluidas ya inyectadas.
     * Es el único punto donde se prepara el texto antes de conectarlo.
     */
    val configTextReader: ConfigTextReader by lazy {
        ConfigTextReader(configStore, appSettings, installedPackages = { installedPackages(appContext) })
    }

    private val _updateStatus = MutableStateFlow<UpdateStatus>(UpdateStatus.UpToDate)
    val updateStatus: StateFlow<UpdateStatus> = _updateStatus.asStateFlow()

    /** La versión que ve el sistema; si falta o está mal formada, la de la compilación. */
    val currentVersion: String by lazy { readVersionName() }

    /** Comprobación automática del arranque: la frena el throttle de 24 h del store. */
    fun checkForUpdatesOnStartup() {
        applicationScope.launch { checkForUpdates(force = false) }
    }

    /** Arranca el actualizador del widget y del mosaico (idempotente). */
    fun startWidgetUpdater() {
        widgetUpdater.start()
    }

    /** Devuelve el resultado para que la pantalla que la pidió pueda mostrarlo. */
    suspend fun checkForUpdates(force: Boolean = false): UpdateStatus {
        val status = try {
            updateChecker.check(currentVersion, force)
        } catch (e: CancellationException) {
            // Cancelar el job no es un fallo: se propaga sin tocar el estado.
            throw e
        } catch (e: Exception) {
            AppLog.w(TAG_ACTUALIZAR, "La comprobación de actualizaciones falló", e)
            UpdateStatus.Failed
        }
        _updateStatus.value = status
        return status
    }

    /** «Más tarde»: no se vuelve a avisar de esta versión concreta. */
    fun postponeUpdate(version: Version) {
        applicationScope.launch { updateStateStore.skippedVersion = version.toString() }
        _updateStatus.value = UpdateStatus.Postponed
    }

    /**
     * La versión que ve el sistema, la misma lectura que publica [DeviceInfo] en el registro
     * de arranque; si falta o está mal formada, se usa la versión con la que se compiló la
     * app (R9 y §6). Si tampoco es utilizable, lo descarta el checker sin crash.
     */
    private fun readVersionName(): String {
        val delSistema = DeviceInfo.collect(appContext).versionName
        return delSistema.takeIf { Version.parse(it) != null } ?: BuildConfig.VERSION_NAME
    }

    private companion object {
        const val TAG_ACTUALIZAR = "Actualizar"
    }
}
