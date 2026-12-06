package com.usipipo.vpn.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MapGeometryTest {

    @Test
    fun `el origen cae en el centro de la rejilla`() {
        val (x, y) = geoToCell(latitude = 0.0, longitude = 0.0)
        assertEquals(36f, x, 0.001f)
        assertEquals(18f, y, 0.001f)
    }

    @Test
    fun `las esquinas del mundo caen en las esquinas de la rejilla`() {
        val (x0, y0) = geoToCell(latitude = 90.0, longitude = -180.0)
        assertEquals(0f, x0, 0.001f)
        assertEquals(0f, y0, 0.001f)
        val (x1, y1) = geoToCell(latitude = -90.0, longitude = 180.0)
        assertEquals(MAP_COLUMNS.toFloat(), x1, 0.001f)
        assertEquals(MAP_ROWS.toFloat(), y1, 0.001f)
    }

    @Test
    fun `solo se iluminan celdas dentro del radio`() {
        val celdas = litCells(40.0, -3.0, maxDegrees = 22.0, isLandCell = { _, _ -> true })
        assertTrue(celdas.isNotEmpty())
        celdas.forEach { c ->
            val lat = 90.0 - 5.0 * (c.row + 0.5)
            val lon = -180.0 + 5.0 * (c.column + 0.5)
            val d = Math.hypot(lat - 40.0, lon + 3.0)
            assertTrue("celda fuera del radio: $c", d <= 22.0)
        }
    }

    @Test
    fun `solo se iluminan celdas de tierra`() {
        val soloEstaCelda = litCells(0.0, 0.0, isLandCell = { c, r -> c == 36 && r == 18 })
        assertEquals(listOf(MapCell(36, 18)), soloEstaCelda)
        assertTrue(litCells(0.0, 0.0, isLandCell = { _, _ -> false }).isEmpty())
    }

    @Test
    fun `la longitud da la vuelta al mundo`() {
        val celdas = litCells(0.0, 179.0, maxDegrees = 22.0, isLandCell = { _, _ -> true })
        assertTrue("falta la ultima columna", celdas.any { it.column == MAP_COLUMNS - 1 })
        assertTrue("falta la primera columna", celdas.any { it.column == 0 })
    }

    @Test
    fun `cerca del polo no se sale de la mascara`() {
        val celdas = litCells(89.0, 0.0, isLandCell = { _, _ -> true })
        assertTrue(celdas.all { it.row in 0 until MAP_ROWS && it.column in 0 until MAP_COLUMNS })
        assertFalse(celdas.isEmpty())
    }

    @Test
    fun `con la mascara real una posicion en Europa ilumina tierra`() {
        assertTrue(litCells(48.0, 10.0).isNotEmpty())
    }
}
