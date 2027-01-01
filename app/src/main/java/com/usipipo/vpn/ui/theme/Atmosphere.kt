package com.usipipo.vpn.ui.theme

import com.usipipo.vpn.domain.TunnelState

/**
 * Paleta de «Atmósfera» en ARGB (sin tipos de Compose, para poder testearla en JVM).
 * Identidad: azul noche (marca) + ámbar (único acento) + azul azure (soporte).
 * El texto exige: claro = off-white azulado → azure claro, oscuro = azul noche → azure profundo.
 */
object AtmospherePalette {
    // Fondos (claro): off-white con tinte azul azure, degradado frío
    const val LIGHT_CALM_TOP: Long = 0xFFF2F9FD
    const val LIGHT_CALM_BOTTOM: Long = 0xFFD8EBF4
    const val LIGHT_DRIFTING_TOP: Long = 0xFFE7F3FA
    const val LIGHT_DRIFTING_BOTTOM: Long = 0xFFC5E0EE
    const val LIGHT_FLOWING_TOP: Long = 0xFFDFF1F8
    const val LIGHT_FLOWING_BOTTOM: Long = 0xFFB6DCEE
    const val LIGHT_ALERT_TOP: Long = 0xFFFDF6F2
    const val LIGHT_ALERT_BOTTOM: Long = 0xFFFAE2D3
    // Fondos (oscuro): azul noche 023047 → superficies azure más claras
    const val DARK_CALM_TOP: Long = 0xFF023047
    const val DARK_CALM_BOTTOM: Long = 0xFF06415B
    const val DARK_DRIFTING_TOP: Long = 0xFF02303E
    const val DARK_DRIFTING_BOTTOM: Long = 0xFF0A4A63
    const val DARK_FLOWING_TOP: Long = 0xFF02364A
    const val DARK_FLOWING_BOTTOM: Long = 0xFF0C5A73
    const val DARK_ALERT_TOP: Long = 0xFF2E2318
    const val DARK_ALERT_BOTTOM: Long = 0xFF3E3220
    // Esquema oscuro (pantallas sin degradado y tarjetas)
    const val DARK_BACKGROUND: Long = 0xFF023047
    const val DARK_SURFACE: Long = 0xFF0D3B52
    const val DARK_SURFACE_VARIANT: Long = 0xFF12405A
    const val DARK_PRIMARY: Long = 0xFFFFB703 // Ámbar: único acento
    const val DARK_ON_PRIMARY: Long = 0xFF023047
    const val DARK_SECONDARY: Long = 0xFF3AA7C4
    const val DARK_ON_SECONDARY: Long = 0xFF023047
    // Puntos del mapa del Inicio (azure en oscuro, azul azure oscuro en claro)
    const val MAP_DOT_DARK: Long = 0xFF6FC6DA
    const val MAP_DOT_LIGHT: Long = 0xFF1C6E86
    // Barra inferior: navy profundo en oscuro, superficie clara con tinte azure en claro.
    const val BOTTOM_BAR_DARK: Long = 0xFF021E2C
    const val BOTTOM_BAR_LIGHT: Long = 0xFFE3F0F7
    // La pestaña activa usa el ámbar de marca (acento único); la inactiva, un gris azulado apagado.
    const val BOTTOM_BAR_ACTIVE_DARK: Long = 0xFFFFB703
    const val BOTTOM_BAR_ACTIVE_LABEL_DARK: Long = 0xFFFFB703
    const val BOTTOM_BAR_INACTIVE_DARK: Long = 0xFF7CA0B8
    const val BOTTOM_BAR_ACTIVE_LIGHT: Long = 0xFF7A5500 // ámbar oscuro (legible sobre claro)
    const val BOTTOM_BAR_ACTIVE_LABEL_LIGHT: Long = 0xFF7A5500
    const val BOTTOM_BAR_INACTIVE_LIGHT: Long = 0xFF4E6A7A
    // Texto e iconos
    const val TEXT_LIGHT: Long = 0xFF023047 // Navy
    const val TEXT_DARK: Long = 0xFFE2F1FB
    const val TEXT_LIGHT_SECONDARY: Long = 0xFF2A5B74 // onSurfaceVariant claro
    const val TEXT_DARK_SECONDARY: Long = 0xFFA8CFE6 // onSurfaceVariant oscuro
    // Botón según estado (ámbar = acento, verde = éxito)
    const val BUTTON_LIGHT_IDLE: Long = 0xFFFFB703
    const val BUTTON_LIGHT_CONNECTED: Long = 0xFF4EC98A
    const val BUTTON_LIGHT_ERROR: Long = 0xFFF4A3A3
    const val BUTTON_DARK_IDLE: Long = 0xFFFFB703
    const val BUTTON_DARK_CONNECTED: Long = 0xFF43C98B
    const val BUTTON_DARK_ERROR: Long = 0xFFF4A3A3
}

/** Fase visual de la pantalla; los estados de error comparten «Alert». */
enum class AtmospherePhase { Calm, Drifting, Flowing, Alert }

fun atmospherePhase(state: TunnelState): AtmospherePhase = when (state) {
    TunnelState.Disconnected -> AtmospherePhase.Calm
    is TunnelState.Connecting -> AtmospherePhase.Drifting
    is TunnelState.Connected -> AtmospherePhase.Flowing
    is TunnelState.NoResponse -> AtmospherePhase.Alert
    is TunnelState.Failed -> AtmospherePhase.Alert
}
