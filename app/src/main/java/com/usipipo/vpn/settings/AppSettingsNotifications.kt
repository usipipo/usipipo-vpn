package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de notificaciones: 3 canales propios + generales.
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
}
