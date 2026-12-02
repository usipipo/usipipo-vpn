package com.usipipo.vpn.data

import com.usipipo.vpn.settings.AppSettings
import java.net.InetAddress

/**
 * Configuración de rutas para túnel dividido.
 * Modos: "todo_por_vpn" (todo excepto rutas) o "solo_rutas_elegidas" (solo esas rutas).
 * Acepta dominios, IPv4 y bloques CIDR. Dominios que no resuelven se omiten.
 */
class RoutesConfig(private val appSettings: AppSettings) {

    sealed class RouteEntry {
        data class Ip(val cidr: Cidr) : RouteEntry()
        data class Domain(val name: String) : RouteEntry()
    }

    /**
     * Aplica la configuración de rutas al texto del .conf.
     * Modifica la línea AllowedIPs del único [Peer] según el modo configurado.
     * En modo "solo_rutas_elegidas", también configura DNS si hay bloqueo activo.
     */
    fun inject(configText: String, adBlockDns: String? = null): String {
        val mode = appSettings.routesMode
        val entries = parseEntries(appSettings.routesEntries)
        if (entries.isEmpty() && mode == "todo_por_vpn") return configText

        val resolved = resolveEntries(entries)
        val allowedIps = when (mode) {
            "todo_por_vpn" -> calculateAllExcept(resolved)
            "solo_rutas_elegidas" -> calculateOnly(resolved)
            else -> return configText
        }

        return replaceAllowedIps(configText, allowedIps, adBlockDns)
    }

    private fun parseEntries(text: String): List<RouteEntry> {
        return text.split(',').mapNotNull { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            Cidr.parse(trimmed)?.let { RouteEntry.Ip(it) }
                ?: if (isValidDomain(trimmed)) RouteEntry.Domain(trimmed) else null
        }
    }

    private fun isValidDomain(text: String): Boolean {
        return text.matches(Regex("^[a-zA-Z0-9]([a-zA-Z0-9-]*[a-zA-Z0-9])?(\\.[a-zA-Z0-9]([a-zA-Z0-9-]*[a-zA-Z0-9])?)+$"))
    }

    private fun resolveEntries(entries: List<RouteEntry>): List<Cidr> {
        return entries.flatMap { entry ->
            when (entry) {
                is RouteEntry.Ip -> listOf(entry.cidr)
                is RouteEntry.Domain -> resolveDomain(entry.name)
            }
        }
    }

    private fun resolveDomain(domain: String): List<Cidr> {
        return try {
            InetAddress.getAllByName(domain).mapNotNull { addr ->
                val bytes = addr.address
                if (bytes.size == 4) {
                    val ip = (bytes[0].toLong() and 0xFF shl 24) or
                        (bytes[1].toLong() and 0xFF shl 16) or
                        (bytes[2].toLong() and 0xFF shl 8) or
                        (bytes[3].toLong() and 0xFF)
                    Cidr(ip, 32)
                } else null
            }
        } catch (e: Exception) {
            // Dominio no resuelve: se omite y la conexión sigue
            emptyList()
        }
    }

    private fun calculateAllExcept(exclusions: List<Cidr>): String {
        if (exclusions.isEmpty()) return "0.0.0.0/0"
        val base = Cidr(0L, 0)
        val remaining = SplitTunnel.subtract(base, exclusions)
        return remaining.joinToString(", ") { it.toString() }
    }

    private fun calculateOnly(routes: List<Cidr>): String {
        if (routes.isEmpty()) return ""
        return routes.joinToString(", ") { it.toString() }
    }

    private fun replaceAllowedIps(configText: String, allowedIps: String, dns: String?): String {
        val lines = configText.lines().toMutableList()
        var inPeer = false
        var peerCount = 0
        var allowedIpsReplaced = false

        for (i in lines.indices) {
            val line = lines[i].trim()
            when {
                line.equals("[Peer]", ignoreCase = true) -> {
                    inPeer = true
                    peerCount++
                }
                line.startsWith("[") && line.endsWith("]") -> {
                    inPeer = false
                }
                inPeer && line.startsWith("AllowedIPs", ignoreCase = true) -> {
                    if (peerCount == 1 && !allowedIpsReplaced) {
                        lines[i] = "AllowedIPs = $allowedIps"
                        allowedIpsReplaced = true
                    }
                }
                inPeer && line.startsWith("DNS", ignoreCase = true) && dns != null -> {
                    lines[i] = "DNS = $dns"
                }
            }
        }

        // Si no había AllowedIPs y estamos en modo solo_rutas, hay que añadirlo
        if (!allowedIpsReplaced && allowedIps.isNotEmpty()) {
            // Buscar el [Peer] y añadir AllowedIPs después de la línea Endpoint
            for (i in lines.indices) {
                if (lines[i].trim().equals("[Peer]", ignoreCase = true)) {
                    var insertPos = i + 1
                    while (insertPos < lines.size &&
                        !lines[insertPos].trim().startsWith("[") &&
                        lines[insertPos].trim().isNotEmpty()
                    ) {
                        insertPos++
                    }
                    lines.add(insertPos, "AllowedIPs = $allowedIps")
                    break
                }
            }
        }

        return lines.joinToString("\n")
    }
}
