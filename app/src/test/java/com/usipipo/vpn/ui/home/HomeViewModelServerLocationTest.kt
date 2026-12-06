package com.usipipo.vpn.ui.home

import com.usipipo.vpn.data.geo.HttpResponse
import com.usipipo.vpn.data.geo.HttpTransport
import com.usipipo.vpn.data.geo.ServerLocation
import com.usipipo.vpn.data.geo.ServerLocator
import com.usipipo.vpn.domain.SavedConfig
import com.usipipo.vpn.domain.TunnelState
import com.usipipo.vpn.quickconnect.FakeTunnelConnector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelServerLocationTest {

    private val conf = "[Peer]\nEndpoint = 203.0.113.7:51820\n"
    private val store = FakeConfigStore(
        configs = listOf(SavedConfig("a", "Casa")),
        texts = mapOf("a" to conf),
    )
    private val transport = object : HttpTransport {
        override suspend fun get(url: String) =
            HttpResponse(200, """{"success":true,"latitude":10.0,"longitude":20.0}""")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(tunnel: FakeTunnelManager, withLocator: Boolean = true) = HomeViewModel(
        store,
        tunnel,
        FakeTunnelConnector(),
        serverLocator = if (withLocator) ServerLocator(store, transport) { it } else null,
    )

    @Test
    fun `al conectar expone la posicion del servidor y al desconectar la borra`() = runTest {
        val tunnel = FakeTunnelManager()
        val vm = viewModel(tunnel)
        assertNull(vm.serverLocation.value)

        tunnel.emit(TunnelState.Connected("a"))
        assertEquals(ServerLocation(10.0, 20.0), vm.serverLocation.value)

        tunnel.emit(TunnelState.Disconnected)
        assertNull(vm.serverLocation.value)
    }

    @Test
    fun `mientras conecta todavia no hay posicion`() = runTest {
        val tunnel = FakeTunnelManager()
        val vm = viewModel(tunnel)
        tunnel.emit(TunnelState.Connecting("a"))
        assertNull(vm.serverLocation.value)
    }

    @Test
    fun `sin localizador el mapa nunca se ilumina`() = runTest {
        val tunnel = FakeTunnelManager()
        val vm = viewModel(tunnel, withLocator = false)
        tunnel.emit(TunnelState.Connected("a"))
        assertNull(vm.serverLocation.value)
    }
}
