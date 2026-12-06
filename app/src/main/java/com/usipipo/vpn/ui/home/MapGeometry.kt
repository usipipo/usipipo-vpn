package com.usipipo.vpn.ui.home

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

/** Grados de longitud y de latitud que cubre cada celda de la máscara. */
internal const val MAP_CELL_DEGREES = 5.0

/** Radio, en grados, dentro del cual se iluminan las celdas de tierra (igual que Windows). */
internal const val LIGHT_RADIUS_DEGREES = 22.0

/** Celda de la máscara del mapa. */
internal data class MapCell(val column: Int, val row: Int)

/**
 * Posición del pin en coordenadas de celda (decimales): `x = (lon + 180) / 5`,
 * `y = (90 - lat) / 5`. Es la misma proyección equirrectangular de la máscara.
 */
internal fun geoToCell(latitude: Double, longitude: Double): Pair<Float, Float> =
    (((longitude + 180.0) / MAP_CELL_DEGREES).toFloat()) to
        (((90.0 - latitude) / MAP_CELL_DEGREES).toFloat())

/**
 * Celdas de tierra cuyo centro queda a [maxDegrees] grados o menos de la posición.
 *
 * La distancia es plana, en grados, con la longitud dando la vuelta al mundo (una
 * posición en 179° ilumina también celdas en -179°). Es una aproximación visual,
 * no una distancia geodésica. [isLandCell] se inyecta para poder probarla sin la máscara.
 */
internal fun litCells(
    latitude: Double,
    longitude: Double,
    maxDegrees: Double = LIGHT_RADIUS_DEGREES,
    isLandCell: (Int, Int) -> Boolean = ::isLand,
): List<MapCell> {
    val cells = ArrayList<MapCell>()
    for (row in 0 until MAP_ROWS) {
        val cellLat = 90.0 - MAP_CELL_DEGREES * (row + 0.5)
        val dLat = abs(cellLat - latitude)
        if (dLat > maxDegrees) continue
        for (column in 0 until MAP_COLUMNS) {
            if (!isLandCell(column, row)) continue
            val cellLon = -180.0 + MAP_CELL_DEGREES * (column + 0.5)
            val raw = abs(cellLon - longitude)
            val dLon = min(raw, 360.0 - raw)
            if (sqrt(dLat * dLat + dLon * dLon) <= maxDegrees) cells += MapCell(column, row)
        }
    }
    return cells
}
