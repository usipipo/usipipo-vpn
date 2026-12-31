package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de backup: última fecha de copia exitosa.
 */
class AppSettingsBackup(private val prefs: SharedPreferences) {

    var backupLastAt: Long
        get() = prefs.getLong("backup_last_at", 0L)
        set(value) = prefs.edit().putLong("backup_last_at", value).apply()
}
