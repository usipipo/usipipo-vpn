package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de notificaciones: 3 canales propios + generales.
 *
 * Cada pref dispara su propio [changedKeys] Flow para que la UI reaccione
 * solo a los cambios que le interesan (por canal).
 */
class AppSettingsNotifications(private val prefs: SharedPreferences) {

    var notificationsEnabled: Boolean
        get() = prefs.getBoolean("notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("notifications_enabled", value).apply()

    var notificationTraffic: Boolean
        get() = prefs.getBoolean("notification_traffic", true)
        set(value) = prefs.edit().putBoolean("notification_traffic", value).apply()

    var notificationDisconnect: Boolean
        get() = prefs.getBoolean("notification_disconnect", true)
        set(value) = prefs.edit().putBoolean("notification_disconnect", value).apply()

    var notificationUpdates: Boolean
        get() = prefs.getBoolean("notification_updates", true)
        set(value) = prefs.edit().putBoolean("notification_updates", value).apply()

    /**
     * Flujo con la clave de cada preferencia de notificación que se modifica.
     */
    val changedKeys: Flow<String>
        get() = callbackFlow {
            val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                trySend(key)
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            trySend(/* initial */ null)
            awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }.conflate().distinctUntilChanged()
}
