package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de seguridad: si el acceso a la app se protege con biometría.
 */
class AppSettingsSecurity(private val prefs: SharedPreferences) {

    var biometricEnabled: Boolean
        get() = prefs.getBoolean("biometric_enabled", false)
        set(value) = prefs.edit().putBoolean("biometric_enabled", value).apply()
}
