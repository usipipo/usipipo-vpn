package com.usipipo.vpn.data.geo

import com.usipipo.vpn.data.ConfSummary
import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.diagnostics.AppLog
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Posición geográfica aproximada del servidor VPN, en grados. */
data class ServerLocation(val latitude: Double, val longitude: Double)

/**
 * Geolocaliza el servidor del perfil conectado SOLO para dibujar el mapa del Inicio.
 *
 * Consulta ipwho.is (HTTPS, sin token) y guarda el resultado en memoria por IP:
 * no toca el almacenamiento cifrado ni la política de [CountryRepository], que
 * sigue guardando solo el país. Nunca lanza: cualquier fallo es «sin posición» y
 * el mapa simplemente queda sin iluminar.
 */
class ServerLocator(
    private val store: ConfigStore,
    private val transport: HttpTransport = UrlConnectionTransport(),
    private val resolveHost: suspend (String) -> String? = ::resolveWithDns,
) {
    private val cache = ConcurrentHashMap<String, ServerLocation>()

    /** Posición del servidor del perfil [configId], o null si no se pudo saber. */
    suspend fun locate(configId: String): ServerLocation? {
        val text = store.readText(configId) ?: return null
        val endpoint = ConfSummary.parse(text).endpoint ?: return null
        val host = endpointHost(endpoint) ?: return null
        val ip = resolveHost(host)?.takeIf { IpValidator.isValid(it) } ?: return null
        cache[ip]?.let { return it }
        val location = fetch(ip) ?: return null
        cache[ip] = location
        return location
    }

    private suspend fun fetch(ip: String): ServerLocation? {
        // Plantilla, no la URL real: la IP no llega al registro.
        AppLog.d("Geo", "Consultando posición GET ${IpwhoIsClient.BASE_URL}/{ip}")
        return try {
            val response = transport.get("${IpwhoIsClient.BASE_URL}/$ip")
            if (response.status == HTTP_OK) parseServerLocation(response.body) else null
        } catch (e: IOException) {
            AppLog.w("Geo", "No se pudo obtener la posición del servidor")
            null
        }
    }

    private companion object {
        const val HTTP_OK = 200
    }
}

/** Host del endpoint `host:puerto` o `[ipv6]:puerto`, o null si queda vacío. */
internal fun endpointHost(endpoint: String): String? {
    val host = if (endpoint.startsWith("[")) {
        endpoint.substringAfter('[').substringBefore(']')
    } else {
        endpoint.substringBefore(':')
    }
    return host.trim().takeIf { it.isNotEmpty() }
}

/**
 * Lee `success`, `latitude` y `longitude` de la respuesta de ipwho.is. Devuelve
 * null si no es JSON, si `success` no es true o si faltan o salen de rango las
 * coordenadas.
 */
internal fun parseServerLocation(body: String): ServerLocation? {
    val json = try {
        JSONObject(body)
    } catch (e: JSONException) {
        return null
    }
    if (!json.optBoolean("success", false)) return null
    if (!json.has("latitude") || !json.has("longitude")) return null
    val latitude = json.optDouble("latitude", Double.NaN)
    val longitude = json.optDouble("longitude", Double.NaN)
    if (latitude.isNaN() || longitude.isNaN()) return null
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
    return ServerLocation(latitude, longitude)
}

/** Resuelve un nombre de host a IP literal (mejor esfuerzo); null si no resuelve. */
private suspend fun resolveWithDns(host: String): String? = withContext(Dispatchers.IO) {
    try {
        InetAddress.getByName(host).hostAddress
    } catch (e: java.net.UnknownHostException) {
        null
    }
}
