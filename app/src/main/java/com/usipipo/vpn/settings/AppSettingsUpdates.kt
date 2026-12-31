package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de actualizaciones: si se comprueban actualizaciones al arrancar la app.
 */
class AppSettingsUpdates(private val prefs: SharedPreferences) {

    var updateAutoCheck: Boolean
        get() = prefs.getBoolean("update_auto_check", true)
        set(value) = prefs.edit().putBoolean("update_auto_check", value).apply()
}
