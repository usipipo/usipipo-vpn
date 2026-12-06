package com.usipipo.vpn.update

import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Descarga el APK dentro de la app, con progreso y solo desde las Releases de nuestro
 * repositorio. GitHub redirige la descarga a su CDN: la URL inicial y la final se validan.
 */
class UpdateDownloader {

    /**
     * Guarda [url] en [dest] avisando del avance (0-100) en [onProgress]. Lanza si la URL no
     * está permitida, si GitHub no responde 200 o si el archivo queda más corto de lo esperado
     * ([expectedBytes]).
     */
    suspend fun download(
        url: String,
        dest: File,
        expectedBytes: Long?,
        onProgress: (Int) -> Unit,
    ) = withContext(Dispatchers.IO) {
        require(isAllowedUrl(url)) { "URL de descarga no permitida" }
        dest.parentFile?.mkdirs()
        dest.delete()

        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        try {
            val status = connection.responseCode
            check(status == HttpURLConnection.HTTP_OK) { "GitHub respondió $status" }
            // Tras las redirecciones, `url` ya es la dirección final del contenido.
            check(isAllowedFinalUrl(connection.url.toString())) { "La descarga acabó en un servidor no permitido" }
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: expectedBytes ?: UNKNOWN_SIZE
            connection.inputStream.use { input ->
                dest.outputStream().use { output ->
                    val buffer = ByteArray(BUFFER_BYTES)
                    var done = 0L
                    var last = -1
                    while (true) {
                        ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        done += read
                        if (total > 0) {
                            val percent = (done * 100 / total).toInt().coerceIn(0, 100)
                            if (percent != last) {
                                last = percent
                                onProgress(percent)
                            }
                        }
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
        if (expectedBytes != null && dest.length() != expectedBytes) {
            dest.delete()
            error("La descarga quedó incompleta")
        }
    }

    companion object {
        private const val ALLOWED_PREFIX = "https://github.com/usipipo/usipipo-vpn/releases/download/"
        private const val USER_AGENT = "usipipo-vpn-android"
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val BUFFER_BYTES = 32 * 1024
        private const val UNKNOWN_SIZE = -1L

        /** Solo los archivos de las Releases de este repositorio, por https. */
        fun isAllowedUrl(url: String): Boolean = url.startsWith(ALLOWED_PREFIX)

        /** Tras redirigir, solo `github.com` o el CDN de GitHub (`*.githubusercontent.com`), por https. */
        fun isAllowedFinalUrl(url: String): Boolean {
            val uri = runCatching { URI(url) }.getOrNull() ?: return false
            val host = uri.host ?: return false
            return uri.scheme == "https" && (host == "github.com" || host.endsWith(".githubusercontent.com"))
        }
    }
}
