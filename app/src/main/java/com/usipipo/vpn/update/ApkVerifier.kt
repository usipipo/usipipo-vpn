package com.usipipo.vpn.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.security.MessageDigest

/** Huellas SHA-256 de los certificados de firma de un paquete. */
internal object CertInfo {

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString(":") { "%02X".format(it) }

    fun fingerprints(info: PackageInfo): Set<String> {
        val signatures: Array<Signature>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return signatures.orEmpty().map { sha256(it.toByteArray()) }.toSet()
    }

    @Suppress("DEPRECATION")
    fun flags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
}

/**
 * Comprobaciones antes de instalar. Android vuelve a validar la firma al instalar; esto
 * da un error claro en lugar de un rechazo genérico del sistema.
 */
object ApkVerifier {

    /** Devuelve null si todo está bien, o el motivo del rechazo. */
    fun verify(context: Context, file: File, expectedSha256: String?): String? {
        checkSha(file, expectedSha256)?.let { return it }

        val pm = context.packageManager
        val flags = CertInfo.flags()
        val archive = pm.getPackageArchiveInfo(file.path, flags)
            ?: return "El archivo descargado no es una APK válida."
        if (archive.packageName != context.packageName) return "La APK descargada no es de uSipipo VPN."

        val installed = pm.getPackageInfo(context.packageName, flags)
        if (PackageInfoCompat.getLongVersionCode(archive) <= PackageInfoCompat.getLongVersionCode(installed)) {
            return "La APK descargada no es más nueva que la instalada."
        }
        val newCerts = CertInfo.fingerprints(archive)
        val oldCerts = CertInfo.fingerprints(installed)
        // Si el sistema no expone alguna firma, se deja que lo decida el instalador de Android.
        if (newCerts.isNotEmpty() && oldCerts.isNotEmpty() && newCerts.intersect(oldCerts).isEmpty()) {
            return "La firma de la APK no coincide con la de la app instalada."
        }
        return null
    }

    /** Compara la huella de [file] con la publicada; sin huella publicada no se bloquea nada. */
    internal fun checkSha(file: File, expectedSha256: String?): String? {
        if (expectedSha256 == null) return null
        if (Sha256.hex(file).equals(expectedSha256, ignoreCase = true)) return null
        return "La descarga está dañada (la huella no coincide). Inténtalo de nuevo."
    }
}
