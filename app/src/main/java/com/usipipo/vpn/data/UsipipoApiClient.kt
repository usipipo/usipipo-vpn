package com.usipipo.vpn.data

import com.usipipo.vpn.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.contentnegotiation.accept
import io.ktor.client.plugins.contentnegotiation.contentType
import io.ktor.client.request.url
import io.ktor.http.ContentType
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
        defaultRequest {
            url(baseUrl)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
        }
        connectTimeout = 10_000
        sendTimeout = 10_000
    }
}
