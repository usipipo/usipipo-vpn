package com.usipipo.vpn.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseParserAssetsTest {

    private val sha = "7a746a5fb2ed47ad657a8d7fac2b561052d942aa2d95fca9f37dafacb0552680"

    private fun release(assets: String) = "{\"tag_name\":\"v0.8.3\"," +
        "\"html_url\":\"https://github.com/usipipo/usipipo-vpn/releases/tag/v0.8.3\"," +
        "\"assets\":$assets}"

    private fun asset(name: String, url: String, size: Long, digest: String?) =
        "{\"name\":\"$name\",\"browser_download_url\":\"$url\",\"size\":$size," +
            "\"digest\":${digest?.let { "\"$it\"" }}}"

    @Test
    fun `lee el apk con su tamano y su huella sha256`() {
        val url = "https://github.com/usipipo/usipipo-vpn/releases/download/v0.8.3/uSipipo.VPN-0.8.3.apk"
        val json = release("[${asset("uSipipo.VPN-0.8.3.apk", url, 16435833, "sha256:$sha")}]")

        val apk = ReleaseParser.parse(json)?.apk

        assertEquals(ApkAsset("uSipipo.VPN-0.8.3.apk", url, 16435833L, sha), apk)
    }

    @Test
    fun `sin assets no hay apk`() {
        assertNull(ReleaseParser.parse(release("[]"))?.apk)
    }

    @Test
    fun `sin la clave assets no hay apk`() {
        val json = "{\"tag_name\":\"v0.8.3\"," +
            "\"html_url\":\"https://github.com/usipipo/usipipo-vpn/releases/tag/v0.8.3\"}"

        assertNull(ReleaseParser.parse(json)?.apk)
    }

    @Test
    fun `ignora los assets que no son apk`() {
        val json = release(
            "[${asset("notas.txt", "https://github.com/x/notas.txt", 10, null)}," +
                "${asset("app.APK", "https://github.com/x/app.APK", 20, null)}]",
        )

        assertEquals("app.APK", ReleaseParser.parse(json)?.apk?.name)
    }

    @Test
    fun `una huella que no es sha256 valida se descarta pero el apk se conserva`() {
        val json = release("[${asset("a.apk", "https://github.com/x/a.apk", 5, "md5:abc")}]")

        val apk = ReleaseParser.parse(json)?.apk

        assertEquals("a.apk", apk?.name)
        assertNull(apk?.sha256)
    }

    @Test
    fun `una huella sha256 con longitud incorrecta se descarta`() {
        val json = release("[${asset("a.apk", "https://github.com/x/a.apk", 5, "sha256:abcd")}]")

        assertNull(ReleaseParser.parse(json)?.apk?.sha256)
    }

    @Test
    fun `sin digest la huella es nula`() {
        val json = release("[${asset("a.apk", "https://github.com/x/a.apk", 5, null)}]")

        assertNull(ReleaseParser.parse(json)?.apk?.sha256)
    }

    @Test
    fun `un apk sin url de descarga se ignora`() {
        val json = release("[{\"name\":\"a.apk\",\"size\":5}]")

        assertNull(ReleaseParser.parse(json)?.apk)
    }

    @Test
    fun `la huella se normaliza a minusculas`() {
        val json = release("[${asset("a.apk", "https://github.com/x/a.apk", 5, "sha256:${sha.uppercase()}")}]")

        assertEquals(sha, ReleaseParser.parse(json)?.apk?.sha256)
    }
}
