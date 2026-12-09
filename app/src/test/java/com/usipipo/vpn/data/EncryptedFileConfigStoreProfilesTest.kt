package com.usipipo.vpn.data

import com.usipipo.vpn.domain.CountryInfo
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Operaciones del almacén que hasta ahora no tenían cobertura propia. */
class EncryptedFileConfigStoreProfilesTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `anadir guarda el texto y lo devuelve al leerlo`() = runTest {
        val store = store()

        val saved = store.add("Casa", "contenido").getOrThrow()

        assertEquals("contenido", store.readText(saved.id))
        assertEquals(listOf("Casa"), store.configs.value.map { it.name })
    }

    @Test
    fun `anadir persiste el indice en disco ademas de en memoria`() = runTest {
        val store = store()

        val saved = store.add("Casa", "contenido").getOrThrow()

        val indexFile = File(tmp.root, "configs/index.json")
        val index = indexFile.readText().takeIf { it.isNotEmpty() } ?: error("index vacio")
        assertTrue(index.contains(saved.id))
        assertTrue(index.contains("Casa"))
        assertEquals(saved.id, store.lastUsedId.value)
    }

    @Test
    fun `anadir deja el perfil nuevo como ultima usada`() = runTest {
        val store = store()

        val saved = store.add("Casa", "contenido").getOrThrow()

        assertEquals(saved.id, store.lastUsedId.value)
    }

    @Test
    fun `un nombre vacio no se puede guardar`() = runTest {
        val store = store()

        val result = store.add("   ", "contenido")

        assertTrue(result.isFailure)
        assertTrue(store.configs.value.isEmpty())
    }

    @Test
    fun `un nombre repetido no se puede guardar`() = runTest {
        val store = store()
        store.add("Casa", "contenido").getOrThrow()

        val result = store.add("casa", "otro")

        assertTrue(result.exceptionOrNull() is DuplicateNameException)
        assertEquals(1, store.configs.value.size)
    }

    @Test
    fun `eliminar borra el perfil y su archivo`() = runTest {
        val store = store()
        val saved = store.add("Casa", "contenido").getOrThrow()

        store.remove(saved.id)

        assertTrue(store.configs.value.isEmpty())
        assertNull(store.lastUsedId.value)
        assertNull(store.readText(saved.id))
    }

    @Test
    fun `eliminar un id desconocido no cambia nada`() = runTest {
        val store = store()
        store.add("Casa", "contenido").getOrThrow()

        store.remove("no-existe")

        assertEquals(1, store.configs.value.size)
    }

    @Test
    fun `marcar como ultima usada solo acepta ids existentes`() = runTest {
        val store = store()
        val saved = store.add("Casa", "contenido").getOrThrow()

        store.setLastUsed("no-existe")

        assertEquals(saved.id, store.lastUsedId.value)
    }

    @Test
    fun `leer un id desconocido devuelve null`() = runTest {
        val store = store()

        assertNull(store.readText("no-existe"))
    }

    @Test
    fun `la cache de pais se borra en todos los perfiles`() = runTest {
        val store = store()
        val casa = store.add("Casa", "contenido").getOrThrow()
        val trabajo = store.add("Trabajo", "contenido").getOrThrow()
        val pais = CountryInfo("1.2.3.4", "DE", "Germany", 1000L)
        store.updateCountry(casa.id, pais)
        store.updateCountry(trabajo.id, pais)

        store.clearGeoCache()

        assertTrue(store.configs.value.all { it.countryCode == null && it.countryFetchedAt == null })
    }

    private fun store(): EncryptedFileConfigStore =
        EncryptedFileConfigStore(tmp.newFolder("configs"), IdentityCrypto())
}
