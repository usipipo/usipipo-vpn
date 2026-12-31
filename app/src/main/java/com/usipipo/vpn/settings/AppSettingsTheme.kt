package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de tema: modo, paleta, animaciones y color dinámico.
 *
 * Cada pref dispara su propio [changedKeys] Flow: la UI de apariencia,
 * el tema de la app y la paleta cada uno se suscribe al que le importa.
 */
class AppSettingsTheme(private val prefs: SharedPreferences) {

    /** Modo de tema: system, light, dark. Por defecto sigue el sistema. */
    val themeMode: String
        get() = prefs.getString("theme_mode", "system") ?: "system"
        set(value) = prefs.edit().putString("theme_mode", value).apply()

    /** Si las animaciones y transiciones de la app están activas. */
    var animationsEnabled: Boolean
        get() = prefs.getBoolean("animations_enabled", true)
        set(value) = prefs.edit().putBoolean("animations_enabled", value).apply()

    /** Paleta de color activa. */
    val palette: String
        get() = prefs.getString("palette", "azul_noche") ?: "azul_noche"
        set(value) = prefs.edit().putString("palette", value).apply()

    /** Si la app toma los colores del fondo de pantalla (Material You). */
    var dynamicColor: Boolean
        get() = prefs.getBoolean("dynamic_color", false)
        set(value) = prefs.edit().putBoolean("dynamic_color", value).apply()

    /**
     * Flujo con la clave de cada preferencia de tema que se modifica.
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
