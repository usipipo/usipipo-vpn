package com.usipipo.vpn.update

import java.io.File
import java.io.IOException
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateInstallRunnerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val apk = ApkAsset("uSipipo.VPN-0.9.0.apk", "https://github.com/usipipo/usipipo-vpn/releases/download/v0.9.0/a.apk", 1000L, "ab".repeat(32))
    private val info = ReleaseInfo(Version(0, 9, 0), "https://github.com/usipipo/usipipo-vpn/releases/tag/v0.9.0", null, apk)

    private val phase = MutableStateFlow<UpdatePhase>(UpdatePhase.Idle)
    private var downloads = 0
    private var installs = 0

    private fun TestScope.runner(
        canInstall: Boolean = true,
        download: suspend (String, File, Long?, (Int) -> Unit) -> Unit = { _, dest, _, _ -> dest.writeText("apk") },
        verify: (File, String?) -> String? = { _, _ -> null },
        install: (File) -> Unit = { installs++ },
        scope: CoroutineScope = this,
    ) = UpdateInstallRunner(
        scope = scope,
        phase = phase,
        canInstall = { canInstall },
        destination = { File(tmp.root, "updates/v${it.version}.apk") },
        download = { url, dest, expected, onProgress ->
            downloads++
            download(url, dest, expected, onProgress)
        },
        verify = verify,
        install = install,
        ioContext = EmptyCoroutineContext,
    )

    @Test
    fun `sin apk en el release falla sin descargar nada`() = runTest {
        runner().start(info.copy(apk = null))
        advanceUntilIdle()

        assertTrue(phase.value is UpdatePhase.Failed)
        assertEquals(0, downloads)
    }

    @Test
    fun `sin permiso de instalar pide el permiso y no descarga`() = runTest {
        runner(canInstall = false).start(info)
        advanceUntilIdle()

        assertEquals(UpdatePhase.NeedsPermission, phase.value)
        assertEquals(0, downloads)
    }

    @Test
    fun `flujo completo descarga verifica e instala en ese orden`() = runTest {
        val seen = mutableListOf<UpdatePhase>()
        var receivedUrl: String? = null
        var receivedExpected: Long? = null
        var receivedSha: String? = null
        val r = runner(
            download = { url, dest, expected, onProgress ->
                receivedUrl = url
                receivedExpected = expected
                seen += phase.value
                onProgress(50)
                seen += phase.value
                dest.writeText("apk")
            },
            verify = { _, sha ->
                receivedSha = sha
                seen += phase.value
                null
            },
            install = {
                seen += phase.value
                installs++
            },
        )

        r.start(info)
        advanceUntilIdle()

        assertEquals(
            listOf(
                UpdatePhase.Downloading(0),
                UpdatePhase.Downloading(50),
                UpdatePhase.Verifying,
                UpdatePhase.Installing,
            ),
            seen,
        )
        assertEquals(apk.url, receivedUrl)
        assertEquals(1000L, receivedExpected)
        assertEquals(apk.sha256, receivedSha)
        assertEquals(1, installs)
        assertEquals(UpdatePhase.Installing, phase.value)
    }

    @Test
    fun `si la verificacion falla no instala, borra el archivo y muestra el motivo`() = runTest {
        runner(verify = { _, _ -> "La descarga está dañada" }).start(info)
        advanceUntilIdle()

        assertEquals(UpdatePhase.Failed("La descarga está dañada"), phase.value)
        assertEquals(0, installs)
        assertFalse(File(tmp.root, "updates/v0.9.0.apk").exists())
    }

    @Test
    fun `si la descarga falla avisa de la conexion y borra lo descargado`() = runTest {
        runner(
            download = { _, dest, _, _ ->
                dest.writeText("a medias")
                throw IOException("sin red")
            },
        ).start(info)
        advanceUntilIdle()

        val failed = phase.value as UpdatePhase.Failed
        assertTrue(failed.reason.contains("descargar"))
        assertEquals(0, installs)
        assertFalse(File(tmp.root, "updates/v0.9.0.apk").exists())
    }

    @Test
    fun `si no se puede iniciar la instalacion lo dice`() = runTest {
        runner(install = { throw IllegalStateException("sesion") }).start(info)
        advanceUntilIdle()

        val failed = phase.value as UpdatePhase.Failed
        assertTrue(failed.reason.contains("instalación"))
    }

    @Test
    fun `cancelar durante la descarga vuelve a reposo y borra el archivo`() = runTest {
        val r = runner(
            download = { _, dest, _, _ ->
                dest.writeText("a medias")
                awaitCancellation()
            },
        )

        r.start(info)
        runCurrent()
        assertEquals(UpdatePhase.Downloading(0), phase.value)

        r.cancel()
        advanceUntilIdle()

        assertEquals(UpdatePhase.Idle, phase.value)
        assertFalse(File(tmp.root, "updates/v0.9.0.apk").exists())
    }

    @Test
    fun `empezar de nuevo mientras ya descarga no lanza otra descarga`() = runTest {
        val r = runner(download = { _, _, _, _ -> awaitCancellation() })

        r.start(info)
        runCurrent()
        r.start(info)
        runCurrent()

        assertEquals(1, downloads)
        r.cancel()
        advanceUntilIdle()
    }

    @Test
    fun `reset devuelve el estado a reposo`() = runTest {
        runner(canInstall = false).also {
            it.start(info)
            advanceUntilIdle()
            assertEquals(UpdatePhase.NeedsPermission, phase.value)

            it.reset()
        }

        assertEquals(UpdatePhase.Idle, phase.value)
    }

    @Test
    fun `antes de descargar limpia las descargas anteriores`() = runTest {
        val old = File(tmp.root, "updates/v0.8.0.apk").apply {
            parentFile?.mkdirs()
            writeText("vieja")
        }

        runner().start(info)
        advanceUntilIdle()

        assertFalse(old.exists())
    }
}
