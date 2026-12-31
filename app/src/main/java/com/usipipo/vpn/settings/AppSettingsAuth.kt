package com.usipipo.vpn.settings

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ajustes de sesión: token, email y plan de suscripción.
 *
 * Se borran todos juntos con [clearAuth()].
 */
class AppSettingsAuth(private val prefs: SharedPreferences) {

    var authToken: String
        get() = prefs.getString("auth_token", "") ?: ""
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var authEmail: String
        get() = prefs.getString("auth_email", "") ?: ""
        set(value) = prefs.edit().putString("auth_email", value).apply()

    var authPlan: String
        get() = prefs.getString("auth_plan", "free") ?: "free"
        set(value) = prefs.edit().putString("auth_plan", value).apply()

    /**
     * Flujo con la clave de cada preferencia de autenticación que se modifica.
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

    /** Borra token, email y plan de sesión (cierre de sesión). */
    fun clearAuth() {
        prefs.edit()
            .remove("auth_token")
            .remove("auth_email")
            .remove("auth_plan")
            .apply()
    }
}
