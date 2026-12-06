package com.usipipo.vpn.data.geo

import com.usipipo.vpn.domain.SavedConfig
import com.usipipo.vpn.ui.home.FakeConfigStore
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ServerLocatorTest {

    private val conf = "[Interface]\nPrivateKey = x\n\n[Peer]\nEndpoint = vpn.ejemplo.org:51820\n"
    private val store = FakeConfigStore(
        configs = listOf(SavedConfig("a", "casa")),
        texts = mapOf("a" to conf),
    )

    private class FakeTransport(
        private val response: () -> HttpResponse,
    ) : HttpTransport {
        val urls = mutableListOf<String>()
        override suspend fun get(url: String): HttpResponse {
            urls += url
            return response()
        }
    }

    private val ok = """{"success":true,"latitude":52.52,"longitude":13.405}"""

    private fun locator(transport: HttpTransport, ip: String? = "203.0.113.7") =
        ServerLocator(store, transport) { ip }

    @Test
    fun `devuelve la posicion y consulta ipwho con la IP resuelta`() = runTest {
        val transport = FakeTransport { HttpResponse(200, ok) }
        val result = locator(transport).locate("a")
        assertEquals(ServerLocation(52.52, 13.405), result)
        assertEquals(listOf("https://ipwho.is/203.0.113.7"), transport.urls)
    }

    @Test
    fun `la segunda consulta de la misma IP sale de la cache`() = runTest {
        val transport = FakeTransport { HttpResponse(200, ok) }
        val loc = locator(transport)
        loc.locate("a")
        assertNotNull(loc.locate("a"))
        assertEquals(1, transport.urls.size)
    }

    @Test
    fun `un fallo de red es sin posicion y no se cachea`() = runTest {
        var falla = true
        val transport = FakeTransport { if (falla) throw IOException("sin red") else HttpResponse(200, ok) }
        val loc = locator(transport)
        assertNull(loc.locate("a"))
        falla = false
        assertNotNull(loc.locate("a"))
    }

    @Test
    fun `un codigo distinto de 200 es sin posicion`() = runTest {
        assertNull(locator(FakeTransport { HttpResponse(429, "") }).locate("a"))
    }

    @Test
    fun `si el host no resuelve a una IP valida no se consulta`() = runTest {
        val transport = FakeTransport { HttpResponse(200, ok) }
        assertNull(locator(transport, ip = null).locate("a"))
        assertNull(locator(transport, ip = "no-es-ip").locate("a"))
        assertEquals(0, transport.urls.size)
    }

    @Test
    fun `un perfil sin texto es sin posicion`() = runTest {
        val transport = FakeTransport { HttpResponse(200, ok) }
        assertNull(locator(transport).locate("no-existe"))
    }

    @Test
    fun `parseServerLocation rechaza respuestas invalidas`() {
        assertNull(parseServerLocation("no es json"))
        assertNull(parseServerLocation("""{"success":false}"""))
        assertNull(parseServerLocation("""{"success":true}"""))
        assertNull(parseServerLocation("""{"success":true,"latitude":95.0,"longitude":0.0}"""))
        assertNull(parseServerLocation("""{"success":true,"latitude":0.0,"longitude":200.0}"""))
    }

    @Test
    fun `endpointHost soporta host, IPv4 e IPv6 entre corchetes`() {
        assertEquals("vpn.ejemplo.org", endpointHost("vpn.ejemplo.org:51820"))
        assertEquals("203.0.113.7", endpointHost("203.0.113.7:51820"))
        assertEquals("2001:db8::1", endpointHost("[2001:db8::1]:51820"))
        assertNull(endpointHost(":51820"))
    }
}
