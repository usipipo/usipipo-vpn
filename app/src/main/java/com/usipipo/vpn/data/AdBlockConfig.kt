package com.usipipo.vpn.data

import com.usipipo.vpn.settings.AppSettings

/**
 * Configuración de bloqueo de anuncios por DNS.
 * Presets: "desactivado", "adguard", "adguard_familia".
 * Se aplica al leer el perfil para el túnel, sin modificar el .conf guardado.
 */
class AdBlockConfig(private val appSettings: AppSettings) {

    enum class Preset(val key: String, val dns: String?) {
        DESACTIVADO("desactivado", null),
        ADGUARD("adguard", "94.140.14.14"),
        ADGUARD_FAMILIA("adguard_familia", "94.140.14.15");

        companion object {
            fun fromKey(key: String): Preset = entries.firstOrNull { it.key == key } ?: DESACTIVADO
        }
    }

    /** DNS a inyectar según el preset configurado, o null si está desactivado. */
    val dnsToInject: String?
        get() = Preset.fromKey(appSettings.adBlockPreset).dns

    /**
     * Aplica el DNS de bloqueo al texto del .conf.
     * Reemplaza o añade la línea DNS en la sección [Interface].
     */
    fun inject(configText: String): String {
        val dns = dnsToInject ?: return configText

        val lines = configText.lines().toMutableList()
        var inInterface = false
        var dnsReplaced = false

        for (i in lines.indices) {
            val line = lines[i].trim()
            when {
                line.equals("[Interface]", ignoreCase = true) -> inInterface = true
                line.startsWith("[") && line.endsWith("]") -> inInterface = false
                inInterface && line.startsWith("DNS", ignoreCase = true) -> {
                    lines[i] = "DNS = $dns"
                    dnsReplaced = true
                }
            }
        }

        // Si no había DNS, añadirlo después de [Interface]
        if (!dnsReplaced) {
            for (i in lines.indices) {
                if (lines[i].trim().equals("[Interface]", ignoreCase = true)) {
                    lines.add(i + 1, "DNS = $dns")
                    break
                }
            }
        }

        return lines.joinToString("\n")
    }
}
