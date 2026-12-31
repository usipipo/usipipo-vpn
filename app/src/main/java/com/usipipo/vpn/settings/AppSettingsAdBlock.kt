package com.usipipo.vpn.settings

import android.content.SharedPreferences

/**
 * Ajustes de bloqueo de anuncios: preset (off, adguard, adguard_family).
 */
class AppSettingsAdBlock(private val prefs: SharedPreferences) {

    var adBlockPreset: String
        get() = prefs.getString("ad_block_preset", "off") ?: "off"
        set(value) = prefs.edit().putString("ad_block_preset", value).apply()
}
