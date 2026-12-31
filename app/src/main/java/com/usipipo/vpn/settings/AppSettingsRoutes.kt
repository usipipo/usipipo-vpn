package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de túnel: modo de rutas y entradas CIDR.
 *
 * `routesMode`: "all_except" (predeterminado) u "only".
 * `routesEntries`: dominios, IPv4, CIDR separados por coma.
 */
class AppSettingsRoutes(private val prefs: SharedPreferences) {

    var routesMode: String
        get() = prefs.getString("routes_mode", "all_except") ?: "all_except"
        set(value) = prefs.edit().putString("routes_mode", value).apply()

    var routesEntries: String
        get() = prefs.getString("routes_entries", "") ?: ""
        set(value) = prefs.edit().putString("routes_entries", value).apply()

    /**
     * Flujo con la clave de cada preferencia de ruta que se modifica.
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
