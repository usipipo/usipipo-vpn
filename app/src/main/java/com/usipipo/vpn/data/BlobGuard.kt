package com.usipipo.vpn.data

/** Longitud máxima de IV aceptada y bytes de la etiqueta GCM (128 bits). */
internal const val IV_LENGTH_MAX = 16
internal const val TAG_BYTES = 16

/**
 * Valida el blob de un cifrado KeystoreCrypto y devuelve la longitud del IV.
 * Pensada para ser pura y sin Keystore: la cifra/descifra no la necesita.
 * Mensaje y tipo de error idénticos a los del guard inline anterior.
 */
internal fun validatePayload(blob: ByteArray): Int {
    val ivLength = blob.getOrNull(0)?.toInt() ?: throw IllegalArgumentException("Payload vacío")
    if (ivLength !in 1..IV_LENGTH_MAX || blob.size < 1 + ivLength + TAG_BYTES) {
        throw IllegalArgumentException("Payload demasiado corto")
    }
    return ivLength
}
