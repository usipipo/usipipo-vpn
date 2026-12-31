package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de bloqueo de anuncios: preset (off, adguard, adguard_family).
 */
class AppSettingsAdBlock(private val prefs: SharedPreferences) {

    var adBlockPreset: String
        get() = prefs.getString("ad_block_preset", "off") ?: "off"
        set(value) = prefs.edit().putString("ad_block_preset", value).apply()

    /**
     * Flujo con la clave de cada preferencia de adBlock que se modifica.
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
