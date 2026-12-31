package com.usipipo.vpn.settings

import android.content.SharedPreferences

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
}
