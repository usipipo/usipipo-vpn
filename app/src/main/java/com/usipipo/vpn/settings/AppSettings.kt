package com.usipipo.vpn.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Fachada tipada sobre SharedPreferences para los ajustes globales de la app.
 *
 * Cada módulo administra su propio dominio del archivo `usipipo_settings` y expone
 * sus propios getters/setters; esta fachada compone los módulos y mantiene la firma
 * de contrato original (`create`, constructor, `PREFS_NAME`, `changedKeys`, `observe`).
 *
 * Los cambios se exponen como [changedKeys]: un flujo con la clave de la preferencia
 * que cambió, para que la UI reaccione en vivo sin recargar la app.
 */
class AppSettings(private val prefs: SharedPreferences) {

    private val theme = AppSettingsTheme(prefs)
    private val notifications = AppSettingsNotifications(prefs)
    private val routes = AppSettingsRoutes(prefs)
    private val auth = AppSettingsAuth(prefs)
    private val widget = AppSettingsWidget(prefs)
    private val backup = AppSettingsBackup(prefs)
    private val adBlock = AppSettingsAdBlock(prefs)
    private val excludedAppsModule = AppSettingsExcludedApps(prefs)
    private val security = AppSettingsSecurity(prefs)
    private val updates = AppSettingsUpdates(prefs)

    /**
     * Emite la clave de cada preferencia que se modifica. El buffer extra permite
     * notificar sin suspenderse: los cambios llegan desde el listener de Android,
     * que no es un contexto de corrutina.
     */
    private val changes = MutableSharedFlow<String>(extraBufferCapacity = 16)

    /** Flujo con la clave de cada preferencia modificada. */
    val changedKeys: Flow<String> = changes.asSharedFlow()

    /**
     * Flujo del estado derivado de los ajustes: emite [read] al suscribirse y cada vez que
     * cambia cualquier preferencia, sin repetir valores iguales.
     *
     * A diferencia de [changedKeys] (sin repeticion, asi que un cambio que llega antes de
     * suscribirse se pierde) este flujo registra su propio listener ANTES de leer el valor
     * inicial y lo retiene mientras haya colector. Los interruptores se quedaban sin
     * actualizar en pantalla aunque el ajuste si se guardaba; las pantallas deben usar
     * este flujo y no escuchar [changedKeys] para pintar su estado.
     */
    fun <T> observe(read: () -> T): Flow<T> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(read())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(read())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.conflate().distinctUntilChanged()

    /**
     * SharedPreferences guarda sus listeners con referencia DEBIL. Una lambda anonima
     * pasada directamente a `registerOnSharedPreferenceChangeListener` no la retiene
     * nadie, el recolector la elimina y [changedKeys] deja de emitir: el tema y la paleta
     * dejaban de aplicarse en vivo hasta reiniciar la app. Por eso vive en un campo.
     */
    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key != null) {
            changes.tryEmit(key)
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    var themeMode: String
        get() = theme.themeMode
        set(value) { theme.themeMode = value }

    var animationsEnabled: Boolean
        get() = theme.animationsEnabled
        set(value) { theme.animationsEnabled = value }

    var palette: String
        get() = theme.palette
        set(value) { theme.palette = value }

    var dynamicColor: Boolean
        get() = theme.dynamicColor
        set(value) { theme.dynamicColor = value }

    var biometricEnabled: Boolean
        get() = security.biometricEnabled
        set(value) { security.biometricEnabled = value }

    var excludedApps: String
        get() = excludedAppsModule.excludedApps
        set(value) { excludedAppsModule.excludedApps = value }

    var notificationsEnabled: Boolean
        get() = notifications.notificationsEnabled
        set(value) { notifications.notificationsEnabled = value }

    var notificationTraffic: Boolean
        get() = notifications.notificationTraffic
        set(value) { notifications.notificationTraffic = value }

    var notificationDisconnect: Boolean
        get() = notifications.notificationDisconnect
        set(value) { notifications.notificationDisconnect = value }

    var notificationUpdates: Boolean
        get() = notifications.notificationUpdates
        set(value) { notifications.notificationUpdates = value }

    var bubbleEnabled: Boolean
        get() = widget.bubbleEnabled
        set(value) { widget.bubbleEnabled = value }

    var bubbleX: Float
        get() = widget.bubbleX
        set(value) { widget.bubbleX = value }

    var bubbleY: Float
        get() = widget.bubbleY
        set(value) { widget.bubbleY = value }

    var backupLastAt: Long
        get() = backup.backupLastAt
        set(value) { backup.backupLastAt = value }

    var widgetShowCountry: Boolean
        get() = widget.widgetShowCountry
        set(value) { widget.widgetShowCountry = value }

    var updateAutoCheck: Boolean
        get() = updates.updateAutoCheck
        set(value) { updates.updateAutoCheck = value }

    var authToken: String
        get() = auth.authToken
        set(value) { auth.authToken = value }

    var authEmail: String
        get() = auth.authEmail
        set(value) { auth.authEmail = value }

    var authPlan: String
        get() = auth.authPlan
        set(value) { auth.authPlan = value }

    /** Borra token, email y plan de sesión (cierre de sesión). */
    fun clearAuth() = auth.clearAuth()

    var routesMode: String
        get() = routes.routesMode
        set(value) { routes.routesMode = value }

    var routesEntries: String
        get() = routes.routesEntries
        set(value) { routes.routesEntries = value }

    var adBlockPreset: String
        get() = adBlock.adBlockPreset
        set(value) { adBlock.adBlockPreset = value }

    companion object {
        const val KEY_THEME_MODE: String = "theme_mode"
        const val KEY_ANIMATIONS_ENABLED: String = "animations_enabled"
        const val KEY_PALETTE: String = "palette"
        const val KEY_DYNAMIC_COLOR: String = "dynamic_color"
        const val KEY_BIOMETRIC_ENABLED: String = "biometric_enabled"
        const val KEY_EXCLUDED_APPS: String = "excluded_apps"
        const val KEY_NOTIFICATIONS_ENABLED: String = "notifications_enabled"
        const val KEY_NOTIFICATION_TRAFFIC: String = "notification_traffic"
        const val KEY_NOTIFICATION_DISCONNECT: String = "notification_disconnect"
        const val KEY_NOTIFICATION_UPDATES: String = "notification_updates"
        const val KEY_BUBBLE_ENABLED: String = "bubble_enabled"
        const val KEY_BUBBLE_X: String = "bubble_x"
        const val KEY_BUBBLE_Y: String = "bubble_y"
        const val KEY_BACKUP_LAST_AT: String = "backup_last_at"
        const val KEY_WIDGET_SHOW_COUNTRY: String = "widget_show_country"
        const val KEY_UPDATE_AUTO_CHECK: String = "update_auto_check"
        const val KEY_ROUTES_MODE: String = "routes_mode"
        const val KEY_ROUTES_ENTRIES: String = "routes_entries"
        const val KEY_AD_BLOCK_PRESET: String = "ad_block_preset"

        /** Clave del JWT de sesión de usipipo-ctrl. */
        const val KEY_AUTH_TOKEN: String = "auth_token"
        /** Clave del email del usuario autenticado. */
        const val KEY_AUTH_EMAIL: String = "auth_email"
        /** Clave del plan de suscripción ("free" / "paid"). */
        const val KEY_AUTH_PLAN: String = "auth_plan"

        /**
         * Visible fuera de la clase porque [com.usipipo.vpn.AppContainer] borra este
         * fichero entero al dejar la app como recién instalada.
         */
        const val PREFS_NAME = "usipipo_settings"

        fun create(context: Context): AppSettings =
            AppSettings(context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))
    }
}
