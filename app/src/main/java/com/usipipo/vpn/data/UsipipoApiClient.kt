package com.usipipo.vpn.data

import com.usipipo.vpn.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.http.HttpTimeout
import io.ktor.client.plugins.logging.Level
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Cliente HTTP de la API de control plane usipipo-ctrl
 * (https://api.usipipo.dpdns.org).
 *
 * Una sola instancia compartida: Ktor recomienda reutilizar el [HttpClient] para
 * aprovechar el pool de conexiones. La URL base se lee de
 * [BuildConfig.USIPIPO_API_BASE_URL] con fallback al endpoint de produccion, así
 * el mismo APK se apunta a otro entorno cambiando solo el build.
 */
object UsipipoApiClient {

    private val baseUrl: String =
        BuildConfig.USIPIPO_API_BASE_URL.takeIf { it.isNotBlank() } ?: "https://api.usipipo.dpdns.org"

    val client: HttpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 10_000
        }
        defaultRequest {
            url(baseUrl)
            header(HttpHeaders.ContentType, ContentType.Application.Json.value)
            header(HttpHeaders.Accept, ContentType.Application.Json.value)
        }
        install(Logging) {
            // Logging básico solo en debug: evita filtrar cabeceras (p.ej. Authorization) en release.
            level = if (BuildConfig.DEBUG) Level.DEBUG else Level.NONE
        }
    }
}
