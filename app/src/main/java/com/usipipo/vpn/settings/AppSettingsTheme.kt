package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de tema: modo, paleta, animaciones y color dinámico.
 */
class AppSettingsTheme(private val prefs: SharedPreferences) {

    /** Modo de tema: system, light, dark. Por defecto sigue el sistema. */
    var themeMode: String
        get() = prefs.getString("theme_mode", "system") ?: "system"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    /** Si las animaciones y transiciones de la app están activas. */
    var animationsEnabled: Boolean
        get() = prefs.getBoolean("animations_enabled", true)
        set(value) = prefs.edit().putBoolean("animations_enabled", value).apply()

    /** Paleta de color activa. */
    var palette: String
        get() = prefs.getString("palette", "azul_noche") ?: "azul_noche"
        set(value) = prefs.edit().putString("palette", value).apply()

    /** Si la app toma los colores del fondo de pantalla (Material You). */
    var dynamicColor: Boolean
        get() = prefs.getBoolean("dynamic_color", false)
        set(value) = prefs.edit().putBoolean("dynamic_color", value).apply()
}
