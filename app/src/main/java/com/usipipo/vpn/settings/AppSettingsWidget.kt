package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de widget y burbuja: posición y visibilidad.
 */
class AppSettingsWidget(private val prefs: SharedPreferences) {

    var bubbleEnabled: Boolean
        get() = prefs.getBoolean("bubble_enabled", false)
        set(value) = prefs.edit().putBoolean("bubble_enabled", value).apply()

    var bubbleX: Float
        get() = prefs.getFloat("bubble_x", -1f)
        set(value) = prefs.edit().putFloat("bubble_x", value).apply()

    var bubbleY: Float
        get() = prefs.getFloat("bubble_y", -1f)
        set(value) = prefs.edit().putFloat("bubble_y", value).apply()

    var widgetShowCountry: Boolean
        get() = prefs.getBoolean("widget_show_country", true)
        set(value) = prefs.edit().putBoolean("widget_show_country", value).apply()

    /**
     * Flujo con la clave de cada preferencia de widget que se modifica.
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
