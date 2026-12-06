package com.usipipo.vpn.update

import java.io.File
import java.security.MessageDigest

/** Huella SHA-256 de un archivo, en hexadecimal minúscula. */
object Sha256 {

    fun hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_BYTES)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private const val BUFFER_BYTES = 64 * 1024
}
