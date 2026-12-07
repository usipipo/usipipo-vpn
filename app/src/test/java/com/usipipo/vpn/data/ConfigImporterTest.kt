package com.usipipo.vpn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** El importador es la puerta de entrada de los perfiles: un `.conf` roto no puede crashear. */
class ConfigImporterTest {

    private val importer = ConfigImporter()

    @Test
    fun `un conf valido se normaliza sin comentarios`() {
        val resultado = importer.parse(conf())

        assertTrue(resultado.isSuccess)
        val texto = resultado.getOrThrow()
        assertTrue(texto.contains("[Interface]"))
        assertTrue(texto.contains("[Peer]"))
        assertTrue("los comentarios deben desaparecer", !texto.contains("#"))
    }

    @Test
    fun `un conf vacio falla sin crashear`() {
        val resultado = importer.parse("   ")

        assertTrue(resultado.exceptionOrNull() is InvalidConfigException)
    }

    @Test
    fun `un conf malformado falla con InvalidConfigException`() {
        val resultado = importer.parse("esto no es un conf\nsin secciones")

        assertTrue(resultado.exceptionOrNull() is InvalidConfigException)
    }

    @Test
    fun `un conf con clave invalida falla sin crashear`() {
        val resultado = importer.parse(conf().replace("PrivateKey = c1X3i1SeWVfHBDEYVA7IwJ4KiIb5OY5jgobosZdvtys=", "PrivateKey = no-es-una-clave"))

        assertTrue(resultado.exceptionOrNull() is InvalidConfigException)
    }

    @Test
    fun `un conf enorme falla sin crashear`() {
        val resultado = importer.parse("#".repeat(64 * 1024 + 1))

        assertTrue(resultado.exceptionOrNull() is InvalidConfigException)
    }

    @Test
    fun `el resultado valido se puede volver a parsear`() {
        val texto = importer.parse(conf()).getOrThrow()

        assertEquals(texto, importer.parse(texto).getOrThrow())
    }

    private fun conf(): String = buildString {
        append("# un comentario\n")
        append("[Interface]\n")
        append("PrivateKey = c1X3i1SeWVfHBDEYVA7IwJ4KiIb5OY5jgobosZdvtys=\n")
        append("Address = 10.0.0.2/32\n")
        append("DNS = 1.1.1.1\n")
        append("\n")
        append("[Peer]\n")
        append("PublicKey = LvgFZ6NZXTEL5/jc4CXF2zCMcXa3nrSIM8b/r/+8kt0=\n")
        append("AllowedIPs = 0.0.0.0/0\n")
        append("Endpoint = 1.2.3.4:51820\n")
    }
}
