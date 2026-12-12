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
 * Fachada tipada sobre SharedPreferences para los ajustes globales de la app
 * (tema, animaciones, paleta, …).
 *
 * Cada getter tiene su valor por defecto explícito, igual que
 * [PrefsUpdateStateStore] para las actualizaciones. Las preferencias viven en
 * el archivo `usipipo_settings` (MODE_PRIVATE, área privada de la app).
 *
 * Los cambios se exponen como [changedKeys]: un flujo con la clave de la
 * preferencia que cambió, para que la UI reaccione en vivo (por ejemplo, al
 * cambiar el tema) sin recargar la app.
 */
class AppSettings(private val prefs: SharedPreferences) {

    /**
     * Emite la clave de cada preferencia que se modifica. El buffer extra
     * permite notificar sin suspenderse: los cambios llegan desde el listener
     * de Android, que no es un contexto de corrutina.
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

    /** Sistema / Claro / Oscuro. Por defecto sigue el sistema. */
    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, DEFAULT_THEME_MODE) ?: DEFAULT_THEME_MODE
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    /** Si las animaciones y transiciones de la app están activas. */
    var animationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_ANIMATIONS_ENABLED, DEFAULT_ANIMATIONS_ENABLED)
        set(value) = prefs.edit().putBoolean(KEY_ANIMATIONS_ENABLED, value).apply()

    /** Paleta de color activa. */
    var palette: String
        get() = prefs.getString(KEY_PALETTE, DEFAULT_PALETTE) ?: DEFAULT_PALETTE
        set(value) = prefs.edit().putString(KEY_PALETTE, value).apply()

    /**
     * Si la app toma los colores del fondo de pantalla (Material You). Solo tiene efecto en
     * Android 12 o superior; en versiones anteriores se ignora.
     */
    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, DEFAULT_DYNAMIC_COLOR)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    /** Si el acceso a la app se protege con biometría. */
    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, DEFAULT_BIOMETRIC_ENABLED)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, value).apply()

    /** Paquetes excluidos del túnel, en texto (`com.app`, `com.otra`). Lista global. */
    var excludedApps: String
        get() = prefs.getString(KEY_EXCLUDED_APPS, DEFAULT_EXCLUDED_APPS).orEmpty()
        set(value) = prefs.edit().putString(KEY_EXCLUDED_APPS, value).apply()

    /**
     * Interruptor general de avisos propios. No afecta a la notificación del
     * servicio en primer plano del túnel, que Android exige mientras esté activo.
     */
    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, DEFAULT_NOTIFICATIONS_ENABLED)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, value).apply()

    /** Aviso de estado del túnel con tráfico (canal «estado»). */
    var notificationTraffic: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_TRAFFIC, DEFAULT_NOTIFICATION_TRAFFIC)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATION_TRAFFIC, value).apply()

    /** Aviso de desconexión o fallo del túnel (canal «avisos»). */
    var notificationDisconnect: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_DISCONNECT, DEFAULT_NOTIFICATION_DISCONNECT)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATION_DISCONNECT, value).apply()

    /** Aviso de actualización disponible (canal «avisos»). */
    var notificationUpdates: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION_UPDATES, DEFAULT_NOTIFICATION_UPDATES)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATION_UPDATES, value).apply()

    /** Si la burbuja de tráfico se dibuja sobre otras apps con el túnel activo. */
    var bubbleEnabled: Boolean
        get() = prefs.getBoolean(KEY_BUBBLE_ENABLED, DEFAULT_BUBBLE_ENABLED)
        set(value) = prefs.edit().putBoolean(KEY_BUBBLE_ENABLED, value).apply()

    /**
     * Posición guardada de la burbuja, en píxeles dentro de la ventana overlay.
     * Un valor negativo significa «sin posición guardada»: el overlay la coloca
     * centrada y cerca del borde superior.
     */
    var bubbleX: Float
        get() = prefs.getFloat(KEY_BUBBLE_X, DEFAULT_BUBBLE_POSITION)
        set(value) = prefs.edit().putFloat(KEY_BUBBLE_X, value).apply()

    /** Posición vertical guardada de la burbuja; negativo = sin posición. */
    var bubbleY: Float
        get() = prefs.getFloat(KEY_BUBBLE_Y, DEFAULT_BUBBLE_POSITION)
        set(value) = prefs.edit().putFloat(KEY_BUBBLE_Y, value).apply()

    /** Fecha del último export o import con éxito (ms); 0 si nunca hubo copia. */
    var backupLastAt: Long
        get() = prefs.getLong(KEY_BACKUP_LAST_AT, DEFAULT_BACKUP_LAST_AT)
        set(value) = prefs.edit().putLong(KEY_BACKUP_LAST_AT, value).apply()

    /** Si el widget de pantalla de inicio muestra el perfil y el país. */
    var widgetShowCountry: Boolean
        get() = prefs.getBoolean(KEY_WIDGET_SHOW_COUNTRY, DEFAULT_WIDGET_SHOW_COUNTRY)
        set(value) = prefs.edit().putBoolean(KEY_WIDGET_SHOW_COUNTRY, value).apply()

    /** Si se comprueban actualizaciones al arrancar la app. */
    var updateAutoCheck: Boolean
        get() = prefs.getBoolean(KEY_UPDATE_AUTO_CHECK, DEFAULT_UPDATE_AUTO_CHECK)
        set(value) = prefs.edit().putBoolean(KEY_UPDATE_AUTO_CHECK, value).apply()

    /** Token JWT de la sesión de usipipo-ctrl; vacío si no hay sesión. */
    var authToken: String
        get() = prefs.getString(KEY_AUTH_TOKEN, DEFAULT_AUTH_TOKEN) ?: DEFAULT_AUTH_TOKEN
        set(value) = prefs.edit().putString(KEY_AUTH_TOKEN, value).apply()

    /** Email del usuario autenticado; vacío si no hay sesión. */
    var authEmail: String
        get() = prefs.getString(KEY_AUTH_EMAIL, DEFAULT_AUTH_EMAIL) ?: DEFAULT_AUTH_EMAIL
        set(value) = prefs.edit().putString(KEY_AUTH_EMAIL, value).apply()

    /** Plan de suscripción del usuario ("free" o "paid"); vacío si no hay sesión. */
    var authPlan: String
        get() = prefs.getString(KEY_AUTH_PLAN, DEFAULT_AUTH_PLAN) ?: DEFAULT_AUTH_PLAN
        set(value) = prefs.edit().putString(KEY_AUTH_PLAN, value).apply()

    /** Borra token, email y plan de sesión (cierre de sesión). */
    fun clearAuth() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_AUTH_EMAIL)
            .remove(KEY_AUTH_PLAN)
            .apply()
    }

    /** Modo de túnel dividido: "all_except" o "only". */
    var routesMode: String
        get() = prefs.getString(KEY_ROUTES_MODE, DEFAULT_ROUTES_MODE) ?: DEFAULT_ROUTES_MODE
        set(value) = prefs.edit().putString(KEY_ROUTES_MODE, value).apply()

    /** Entradas de ruta (dominios, IPv4, CIDR) separadas por coma. */
    var routesEntries: String
        get() = prefs.getString(KEY_ROUTES_ENTRIES, DEFAULT_ROUTES_ENTRIES).orEmpty()
        set(value) = prefs.edit().putString(KEY_ROUTES_ENTRIES, value).apply()

    /** Configuración de bloqueo de anuncios por DNS: "off", "adguard" o "adguard_family". */
    var adBlockPreset: String
        get() = prefs.getString(KEY_AD_BLOCK_PRESET, DEFAULT_AD_BLOCK_PRESET) ?: DEFAULT_AD_BLOCK_PRESET
        set(value) = prefs.edit().putString(KEY_AD_BLOCK_PRESET, value).apply()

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
        private const val DEFAULT_THEME_MODE = "system"
        private const val DEFAULT_ANIMATIONS_ENABLED = true
        private const val DEFAULT_PALETTE = "azul_noche"

        /** La marca manda mientras el usuario no pida el color del sistema. */
        private const val DEFAULT_DYNAMIC_COLOR = false
        private const val DEFAULT_BIOMETRIC_ENABLED = false
        private const val DEFAULT_EXCLUDED_APPS = ""
        private const val DEFAULT_NOTIFICATIONS_ENABLED = true
        private const val DEFAULT_NOTIFICATION_TRAFFIC = true
        private const val DEFAULT_NOTIFICATION_DISCONNECT = true
        private const val DEFAULT_NOTIFICATION_UPDATES = true
        private const val DEFAULT_BUBBLE_ENABLED = false

        /** Sin posición guardada: el overlay decide dónde colocar la burbuja. */
        private const val DEFAULT_BUBBLE_POSITION = -1f

        /** Sin copias todavía: la pantalla lo muestra como «Sin copias». */
        private const val DEFAULT_BACKUP_LAST_AT = 0L

        /** El widget muestra perfil y país mientras el usuario no los oculte. */
        private const val DEFAULT_WIDGET_SHOW_COUNTRY = true

        /** La comprobación de arranque sigue ocurriendo mientras el usuario no la apague. */
        private const val DEFAULT_UPDATE_AUTO_CHECK = true

        /** Modo seguro: todo el tráfico por VPN salvo excepciones explícitas. */
        private const val DEFAULT_ROUTES_MODE = "all_except"

        /** Sin entradas de ruta definidas por defecto. */
        private const val DEFAULT_ROUTES_ENTRIES = ""

        /** Bloqueo de anuncios desactivado por defecto. */
        private const val DEFAULT_AD_BLOCK_PRESET = "off"

        /** Sin token de sesión hasta que el usuario inicie sesión. */
        private const val DEFAULT_AUTH_TOKEN = ""
        /** Sin email autenticado hasta que el usuario inicie sesión. */
        private const val DEFAULT_AUTH_EMAIL = ""
        /** Sin plan de suscripción hasta que el usuario inicie sesión (Phase 0: free). */
        private const val DEFAULT_AUTH_PLAN = "free"

        fun create(context: Context): AppSettings =
            AppSettings(context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))
    }
}
