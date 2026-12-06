package com.usipipo.vpn.update

/** Lo que la app necesita saber del último release publicado en GitHub. */
data class ReleaseInfo(
    val version: Version,
    val htmlUrl: String,
    val name: String?,
    /** El APK adjunto al release, o null si no trae ninguno (entonces solo se puede abrir la página). */
    val apk: ApkAsset? = null,
)

/**
 * El APK publicado en un release.
 *
 * @param sizeBytes tamaño declarado por GitHub; sirve para el progreso y para detectar descargas cortadas.
 * @param sha256 huella en hexadecimal minúscula (`digest` de la API), o null si GitHub no la da.
 */
data class ApkAsset(
    val name: String,
    val url: String,
    val sizeBytes: Long?,
    val sha256: String?,
)
