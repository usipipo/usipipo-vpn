package com.usipipo.vpn.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionWavesTest {

    @Test
    fun `las ondas van desfasadas por igual`() {
        assertEquals(0.0f, waveFraction(0f, 0, 3), 0.0001f)
        assertEquals(1f / 3f, waveFraction(0f, 1, 3), 0.0001f)
        assertEquals(2f / 3f, waveFraction(0f, 2, 3), 0.0001f)
    }

    @Test
    fun `la fraccion da la vuelta y nunca llega a uno`() {
        assertEquals(0.2333f, waveFraction(0.9f, 1, 3), 0.001f)
        var p = 0f
        while (p < 1f) {
            for (i in 0 until 3) {
                val f = waveFraction(p, i, 3)
                assertTrue("fuera de rango: $f", f >= 0f && f < 1f)
            }
            p += 0.05f
        }
    }
}