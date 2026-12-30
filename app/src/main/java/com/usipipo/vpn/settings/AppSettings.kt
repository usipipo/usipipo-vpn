package com.usipipo.vpn.settings

import android.content.Context
import android.content.SharedPreferences
import com.usipipo.vpn.settings.AppSettingsAdBlock
import com.usipipo.vpn.settings.AppSettingsAuth
import com.usipipo.vpn.settings.AppSettingsBackup
import com.usipipo.vpn.settings.AppSettingsExcludedApps
import com.usipipo.vpn.settings.AppSettingsNotifications
import com.usipipo.vpn.settings.AppSettingsRoutes
import com.usipipo.vpn.settings.AppSettingsTheme
import com.usipipo.vpn.settings.AppSettingsWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.distinct

/**
 * Fachada que compone todos los módulos de preferencias.
 *
 * Cada módulo administra su propio dominio de SharedPreferences y expone
 * su propio [changedKeys] Flow. La UI suscribe solo a los que necesita.
 *
 * Este archivo mantiene la firma de contrato original (`create`, `init`,
 * `PREFS_NAME`) para no romper llamadas existentes.
 */
object AppSettings {

    /** Nombre del archivo de preferencias compartidas. */
    const val PREFS_NAME = "usipipo_settings"

    /** Módulo de tema (modo, paleta, animaciones, color dinámico). */
    lateinit var theme: AppSettingsTheme
    /** Módulo de notificaciones (3 canales). */
    lateinit var notifications: AppSettingsNotifications
    /** Módulo de rutas (modo CIDR, entradas). */
    lateinit var routes: AppSettingsRoutes
    /** Módulo de autenticación (token, email, plan). */
    lateinit var auth: AppSettingsAuth
    /** Módulo de widget y burbuja. */
    lateinit var widget: AppSettingsWidget
    /** Módulo de backup. */
    lateinit var backup: AppSettingsBackup
    /** Módulo de adBlock. */
    lateinit var adBlock: AppSettingsAdBlock
    /** Módulo de apps excluidas. */
    lateinit var excludedApps: AppSettingsExcludedApps

    /** SharedPreferences instance — inyectado por [create]. */
    @Volatile
    private var sharedPrefs: SharedPreferences? = null

    /**
     * Crea una instancia atada a las preferencias de la app.
     *
     * Cada módulo recibe el mismo [SharedPreferences] para que sus lecturas/
     * escrituras coexistan en el archivo `usipipo_settings` sin conflictos.
     */
    fun create(context: Context) {
        sharedPrefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Re-asignar módulos con la instancia real
        theme = AppSettingsTheme(sharedPrefs!!
        notifications = AppSettingsNotifications(sharedPrefs!!
        routes = AppSettingsRoutes(sharedPrefs!!
        auth = AppSettingsAuth(sharedPrefs!!
        widget = AppSettingsWidget(sharedPrefs!!
        backup = AppSettingsBackup(sharedPrefs!!
        adBlock = AppSettingsAdBlock(sharedPrefs!!
        excludedApps = AppSettingsExcludedApps(sharedPrefs!!
    }

    /** Delegado a [theme]. */
    var themeMode: String
        get() = theme.themeMode
        set(v) = theme.themeMode = v

    /** Delegado a [theme]. */
    var animationsEnabled: Boolean
        get() = theme.animationsEnabled
        set(v) = theme.animationsEnabled = v

    /** Delegado a [theme]. */
    var palette: String
        get() = theme.palette
        set(v) = theme.palette = v

    /** Delegado a [theme]. */
    var dynamicColor: Boolean
        get() = theme.dynamicColor
        set(v) = theme.dynamicColor = v

    /** Delegado a [notifications]. */
    var notificationsEnabled: Boolean
        get() = notifications.notificationsEnabled
        set(v) = notifications.notificationsEnabled = v

    /** Delegado a [notifications]. */
    var notificationTraffic: Boolean
        get() = notifications.notificationTraffic
        set(v) = notifications.notificationTraffic = v

    /** Delegado a [notifications]. */
    var notificationDisconnect: Boolean
        get() = notifications.notificationDisconnect
        set(v) = notifications.notificationDisconnect = v

    /** Delegado a [notifications]. */
    var notificationUpdates: Boolean
        get() = notifications.notificationUpdates
        set(v) = notifications.notificationUpdates = v

    /** Delegado a [routes]. */
    var routesMode: String
        get() = routes.routesMode
        set(v) = routes.routesMode = v

    /** Delegado a [routes]. */
    var routesEntries: String
        get() = routes.routesEntries
        set(v) = routes.routesEntries = v

    /** Delegado a [auth]. */
    var authToken: String
        get() = auth.authToken
        set(v) = auth.authToken = v

    /** Delegado a [auth]. */
    var authEmail: String
        get() = auth.authEmail
        set(v) = auth.authEmail = v

    /** Delegado a [auth]. */
    var authPlan: String
        get() = auth.authPlan
        set(v) = auth.authPlan = v

    /** Delegado a [auth]. */
    fun clearAuth() = auth.clearAuth()

    /** Delegado a [widget]. */
    var bubbleEnabled: Boolean
        get() = widget.bubbleEnabled
        set(v) = widget.bubbleEnabled = v

    /** Delegado a [widget]. */
    var bubbleX: Float
        get() = widget.bubbleX
        set(v) = widget.bubbleX = v

    /** Delegado a [widget]. */
    var bubbleY: Float
        get() = widget.bubbleY
        set(v) = widget.bubbleY = v

    /** Delegado a [widget]. */
    var widgetShowCountry: Boolean
        get() = widget.widgetShowCountry
        set(v) = widget.widgetShowCountry = v

    /** Delegado a [backup]. */
    var backupLastAt: Long
        get() = backup.backupLastAt
        set(v) = backup.backupLastAt = v

    /** Delegado a [adBlock]. */
    var adBlockPreset: String
        get() = adBlock.adBlockPreset
        set(v) = adBlock.adBlockPreset = v

    /** Delegado a [excludedApps]. */
    var excludedApps: String
        get() = excludedApps.excludedApps
        set(v) = excludedApps.excludedApps = v

    /** Observa todos los cambios de todas las preferencias.
     *
     * Cada módulo emite su propia clave por [changedKeys]; este flujo
     * combina los siete flujos en uno solo para comodidad de la UI.
     */
    val allChangedKeys: Flow<Set<String>>
        get() = merge(
            theme.changedKeys,
            notifications.changedKeys,
            routes.changedKeys,
            auth.changedKeys,
            widget.changedKeys,
            backup.changedKeys,
            adBlock.changedKeys,
            excludedApps.changedKeys
        ).distinct()
}
