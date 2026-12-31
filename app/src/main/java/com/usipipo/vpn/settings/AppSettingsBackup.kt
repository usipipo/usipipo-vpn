package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de backup: última fecha de copia exitosa.
 */
class AppSettingsBackup(private val prefs: SharedPreferences) {

    var backupLastAt: Long
        get() = prefs.getLong("backup_last_at", 0L)
        set(value) = prefs.edit().putLong("backup_last_at", value).apply()

    /**
     * Flujo con la clave de cada preferencia de backup que se modifica.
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
