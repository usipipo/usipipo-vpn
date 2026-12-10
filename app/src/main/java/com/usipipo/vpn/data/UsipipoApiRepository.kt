package com.usipipo.vpn.data

import com.usipipo.vpn.domain.AuthSession
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.*
import kotlinx.serialization.json.*

/** Cuerpo de la petición de registro. */
@Serializable
private data class RegisterRequest(val email: String, val password: String)

/** Cuerpo de la petición de login. */
@Serializable
private data class LoginRequest(val email: String, val password: String)

/** Cuerpo de la petición de activación de suscripción (admin stub). */
@Serializable
private data class ActivateRequest(val email: String)

/** Respuesta de login: JWT Bearer. */
@Serializable
private data class TokenResponse(val access_token: String, val token_type: String)

/** Respuesta de /vpn/config: contiene el texto del .conf. */
@Serializable
private data class ConfigResponse(val conf: String)

/** Error de la API con código de estado y cuerpo de la respuesta. */
private class ApiException(
    val status: HttpStatusCode,
    val body: String,
) : Exception("API ${status.code} $status: $body")

/**
 * Repositorio de la API de usipipo-ctrl.
 *
 * Todas las operaciones devuelven [Result]: éxito con el valor del dominio o
 * fallo con la excepción de [ApiException] (o de red/serialización) envuelta.
 * No filtra credenciales en los mensajes de error: solo el código y el cuerpo
 * crudo de la respuesta, sin token ni contraseña.
 */
class UsipipoApiRepository(private val client: HttpClient) {

    private val json = Json { ignoreUnknownKeys = true }

    /** Crea una cuenta de usuario. Éxito: 201/200. Fallo: 409 (email duplicado), 429, red. */
    suspend fun register(email: String, password: String): Result<Unit> = runCatching {
        val response = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(RegisterRequest(email, password)))
        }
        when (response.status) {
            HttpStatusCode.Created, HttpStatusCode.OK -> Unit
            else -> throw ApiException(response.status, response.bodyAsText())
        }
    }

    /** Valida credenciales y devuelve el JWT de acceso. Éxito: token. Fallo: 401, 429, red. */
    suspend fun login(email: String, password: String): Result<String> = runCatching {
        val response = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(LoginRequest(email, password)))
        }
        when (response.status) {
            HttpStatusCode.OK -> {
                val token = json.decodeFromString<TokenResponse>(response.bodyAsText()).access_token
                require(token.isNotBlank()) { "Token vacío en respuesta de login" }
                token
            }
            else -> throw ApiException(response.status, response.bodyAsText())
        }
    }

    /** Descarga el .conf de la peer activa. Requiere Authorization: Bearer <token>. */
    suspend fun getVpnConfig(token: String): Result<String> = runCatching {
        val response = client.get("/vpn/config") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        when (response.status) {
            HttpStatusCode.OK -> {
                val conf = json.decodeFromString<ConfigResponse>(response.bodyAsText()).conf
                require(conf.isNotBlank()) { ".conf vacío en respuesta" }
                conf
            }
            else -> throw ApiException(response.status, response.bodyAsText())
        }
    }

    /** Cancela la suscripción y revoca la peer. Requiere Authorization: Bearer <token>. */
    suspend fun cancel(token: String): Result<Unit> = runCatching {
        val response = client.post("/vpn/cancel") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        when (response.status) {
            HttpStatusCode.OK, HttpStatusCode.NoContent -> Unit
            else -> throw ApiException(response.status, response.bodyAsText())
        }
    }

    /** Activa (gratis, stub de admin) la suscripción de un email. */
    suspend fun activateSubscription(email: String): Result<Unit> = runCatching {
        val response = client.post("/admin/activate-subscription") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(ActivateRequest(email)))
        }
        when (response.status) {
            HttpStatusCode.OK, HttpStatusCode.NoContent, HttpStatusCode.Created -> Unit
            else -> throw ApiException(response.status, response.bodyAsText())
        }
    }
}
