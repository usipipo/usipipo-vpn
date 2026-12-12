package com.usipipo.vpn.ui.settings

import com.usipipo.vpn.data.AdBlockPreset
import com.usipipo.vpn.data.RoutesConfig
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.PaletteVariant
import com.usipipo.vpn.settings.ThemeMode
import com.usipipo.vpn.ui.settings.storage.StorageFormat

/** ViewModel de la pantalla hub de Ajustes: resúmenes del valor actual de cada sección. */
class SettingsViewModel(
    private val appSettings: AppSettings,
    /**
     * Bytes que ocupa la app. Se lee al pintar cada fila, que es justo cuando el
     * usuario vuelve de una subpantalla y quiere ver el valor actualizado.
     */
    private val storageBytes: () -> Long = { 0L },
) {

    /**
     * Resumen del valor actual de cada sección, para mostrar a la derecha de su
     * fila en el hub de Ajustes. Refleja los valores por defecto hasta que cada
     * sección implemente su propia pantalla.
     */
    fun summary(route: SettingsRoute): String = when (route) {
        SettingsRoute.Appearance -> "Tema: ${themeLabel()} · ${animationsLabel()} · ${paletteLabel()}"
        SettingsRoute.Security -> "Desactivado"
        SettingsRoute.HomeScreen -> "—"
        SettingsRoute.TrafficBubble -> if (appSettings.bubbleEnabled) "Activada" else "Desactivada"
        SettingsRoute.Notifications -> if (appSettings.notificationsEnabled) "Activadas" else "Desactivadas"
        SettingsRoute.Updates -> if (appSettings.updateAutoCheck) "Activada" else "Desactivada"
        SettingsRoute.Routes -> rutasResumen()
        SettingsRoute.AdBlock -> adBlockResumen()
        SettingsRoute.Backup -> if (appSettings.backupLastAt > 0L) "Con copias" else "Sin copias"
        SettingsRoute.Storage -> StorageFormat.readable(storageBytes())
        SettingsRoute.Diagnosis -> "—"
        // «—» es el resumen del resto de secciones sin valor que mostrar; la fila de
        // Acerca de lo hereda del grupo «Más», como Pantalla inicial en el suyo.
        SettingsRoute.About -> "—"
        SettingsRoute.Account -> appSettings.authEmail.takeIf { it.isNotBlank() } ?: ""
    }

    private fun rutasResumen(): String {
        val destinos = RoutesConfig.decode(appSettings.routesEntries).size
        val modo = RoutesConfig.Mode.fromKey(appSettings.routesMode)
        return when {
            // Sin destinos, ambos modos dejan todo el tráfico por la VPN.
            destinos == 0 -> "Todo por la VPN"
            modo == RoutesConfig.Mode.Only -> "Solo $destinos"
            else -> "$destinos excepciones"
        }
    }

    private fun adBlockResumen(): String = when (AdBlockPreset.fromKey(appSettings.adBlockPreset)) {
        AdBlockPreset.Off -> "Desactivado"
        AdBlockPreset.AdGuard -> "AdGuard"
        AdBlockPreset.AdGuardFamily -> "AdGuard familia"
    }

    private fun themeLabel(): String = ThemeMode.fromKey(appSettings.themeMode).label()

    private fun animationsLabel(): String = if (appSettings.animationsEnabled) "Activado" else "Desactivado"

    private fun paletteLabel(): String = PaletteVariant.fromKey(appSettings.palette).label()

    /** Etiqueta en español de cada modo; es material de presentación, vive fuera del dominio. */
    private fun ThemeMode.label(): String = when (this) {
        ThemeMode.System -> "Sistema"
        ThemeMode.Light -> "Claro"
        ThemeMode.Dark -> "Oscuro"
    }

    /** Etiqueta en español de cada paleta. */
    private fun PaletteVariant.label(): String = when (this) {
        PaletteVariant.AzulNoche -> "Azul Noche"
        PaletteVariant.VerdeBosque -> "Verde Bosque"
        PaletteVariant.Ambar -> "Ámbar"
        PaletteVariant.Aqua -> "Aqua"
        PaletteVariant.VerdeSalvia -> "Verde Salvia"
        PaletteVariant.Elegancia -> "Elegancia"
        PaletteVariant.NeonNocturno -> "Neón Nocturno"
        PaletteVariant.LavaFundida -> "Lava Fundida"
    }
}
