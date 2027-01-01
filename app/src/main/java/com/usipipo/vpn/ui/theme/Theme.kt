package com.usipipo.vpn.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.usipipo.vpn.R

// Paleta fija de «Azul Noche + Ámbar»: la selección de paletas se eliminó, los valores
// viven aquí como constante y no se eligen en runtime.
private val Navy = Color(0xFF023047)

/** Tokens fijos de la app (la selección de paletas quedó eliminada). */
@Immutable
data class FixedTokens(
    // Esquema Material 3
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val background: Int,
    val surface: Int,
    val surfaceVariant: Int,
    val outline: Int,
    val secondary: Int,
    val error: Int,
    // Estado del túnel (botones y badges)
    val statusIdle: Int,
    val statusConnected: Int,
    val statusError: Int,
    // Ping por latencia
    val pingGood: Int,
    val pingWarn: Int,
    val pingBad: Int,
    val pingUnknown: Int,
    // Barra inferior
    val bottomBarContainer: Int,
    val bottomBarActive: Int,
    val bottomBarInactive: Int,
    val bottomBarActiveLabel: Int,
    val bottomBarInactiveLabel: Int,
    // Degradados de atmósfera por fase (calm / drifting / flowing / alert)
    val calmTop: Int,
    val calmBottom: Int,
    val driftingTop: Int,
    val driftingBottom: Int,
    val flowingTop: Int,
    val flowingBottom: Int,
    val alertTop: Int,
    val alertBottom: Int,
)

// Los literales ARGB con el canal alfa a 1 no caben en un Int (Kotlin los infiere como
// Long), así que se convierten explícitamente: Compose espera colores Int.
private val FixedTokensLight = FixedTokens(
    primary = 0xFFFFB703.toInt(), onPrimary = 0xFF023047.toInt(), primaryContainer = 0xFFFFF3C6.toInt(),
    background = 0xFFF7FBFE.toInt(), surface = 0xFFFFFFFF.toInt(), surfaceVariant = 0xFFE3F0F7.toInt(),
    outline = 0xFFBFDCEA.toInt(), secondary = 0xFF2A5B74.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFFFB703.toInt(), statusConnected = 0xFF4EC98A.toInt(), statusError = 0xFFF4A3A3.toInt(),
    pingGood = 0xFF1B7F4B.toInt(), pingWarn = 0xFF8A5A00.toInt(), pingBad = 0xFFB3261E.toInt(),
    pingUnknown = 0xFF2A5B74.toInt(),
    bottomBarContainer = 0xFFE3F0F7.toInt(), bottomBarActive = 0xFF7A5500.toInt(),
    bottomBarInactive = 0xFF4E6A7A.toInt(), bottomBarActiveLabel = 0xFF7A5500.toInt(),
    bottomBarInactiveLabel = 0xFF4E6A7A.toInt(),
    calmTop = 0xFFF2F9FD.toInt(), calmBottom = 0xFFD8EBF4.toInt(),
    driftingTop = 0xFFE7F3FA.toInt(), driftingBottom = 0xFFC5E0EE.toInt(),
    flowingTop = 0xFFDFF1F8.toInt(), flowingBottom = 0xFFB6DCEE.toInt(),
    alertTop = 0xFFFDF6F2.toInt(), alertBottom = 0xFFFAE2D3.toInt(),
)

private val FixedTokensDark = FixedTokens(
    primary = 0xFFFFB703.toInt(), onPrimary = 0xFF023047.toInt(), primaryContainer = 0xFF4A3A0A.toInt(),
    background = 0xFF023047.toInt(), surface = 0xFF0D3B52.toInt(), surfaceVariant = 0xFF12405A.toInt(),
    outline = 0xFF1E4A63.toInt(), secondary = 0xFF3AA7C4.toInt(), error = 0xFFF4A3A3.toInt(),
    statusIdle = 0xFFFFB703.toInt(), statusConnected = 0xFF43C98B.toInt(), statusError = 0xFFF4A3A3.toInt(),
    pingGood = 0xFF5BD98A.toInt(), pingWarn = 0xFFF5C451.toInt(), pingBad = 0xFFF87171.toInt(),
    pingUnknown = 0xFFA8CFE6.toInt(),
    bottomBarContainer = 0xFF021E2C.toInt(), bottomBarActive = 0xFFFFB703.toInt(),
    bottomBarInactive = 0xFF7CA0B8.toInt(), bottomBarActiveLabel = 0xFFFFB703.toInt(),
    bottomBarInactiveLabel = 0xFF7CA0B8.toInt(),
    calmTop = 0xFF023047.toInt(), calmBottom = 0xFF06415B.toInt(),
    driftingTop = 0xFF02303E.toInt(), driftingBottom = 0xFF0A4A63.toInt(),
    flowingTop = 0xFF02364A.toInt(), flowingBottom = 0xFF0C5A73.toInt(),
    alertTop = 0xFF2E2318.toInt(), alertBottom = 0xFF3E3220.toInt(),
)

/** Tokens fijos de la app, en modo claro u oscuro. */
fun fixedTokens(isDark: Boolean): FixedTokens = if (isDark) FixedTokensDark else FixedTokensLight

// Los esquemas base fijan los colores "on" de la app.
private val LightColors = lightColorScheme(
    primary = Color(0xFFFFB703),
    onPrimary = Navy,
    primaryContainer = Color(0xFFFFF3C6),
    onPrimaryContainer = Navy,
    secondaryContainer = Color(0xFFFFF3C6),
    onSecondaryContainer = Navy,
    secondary = Color(0xFF2A5B74),
    onSecondary = Color.White,
    background = Color(0xFFF7FBFE),
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE3F0F7),
    onSurfaceVariant = Color(0xFF2A5B74),
    outline = Color(0xFFBFDCEA),
    error = Color(0xFFF4A3A3),
    onError = Navy,
)

private val DarkColors = darkColorScheme(
    primary = Color(AtmospherePalette.DARK_PRIMARY),
    onPrimary = Color(AtmospherePalette.DARK_ON_PRIMARY),
    primaryContainer = Color(0xFF4A3A0A),
    onPrimaryContainer = Color(0xFFFFF3C6),
    secondaryContainer = Color(0xFF4A3A0A),
    onSecondaryContainer = Color(0xFFFFF3C6),
    secondary = Color(AtmospherePalette.DARK_SECONDARY),
    onSecondary = Color(AtmospherePalette.DARK_ON_SECONDARY),
    background = Color(AtmospherePalette.DARK_BACKGROUND),
    onBackground = Color(0xFFE2F1FB),
    surface = Color(AtmospherePalette.DARK_SURFACE),
    onSurface = Color(0xFFE2F1FB),
    surfaceVariant = Color(AtmospherePalette.DARK_SURFACE_VARIANT),
    onSurfaceVariant = Color(0xFFA8CFE6),
    outline = Color(0xFF1E4A63),
    error = Color(0xFFF4A3A3),
    onError = Navy,
)

/** Colores del botón según el estado del túnel. Siempre van acompañados de texto. */
@Immutable
data class StatusColors(val idle: Color, val connected: Color, val error: Color)

/** Colores del badge de ping por latencia (RF-3: verde <100 ms, ambar 100-250 ms, rojo >250 ms). */
@Immutable
data class PingColors(val good: Color, val warn: Color, val bad: Color, val unknown: Color)

/** Degradado de fondo (arriba → abajo) de una fase del ambiente. */
@Immutable
data class Atmosphere(val top: Color, val bottom: Color)

@Immutable
data class AtmosphereColors(
    val calm: Atmosphere,
    val drifting: Atmosphere,
    val flowing: Atmosphere,
    val alert: Atmosphere,
) {
    fun forPhase(phase: AtmospherePhase): Atmosphere = when (phase) {
        AtmospherePhase.Calm -> calm
        AtmospherePhase.Drifting -> drifting
        AtmospherePhase.Flowing -> flowing
        AtmospherePhase.Alert -> alert
    }
}

/**
 * Colores de la barra inferior: fondo, color de la pestaña activa (icono y etiqueta) y de las
 * inactivas. Vive aparte del esquema de Material porque la barra lleva su propio azul de marca.
 */
@Immutable
data class BottomBarColors(
    val container: Color,
    val active: Color,
    val activeLabel: Color,
    val inactive: Color,
)

val LocalPingColors = staticCompositionLocalOf { pingColors(fixedTokens(false)) }

val LocalStatusColors = staticCompositionLocalOf { statusColors(fixedTokens(false)) }

val LocalAtmosphere = staticCompositionLocalOf { atmosphereColors(fixedTokens(false)) }

val LocalBottomBarColors = staticCompositionLocalOf { bottomBarColors(fixedTokens(false)) }

/** Si la app se pinta en modo oscuro: sigue al tema elegido, no al del sistema. */
val LocalIsDarkTheme = staticCompositionLocalOf { false }

// Manrope variable: los cinco pesos usan el mismo archivo con distinto eje `wght`.
private val Manrope = FontFamily(
    Font(R.font.manrope, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.manrope, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.manrope, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.manrope, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.manrope, weight = FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800))),
)

private val UsipipoTypography = Typography().run {
    copy(
        titleLarge = titleLarge.copy(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold),
        headlineSmall = headlineSmall.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontFamily = Manrope),
        bodyMedium = bodyMedium.copy(fontFamily = Manrope),
        labelLarge = labelLarge.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
        labelSmall = labelSmall.copy(fontFamily = Manrope, fontWeight = FontWeight.SemiBold),
    )
}

/** Colores del botón según el estado del túnel. */
private fun statusColors(tokens: FixedTokens): StatusColors = StatusColors(
    idle = Color(tokens.statusIdle),
    connected = Color(tokens.statusConnected),
    error = Color(tokens.statusError),
)

/** Colores del badge de ping. */
private fun pingColors(tokens: FixedTokens): PingColors = PingColors(
    good = Color(tokens.pingGood),
    warn = Color(tokens.pingWarn),
    bad = Color(tokens.pingBad),
    unknown = Color(tokens.pingUnknown),
)

/** Colores de la barra inferior. */
private fun bottomBarColors(tokens: FixedTokens): BottomBarColors = BottomBarColors(
    container = Color(tokens.bottomBarContainer),
    active = Color(tokens.bottomBarActive),
    activeLabel = Color(tokens.bottomBarActiveLabel),
    inactive = Color(tokens.bottomBarInactive),
)

/** Colores de la atmósfera. */
private fun atmosphereColors(tokens: FixedTokens): AtmosphereColors = AtmosphereColors(
    calm = Atmosphere(Color(tokens.calmTop), Color(tokens.calmBottom)),
    drifting = Atmosphere(Color(tokens.driftingTop), Color(tokens.driftingBottom)),
    flowing = Atmosphere(Color(tokens.flowingTop), Color(tokens.flowingBottom)),
    alert = Atmosphere(Color(tokens.alertTop), Color(tokens.alertBottom)),
)

/** Esquema de color con los tokens fijos de la app. */
private fun colorScheme(tokens: FixedTokens, darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) DarkColors else LightColors
    return base.copy(
        primary = Color(tokens.primary),
        onPrimary = Color(tokens.onPrimary),
        primaryContainer = Color(tokens.primaryContainer),
        background = Color(tokens.background),
        surface = Color(tokens.surface),
        surfaceVariant = Color(tokens.surfaceVariant),
        // Sin estos tokens, AlertDialog, Switch y los menus usan los tonos morados/grises
        // por defecto de Material, que no son de la app.
        surfaceContainerLowest = Color(tokens.surface),
        surfaceContainerLow = Color(tokens.surface),
        surfaceContainer = Color(tokens.surfaceVariant),
        surfaceContainerHigh = Color(tokens.surfaceVariant),
        surfaceContainerHighest = Color(tokens.surfaceVariant),
        secondaryContainer = Color(tokens.primaryContainer),
        outline = Color(tokens.outline),
        secondary = Color(tokens.secondary),
        error = Color(tokens.error),
    )
}

/**
 * Esquema de color dinámico (Material You): `null` si el usuario no lo pidió o el sistema
 * no lo soporta (antes de Android 12 no hay colores de fondo de pantalla que leer).
 */
@Composable
private fun dynamicSchemeOrNull(enabled: Boolean, darkTheme: Boolean): ColorScheme? {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

/**
 * La barra inferior con color dinámico toma sus tonos del esquema, no de la paleta: si no,
 * quedaría un fondo azul de marca bajo una píldora del color del fondo de pantalla.
 */
private fun dynamicBottomBar(scheme: ColorScheme, brand: BottomBarColors): BottomBarColors =
    brand.copy(
        container = scheme.surfaceContainer,
        active = scheme.onPrimaryContainer,
        activeLabel = scheme.onPrimaryContainer,
        inactive = scheme.onSurfaceVariant,
    )

@Composable
fun UsipipoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    animationsEnabled: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val tokens = fixedTokens(darkTheme)
    val dynamicScheme = dynamicSchemeOrNull(dynamicColor, darkTheme)
    val scheme = dynamicScheme ?: colorScheme(tokens, darkTheme)
    val bar = bottomBarColors(tokens).let { brand ->
        if (dynamicScheme != null) dynamicBottomBar(dynamicScheme, brand) else brand
    }
    // Los colores de estado del túnel y el degradado de atmósfera se quedan de los tokens
    // fijos aun con color dinámico: comunican estado (conectado, error) y no deben cambiar
    // con el fondo de pantalla.
    CompositionLocalProvider(
        LocalStatusColors provides statusColors(tokens),
        LocalAtmosphere provides atmosphereColors(tokens),
        LocalPingColors provides pingColors(tokens),
        LocalBottomBarColors provides bar,
        LocalIsDarkTheme provides darkTheme,
        // Con las animaciones apagadas se reduce el movimiento en toda la app, aunque
        // el sistema no esté en modo reducido.
        LocalReduceMotion provides if (animationsEnabled) null else true,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = UsipipoTypography,
            content = content,
        )
    }
}
