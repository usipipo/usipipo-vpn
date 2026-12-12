package com.usipipo.vpn.ui.account

import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.domain.SavedConfig
import com.usipipo.vpn.data.UsipipoApiRepository
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.FakeSharedPreferences
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.client.engine.mock.respond
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestMainDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountViewModelTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val prefs = FakeSharedPreferences()
    private val settings = AppSettings(prefs)

    private fun mockClient(status: HttpStatusCode = HttpStatusCode.OK, body: String = ""): HttpClient =
        HttpClient(MockEngine) {
            install(ContentNegotiation) {
                json(this.json)
            }
            mockEngine {
                addHandler { request ->
                    respond(
                        content = ByteReadChannel(body),
                        status = status,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            }
        }

    private class FakeConfigStore : ConfigStore {
        override val configs = MutableStateFlow(emptyList<SavedConfig>())
        override val lastUsedId = MutableStateFlow<String?>(null)
        var saved: Pair<String, String>? = null
        override suspend fun add(name: String, configText: String): kotlin.Result<SavedConfig> {
            saved = name to configText
            return kotlin.Result.success(SavedConfig("id-usipipo", name))
        }
        override suspend fun readText(id: String): String? = null
        override suspend fun remove(id: String) {}
        override suspend fun setLastUsed(id: String) {}
        override suspend fun setFavorite(id: String, favorite: Boolean) {}
        override suspend fun rename(id: String, name: String): kotlin.Result<SavedConfig> =
            kotlin.Result.failure(UnsupportedOperationException())
        override suspend fun updateCountry(id: String, countryInfo: com.usipipo.vpn.domain.CountryInfo) {}
        override suspend fun clearGeoCache() {}
    }

    private fun newViewModel(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = "",
    ): AccountViewModel {
        val client = mockClient(status, body)
        val repository = UsipipoApiRepository(client)
        val store = FakeConfigStore()
        return AccountViewModel(repository, settings, store)
    }

    @Test
    fun `login exitoso guarda sesion y emite ui con session no nula`() = runBlocking {
        setMain(TestMainDispatcher())
        try {
            val vm = newViewModel(
                status = HttpStatusCode.OK,
                body = json.encodeToString(mapOf("access_token" to "tok-123", "token_type" to "bearer")),
            )
            vm.login("user@usipipo.com", "pass123")
            runCurrent()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertEquals("user@usipipo.com", ui.session?.email)
            assertEquals("tok-123", ui.session?.token)
            assertEquals("tok-123", settings.authToken)
            assertEquals("user@usipipo.com", settings.authEmail)
            assertEquals("free", settings.authPlan)
        } finally {
            resetMain()
        }
    }

    @Test
    fun `credenciales invalidas emiten error y no dejan sesion`() = runBlocking {
        setMain(TestMainDispatcher())
        try {
            val vm = newViewModel(
                status = HttpStatusCode.Unauthorized,
                body = json.encodeToString(mapOf("detail" to "Credenciales inválidas")),
            )
            vm.login("user@usipipo.com", "wrong")
            runCurrent()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertNull(ui.session)
            assertTrue(ui.error != null && ui.error.isNotEmpty())
        } finally {
            resetMain()
        }
    }

    @Test
    fun `logout borra ajustes y emite sesion nula`() = runBlocking {
        setMain(TestMainDispatcher())
        try {
            val vm = newViewModel(
                status = HttpStatusCode.OK,
                body = json.encodeToString(mapOf("access_token" to "tok", "token_type" to "bearer")),
            )
            vm.login("user@usipipo.com", "pass123")
            assertTrue(settings.authToken.isNotEmpty())
            vm.logout()
            assertEquals("", settings.authToken)
            assertEquals("", settings.authEmail)
            assertNull(vm.ui.value.session)
        } finally {
            resetMain()
        }
    }

    @Test
    fun `fetchVpnConfig guarda el conf en el almacen cifrado`() = runBlocking {
        setMain(TestMainDispatcher())
        try {
            prefs.edit().putString(AppSettings.KEY_AUTH_TOKEN, "tok").apply()
            prefs.edit().putString(AppSettings.KEY_AUTH_EMAIL, "user@usipipo.com").apply()
            val store = FakeConfigStore()
            val client = mockClient(
                status = HttpStatusCode.OK,
                body = json.encodeToString(mapOf("conf" to "[Interface]\nAddress = 10.66.66.2/24\n")),
            )
            val repository = UsipipoApiRepository(client)
            val vm = AccountViewModel(repository, settings, store)
            vm.fetchVpnConfig()
            runCurrent()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertNull(ui.error)
            assertEquals("user@usipipo.com", store.saved?.first)
            assertTrue(store.saved?.second?.contains("[Interface]") == true)
        } finally {
            resetMain()
        }
    }

    @Test
    fun `fetchVpnConfig sin sesion emite error y no guarda nada`() = runBlocking {
        setMain(TestMainDispatcher())
        try {
            val store = FakeConfigStore()
            val vm = newViewModel()
            vm.fetchVpnConfig()
            val ui = vm.ui.value
            assertTrue(ui.error != null)
            assertNull(store.saved)
        } finally {
            resetMain()
        }
    }
}
