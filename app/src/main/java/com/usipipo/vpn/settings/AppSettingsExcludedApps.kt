package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de apps excluidas del túnel.
 */
class AppSettingsExcludedApps(private val prefs: SharedPreferences) {

    var excludedApps: String
        get() = prefs.getString("excluded_apps", "") ?: ""
        set(value) = prefs.edit().putString("excluded_apps", value).apply()
}
