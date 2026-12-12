package com.usipipo.vpn.ui.account

import com.usipipo.vpn.data.ConfigStore
import com.usipipo.vpn.data.UsipipoApiRepository
import com.usipipo.vpn.domain.SavedConfig
import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.FakeSharedPreferences
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private fun mockClient(
        dispatcher: CoroutineDispatcher,
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = "",
    ): HttpClient =
        HttpClient(
            MockEngine(
                handler = { request ->
                    respond(
                        content = ByteReadChannel(body),
                        status = status,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                },
                dispatcher = dispatcher,
            )
        ) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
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

    @Test
    fun `login exitoso guarda sesion y emite ui con session no nula`() = runTest {
        val testDispatcher = this.dispatcher
        Dispatchers.setMain(testDispatcher)
        try {
            val prefs = FakeSharedPreferences()
            val settings = AppSettings(prefs)
            val vm = AccountViewModel(
                UsipipoApiRepository(mockClient(
                    dispatcher = testDispatcher,
                    status = HttpStatusCode.OK,
                    body = """{"access_token":"tok-123","token_type":"bearer"}""",
                )),
                settings,
                FakeConfigStore(),
            )
            vm.login("user@usipipo.com", "pass123")
            advanceUntilIdle()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertEquals("user@usipipo.com", ui.session?.email)
            assertEquals("tok-123", ui.session?.token)
            assertEquals("tok-123", settings.authToken)
            assertEquals("user@usipipo.com", settings.authEmail)
            assertEquals("free", settings.authPlan)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `credenciales invalidas emiten error y no dejan sesion`() = runTest {
        val testDispatcher = this.dispatcher
        Dispatchers.setMain(testDispatcher)
        try {
            val prefs = FakeSharedPreferences()
            val settings = AppSettings(prefs)
            val vm = AccountViewModel(
                UsipipoApiRepository(mockClient(
                    dispatcher = testDispatcher,
                    status = HttpStatusCode.Unauthorized,
                    body = """{"detail":"Credenciales inválidas"}""",
                )),
                settings,
                FakeConfigStore(),
            )
            vm.login("user@usipipo.com", "wrong")
            advanceUntilIdle()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertNull(ui.session)
            assertTrue(ui.error != null && ui.error.isNotEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `logout borra ajustes y emite sesion nula`() = runTest {
        val testDispatcher = this.dispatcher
        Dispatchers.setMain(testDispatcher)
        try {
            val prefs = FakeSharedPreferences()
            val settings = AppSettings(prefs)
            val vm = AccountViewModel(
                UsipipoApiRepository(mockClient(
                    dispatcher = testDispatcher,
                    status = HttpStatusCode.OK,
                    body = """{"access_token":"tok","token_type":"bearer"}""",
                )),
                settings,
                FakeConfigStore(),
            )
            vm.login("user@usipipo.com", "pass123")
            advanceUntilIdle()
            assertTrue(settings.authToken.isNotEmpty())
            vm.logout()
            assertEquals("", settings.authToken)
            assertEquals("", settings.authEmail)
            assertNull(vm.ui.value.session)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `fetchVpnConfig guarda el conf en el almacen cifrado`() = runTest {
        val testDispatcher = this.dispatcher
        Dispatchers.setMain(testDispatcher)
        try {
            val prefs = FakeSharedPreferences()
            prefs.edit().putString("auth_token", "tok").apply()
            prefs.edit().putString("auth_email", "user@usipipo.com").apply()
            val settings = AppSettings(prefs)
            val store = FakeConfigStore()
            val vm = AccountViewModel(
                UsipipoApiRepository(mockClient(
                    dispatcher = testDispatcher,
                    status = HttpStatusCode.OK,
                    body = """{"conf":"[Interface]\nAddress = 10.66.66.2/24\n"}""",
                )),
                settings,
                store,
            )
            vm.fetchVpnConfig()
            advanceUntilIdle()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertNull(ui.error)
            assertEquals("usipipo-user@usipipo.com", store.saved?.first)
            assertTrue(store.saved?.second?.contains("[Interface]") == true)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `fetchVpnConfig sin token emite error`() = runTest {
        val testDispatcher = this.dispatcher
        Dispatchers.setMain(testDispatcher)
        try {
            val prefs = FakeSharedPreferences()
            val settings = AppSettings(prefs)
            val vm = AccountViewModel(
                UsipipoApiRepository(mockClient(
                    dispatcher = testDispatcher,
                )),
                settings,
                FakeConfigStore(),
            )
            vm.fetchVpnConfig()
            advanceUntilIdle()
            val ui = vm.ui.value
            assertFalse(ui.isLoading)
            assertTrue(ui.error != null && ui.error.isNotEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }
}
