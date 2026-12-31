package com.usipipo.vpn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mensajes y rangos del payload del cifrado KeystoreCrypto; no toca el Keystore. */
class BlobGuardTest {

    @Test
    fun `payload vacio lanza IllegalArgumentException`() {
        try {
            validatePayload(ByteArray(0))
            throw AssertionError("se esperaba IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Payload vacío"))
        }
    }

    @Test
    fun `iv de longitud cero lanza IllegalArgumentException`() {
        try {
            validatePayload(byteArrayOf(0))
            throw AssertionError("se esperaba IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("demasiado corto"))
        }
    }

    @Test
    fun `iv de longitud 17 lanza IllegalArgumentException`() {
        try {
            validatePayload(byteArrayOf(17) + ByteArray(32))
            throw AssertionError("se esperaba IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("demasiado corto"))
        }
    }

    @Test
    fun `payload corto para el iv declarado lanza IllegalArgumentException`() {
        // ivDeclarado 12 exige 1 + 12 + 16 = 29 bytes; 21 no alcanzan.
        try {
            validatePayload(byteArrayOf(12) + ByteArray(20))
            throw AssertionError("se esperaba IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("demasiado corto"))
        }
    }

    @Test
    fun `payload minimo valido devuelve la longitud del iv`() {
        val payload = byteArrayOf(12) + ByteArray(28)

        assertEquals(12, validatePayload(payload))
    }

    @Test
    fun `iv de 16 bytes es aceptado`() {
        assertEquals(16, validatePayload(byteArrayOf(16) + ByteArray(32)))
    }
}
