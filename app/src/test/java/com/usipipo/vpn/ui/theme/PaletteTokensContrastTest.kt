package com.usipipo.vpn.ui.theme

import com.usipipo.vpn.settings.PaletteVariant
import com.usipipo.vpn.settings.tokens
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contraste de las cuatro paletas nuevas: texto 4.5:1, iconos 3:1.
 *
 * Las paletas antiguas quedan fuera: su icono claro sobre el relleno de estado
 * es un fallo preexistente documentado, no una regresion de este cambio.
 */
class PaletteTokensContrastTest {

    /** Las paletas que este cambio introduce. */
    private val paletasNuevas = listOf(
        PaletteVariant.VerdeSalvia,
        PaletteVariant.Elegancia,
        PaletteVariant.NeonNocturno,
        PaletteVariant.LavaFundida,
    )

    /** Tinta de la app: no la define la paleta, la hereda el esquema de color. */
    private val tintaClara = 0xFF0B2545.toInt()
    private val tintaOscura = 0xFFE6F0FF.toInt()

    @Test
    fun `el icono del boton contrasta con el relleno de estado`() {
        // El relleno del boton de conectar es el token de estado y su icono lleva
        // onPrimary: el par que de verdad se ve en pantalla.
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                listOf(tokens.statusIdle, tokens.statusConnected, tokens.statusError).forEach { relleno ->
                    assertTrue(
                        "$paleta en oscuro=$oscuro: icono sobre $relleno",
                        contrast(tokens.onPrimary, relleno) >= 3.0,
                    )
                }
            }
        }
    }

    @Test
    fun `on primary contrasta con el color primario`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro",
                    contrast(tokens.onPrimary, tokens.primary) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la barra inferior mantiene la pestaña activa por encima de 4 punto 5`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro: icono activo",
                    contrast(tokens.bottomBarActive, tokens.bottomBarContainer) >= 4.5,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: etiqueta activa",
                    contrast(tokens.bottomBarActiveLabel, tokens.bottomBarContainer) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la barra inferior mantiene la etiqueta inactiva por encima de 4 punto 5`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                assertTrue(
                    "$paleta en oscuro=$oscuro: icono inactivo",
                    contrast(tokens.bottomBarInactive, tokens.bottomBarContainer) >= 3.0,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: etiqueta inactiva",
                    contrast(tokens.bottomBarInactiveLabel, tokens.bottomBarContainer) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `la tinta se lee sobre el fondo de cada paleta`() {
        paletasNuevas.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                val tinta = if (oscuro) tintaOscura else tintaClara
                assertTrue(
                    "$paleta en oscuro=$oscuro: tinta sobre fondo",
                    contrast(tinta, tokens.background) >= 4.5,
                )
                assertTrue(
                    "$paleta en oscuro=$oscuro: tinta sobre superficie",
                    contrast(tinta, tokens.surface) >= 4.5,
                )
            }
        }
    }

    @Test
    fun `el primario se lee sobre el fondo oscuro de cada paleta`() {
        paletasNuevas.forEach { paleta ->
            val tokens = paleta.tokens(isDark = true)
            assertTrue(
                "$paleta: primario sobre fondo oscuro",
                contrast(tokens.primary, tokens.background) >= 4.5,
            )
        }
    }

    private fun contrast(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val (hi, lo) = if (la >= lb) la to lb else lb to la
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun luminance(argb: Int): Double {
        fun channel(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        val r = channel((argb shr 16) and 0xFF)
        val g = channel((argb shr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }
}
