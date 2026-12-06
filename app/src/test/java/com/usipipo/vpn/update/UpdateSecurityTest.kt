package com.usipipo.vpn.update

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateSecurityTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun fileWith(text: String): File = tmp.newFile().apply { writeText(text) }

    // ---- URL de descarga: solo las Releases de nuestro repositorio -------------------------

    @Test
    fun `acepta el APK de una Release de usipipo`() {
        assertTrue(
            UpdateDownloader.isAllowedUrl(
                "https://github.com/usipipo/usipipo-vpn/releases/download/v0.8.3/uSipipo.VPN-0.8.3.apk",
            ),
        )
    }

    @Test
    fun `rechaza otro repositorio, otro host, http y el truco del usuario en la URL`() {
        assertFalse(UpdateDownloader.isAllowedUrl("https://github.com/otro/repo/releases/download/v1/a.apk"))
        assertFalse(UpdateDownloader.isAllowedUrl("http://github.com/usipipo/usipipo-vpn/releases/download/v1/a.apk"))
        assertFalse(UpdateDownloader.isAllowedUrl("https://evil.example/usipipo/usipipo-vpn/releases/download/v1/a.apk"))
        assertFalse(UpdateDownloader.isAllowedUrl("https://github.com@evil.example/usipipo/usipipo-vpn/releases/download/a.apk"))
        assertFalse(UpdateDownloader.isAllowedUrl("https://github.com/usipipo/usipipo-vpn/archive/main.zip"))
        assertFalse(UpdateDownloader.isAllowedUrl(""))
    }

    @Test
    fun `tras las redirecciones solo vale github o su CDN por https`() {
        assertTrue(UpdateDownloader.isAllowedFinalUrl("https://github.com/usipipo/usipipo-vpn/releases/download/v1/a.apk"))
        assertTrue(UpdateDownloader.isAllowedFinalUrl("https://release-assets.githubusercontent.com/github-production-release-asset/1?x=y"))
        assertTrue(UpdateDownloader.isAllowedFinalUrl("https://objects.githubusercontent.com/abc"))
        assertFalse(UpdateDownloader.isAllowedFinalUrl("http://objects.githubusercontent.com/abc"))
        assertFalse(UpdateDownloader.isAllowedFinalUrl("https://githubusercontent.com.evil.example/abc"))
        assertFalse(UpdateDownloader.isAllowedFinalUrl("https://evilgithub.com/abc"))
        assertFalse(UpdateDownloader.isAllowedFinalUrl("no es una url"))
    }

    // ---- Huella SHA-256 --------------------------------------------------------------------

    @Test
    fun `sha256 de abc coincide con el vector de referencia`() {
        val abc = fileWith("abc")

        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            Sha256.hex(abc),
        )
    }

    @Test
    fun `sha256 de un archivo vacio coincide con el vector de referencia`() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            Sha256.hex(fileWith("")),
        )
    }

    @Test
    fun `la comprobacion de huella acepta la correcta sin importar mayusculas`() {
        val abc = fileWith("abc")

        assertNull(ApkVerifier.checkSha(abc, "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"))
        assertNull(ApkVerifier.checkSha(abc, "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD"))
    }

    @Test
    fun `la comprobacion de huella rechaza una descarga alterada`() {
        val alterado = fileWith("abd")

        val problema = ApkVerifier.checkSha(
            alterado,
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        )

        assertTrue(problema?.contains("huella") == true)
    }

    @Test
    fun `sin huella publicada no se bloquea la descarga`() {
        assertNull(ApkVerifier.checkSha(fileWith("abc"), null))
    }
}
