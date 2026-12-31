package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de apps excluidas del túnel.
 */
class AppSettingsExcludedApps(private val prefs: SharedPreferences) {

    var excludedApps: String
        get() = prefs.getString("excluded_apps", "")
        set(value) = prefs.edit().putString("excluded_apps", value).apply()

    /**
     * Flujo con la clave de cada preferencia de apps excluidas que se modifica.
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
