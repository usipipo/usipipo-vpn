package com.usipipo.vpn.update

import java.io.File
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Orquesta «descargar, verificar e instalar» y publica cada etapa en [phase].
 *
 * No toca Android directamente: todo lo que sí lo hace (permiso, descarga, verificación,
 * instalador) llega como función, así el orden y los errores se prueban en la JVM.
 */
class UpdateInstallRunner(
    private val scope: CoroutineScope,
    private val phase: MutableStateFlow<UpdatePhase>,
    private val canInstall: () -> Boolean,
    private val destination: (ReleaseInfo) -> File,
    private val download: suspend (url: String, dest: File, expectedBytes: Long?, onProgress: (Int) -> Unit) -> Unit,
    private val verify: (file: File, expectedSha256: String?) -> String?,
    private val install: (File) -> Unit,
    private val ioContext: CoroutineContext = Dispatchers.IO,
    private val log: (message: String, error: Throwable?) -> Unit = { _, _ -> },
) {

    private var job: Job? = null

    /** Empieza la actualización; si ya hay una en curso no hace nada. */
    fun start(info: ReleaseInfo) {
        if (job?.isActive == true) return
        val apk = info.apk
        if (apk == null) {
            phase.value = UpdatePhase.Failed(NO_APK)
            return
        }
        if (!canInstall()) {
            phase.value = UpdatePhase.NeedsPermission
            return
        }
        val dest = destination(info)
        job = scope.launch {
            // Etapa en curso, capturada al entrar a cada bloque: el catch la usa para
            // clasificar el error sin depender de phase.value (que ya pudo avanzar).
            var installing = false
            try {
                phase.value = UpdatePhase.Downloading(0)
                log("descargando ${info.version}", null)
                withContext(ioContext) {
                    dest.parentFile?.mkdirs()
                    dest.parentFile?.listFiles()?.forEach { if (it.isFile) it.delete() }
                    download(apk.url, dest, apk.sizeBytes) { percent ->
                        phase.value = UpdatePhase.Downloading(percent)
                    }
                }
                phase.value = UpdatePhase.Verifying
                val problem = withContext(ioContext) { verify(dest, apk.sha256) }
                if (problem != null) {
                    log("la verificación rechazó el APK: $problem", null)
                    dest.delete()
                    phase.value = UpdatePhase.Failed(problem)
                    return@launch
                }
                phase.value = UpdatePhase.Installing
                installing = true
                withContext(ioContext) { install(dest) }
            } catch (e: CancellationException) {
                dest.delete()
                phase.value = UpdatePhase.Idle
                throw e
            } catch (e: Exception) {
                dest.delete()
                log("la actualización falló", e)
                phase.value = UpdatePhase.Failed(if (installing) INSTALL_FAILED else DOWNLOAD_FAILED)
            }
        }
    }

    /** Cancela la descarga en curso y vuelve a reposo. */
    fun cancel() {
        job?.cancel()
    }

    /** Vuelve a reposo sin tocar nada más (cerrar el aviso de error o de permiso). */
    fun reset() {
        phase.value = UpdatePhase.Idle
    }

    private companion object {
        const val NO_APK = "Esta versión no incluye un APK descargable."
        const val DOWNLOAD_FAILED = "No se pudo descargar la actualización. Revisa tu conexión."
        const val INSTALL_FAILED = "No se pudo iniciar la instalación."
    }
}
