package com.usipipo.vpn.settings

import android.content.SharedPreferences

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
}
