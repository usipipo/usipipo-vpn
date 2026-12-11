package com.usipipo.vpn.data

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.json.serializer.KotlinxSerializationSerializer
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.statement.HttpResponseBuilder
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.mock.addHandler
import io.ktor.mock.mockEngine
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToString
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UsipipoApiRepositoryTest {

    private val json = Json { ignoreUnknownKeys = true }

    /** Último request HTTP que llegó al mock (para validar endpoint y headers). */
    private var lastRequest: HttpRequestBuilder? = null

    private fun server(configure: HttpRequestBuilder.() -> Unit): HttpClient = HttpClient(MockEngine) {
        install(ContentNegotiation) {
            serializer = KotlinxSerializationSerializer(json)
        }
        mockEngine {
            addHandler { request: HttpRequestBuilder, _, _ ->
                lastRequest = request
                val builder = HttpRequestBuilder()
                configure(builder)
                val response = builder.build()
                if (response.status == null) {
                    HttpResponseBuilder(HttpStatusCode.OK)
                } else {
                    HttpResponseBuilder(response.status).apply {
                        bodyText = response.bodyText ?: ""
                        header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    }
                }
            }
        }
    }

    private fun ok(body: String): HttpResponseBuilder =
        HttpResponseBuilder(HttpStatusCode.OK).apply { bodyText = body }

    @Test
    fun `login exitoso devuelve el token`() = runBlocking {
        val client = server {
            status = HttpStatusCode.OK
            bodyText = encodeToString(json, mapOf("access_token" to "abc.def.ghi", "token_type" to "bearer"))
        }
        val repo = UsipipoApiRepository(client)
        val result = repo.login("user@usipipo.com", "pass123")
        assertTrue(result.isSuccess)
        assertEquals("abc.def.ghi", result.getOrThrow())
        assertNotNull(lastRequest)
        assertEquals("/auth/login", lastRequest?.url?.path)
    }

    @Test
    fun `credenciales invalidas devuelve fallo 401`() = runBlocking {
        val client = server {
            status = HttpStatusCode.Unauthorized
            bodyText = encodeToString(json, mapOf("detail" to "Credenciales inválidas"))
        }
        val repo = UsipipoApiRepository(client)
        val result = repo.login("user@usipipo.com", "wrong")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/auth/login", lastRequest?.url?.path)
    }

    @Test
    fun `email duplicado devuelve fallo 409`() = runBlocking {
        val client = server {
            status = HttpStatusCode.Conflict
            bodyText = encodeToString(json, mapOf("detail" to "Email ya registrado"))
        }
        val repo = UsipipoApiRepository(client)
        val result = repo.register("user@usipipo.com", "pass123")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/auth/register", lastRequest?.url?.path)
    }

    @Test
    fun `getVpnConfig con token invalido devuelve fallo 401`() = runBlocking {
        val client = server {
            status = HttpStatusCode.Unauthorized
            bodyText = encodeToString(json, mapOf("detail" to "Token inválido"))
        }
        val repo = UsipipoApiRepository(client)
        val result = repo.getVpnConfig("invalido")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/vpn/config", lastRequest?.url?.path)
        assertEquals("Bearer invalido", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `.conf malformado sin campo conf no se decodifica`() = runBlocking {
        val client = server {
            status = HttpStatusCode.OK
            bodyText = encodeToString(json, mapOf("otro" to "valor"))
        }
        val repo = UsipipoApiRepository(client)
        val result = repo.getVpnConfig("tok")
        assertTrue(result.isFailure)
        assertNotNull(lastRequest)
        assertEquals("/vpn/config", lastRequest?.url?.path)
        assertEquals("Bearer tok", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }
}
