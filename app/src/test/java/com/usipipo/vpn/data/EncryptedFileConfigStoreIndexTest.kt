package com.usipipo.vpn.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Invariantes del índice: nombre no vacío, nombre único y el índice coincide con los
 * archivos cifrados que hay en disco.
 */
class EncryptedFileConfigStoreIndexTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `al reabrir se recuperan los perfiles guardados`() = runTest {
        val dir = tmp.newFolder("configs")
        val store = EncryptedFileConfigStore(dir, IdentityCrypto())
        store.add("Casa", "contenido").getOrThrow()

        val reopened = EncryptedFileConfigStore(dir, IdentityCrypto())

        assertEquals(listOf("Casa"), reopened.configs.value.map { it.name })
    }

    @Test
    fun `un perfil sin archivo se descarta al reabrir`() {
        val dir = tmp.newFolder("configs")
        File(dir, "abc.enc").writeBytes(byteArrayOf(1))
        File(dir, "index.json").writeText("""{"configs":[{"id":"abc","name":"Casa"}]}""")

        val store = EncryptedFileConfigStore(dir, IdentityCrypto())

        assertTrue(store.configs.value.isEmpty())
    }

    @Test
    fun `un nombre vacio en el indice se descarta`() {
        val dir = tmp.newFolder("configs")
        File(dir, "abc.enc").writeBytes(byteArrayOf(1))
        File(dir, "index.json").writeText("""{"configs":[{"id":"abc","name":"  "}]}""")

        val store = EncryptedFileConfigStore(dir, IdentityCrypto())

        assertTrue(store.configs.value.isEmpty())
    }

    @Test
    fun `nombres repetidos en el indice se descartan`() {
        val dir = tmp.newFolder("configs")
        File(dir, "abc.enc").writeBytes(byteArrayOf(1))
        File(dir, "def.enc").writeBytes(byteArrayOf(1))
        File(dir, "index.json").writeText(
            """{"configs":[{"id":"abc","name":"Casa"},{"id":"def","name":"casa"}]}""",
        )

        val store = EncryptedFileConfigStore(dir, IdentityCrypto())

        assertEquals(listOf("Casa"), store.configs.value.map { it.name })
    }

    @Test
    fun `un archivo sin entrada en el indice se elimina`() {
        val dir = tmp.newFolder("configs")
        File(dir, "huerfano.enc").writeBytes(byteArrayOf(1))
        File(dir, "abc.enc").writeBytes(byteArrayOf(1))
        File(dir, "index.json").writeText("""{"configs":[{"id":"abc","name":"Casa"}]}""")

        EncryptedFileConfigStore(dir, IdentityCrypto())

        assertFalse(File(dir, "huerfano.enc").exists())
        assertTrue(File(dir, "abc.enc").exists())
    }

    @Test
    fun `el indice se reescribe sin las entradas invalidas`() {
        val dir = tmp.newFolder("configs")
        File(dir, "abc.enc").writeBytes(byteArrayOf(1))
        File(dir, "index.json").writeText("""{"configs":[{"id":"abc","name":""}]}""")

        EncryptedFileConfigStore(dir, IdentityCrypto())

        assertFalse(File(dir, "index.json").readText().contains("\"name\":\"\""))
    }
}
