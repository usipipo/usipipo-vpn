package com.usipipo.vpn.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.statement.HttpResponseBuilder
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.mock.addHandler
import io.ktor.mock.mockEngine
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UsipipoApiRepositoryTest {

    private val json = Json { ignoreUnknownKeys = true }

    /** Último request HTTP que llegó al mock (para validar endpoint y headers). */
    private var lastRequest: HttpRequestBuilder? = null

    private fun server(status: HttpStatusCode = HttpStatusCode.OK, body: String = ""): HttpClient =
        HttpClient(MockEngine) {
            install(ContentNegotiation) {
                json(this.json)
            }
            mockEngine {
                addHandler { request: HttpRequestBuilder ->
                    lastRequest = request
                    HttpResponseBuilder(status).apply {
                        bodyText = body
                        header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    }
                }
            }
        }

    @Test
    fun `login exitoso devuelve el token`() = runBlocking {
        val client = server(
            status = HttpStatusCode.OK,
            body = json.encodeToString(mapOf("access_token" to "abc.def.ghi", "token_type" to "bearer")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.login("user@usipipo.com", "pass123")
        assertTrue(result.isSuccess)
        assertEquals("abc.def.ghi", result.getOrThrow())
        assertNotNull(lastRequest)
        assertEquals("/auth/login", lastRequest?.url?.path)
    }

    @Test
    fun `credenciales invalidas devuelve fallo 401`() = runBlocking {
        val client = server(
            status = HttpStatusCode.Unauthorized,
            body = json.encodeToString(mapOf("detail" to "Credenciales inválidas")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.login("user@usipipo.com", "wrong")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/auth/login", lastRequest?.url?.path)
    }

    @Test
    fun `email duplicado devuelve fallo 409`() = runBlocking {
        val client = server(
            status = HttpStatusCode.Conflict,
            body = json.encodeToString(mapOf("detail" to "Email ya registrado")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.register("user@usipipo.com", "pass123")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/auth/register", lastRequest?.url?.path)
    }

    @Test
    fun `getVpnConfig con token invalido devuelve fallo 401`() = runBlocking {
        val client = server(
            status = HttpStatusCode.Unauthorized,
            body = json.encodeToString(mapOf("detail" to "Token inválido")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.getVpnConfig("invalido")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/vpn/config", lastRequest?.url?.path)
        assertEquals("Bearer invalido", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `.conf malformado sin campo conf no se decodifica`() = runBlocking {
        val client = server(
            status = HttpStatusCode.OK,
            body = json.encodeToString(mapOf("otro" to "valor")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.getVpnConfig("tok")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/vpn/config", lastRequest?.url?.path)
        assertEquals("Bearer tok", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `cancel exitoso devuelve Unit y envia Bearer`() = runBlocking {
        val client = server(
            status = HttpStatusCode.NoContent,
            body = "",
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.cancel("tok")
        assertTrue(result.isSuccess)
        assertNotNull(lastRequest)
        assertEquals("/vpn/cancel", lastRequest?.url?.path)
        assertEquals("Bearer tok", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `cancel con token invalido devuelve fallo 401`() = runBlocking {
        val client = server(
            status = HttpStatusCode.Unauthorized,
            body = json.encodeToString(mapOf("detail" to "Token inválido")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.cancel("invalido")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/vpn/cancel", lastRequest?.url?.path)
    }

    @Test
    fun `activateSubscription exitoso devuelve Unit`() = runBlocking {
        val client = server(
            status = HttpStatusCode.OK,
            body = "",
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.activateSubscription("user@usipipo.com")
        assertTrue(result.isSuccess)
        assertNotNull(lastRequest)
        assertEquals("/admin/activate-subscription", lastRequest?.url?.path)
    }

    @Test
    fun `activateSubscription fallo devuelve fallo`() = runBlocking {
        val client = server(
            status = HttpStatusCode.InternalServerError,
            body = json.encodeToString(mapOf("detail" to "Error interno")),
        )
        val repo = UsipipoApiRepository(client)
        val result = repo.activateSubscription("user@usipipo.com")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/admin/activate-subscription", lastRequest?.url?.path)
    }
}
