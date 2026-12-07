package com.usipipo.vpn.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Paletas de color: claves, tokens y ausencia de huecos. */
class PaletteVariantTest {

    @Test
    fun `cada variante tiene su clave estable`() {
        assertEquals("azul_noche", PaletteVariant.AzulNoche.key)
        assertEquals("verde_bosque", PaletteVariant.VerdeBosque.key)
        assertEquals("ambar", PaletteVariant.Ambar.key)
        assertEquals("aqua", PaletteVariant.Aqua.key)
        assertEquals("verde_salvia", PaletteVariant.VerdeSalvia.key)
        assertEquals("elegancia", PaletteVariant.Elegancia.key)
        assertEquals("neon_nocturno", PaletteVariant.NeonNocturno.key)
        assertEquals("lava_fundida", PaletteVariant.LavaFundida.key)
    }

    @Test
    fun `cada clave recupera su variante`() {
        PaletteVariant.entries.forEach { paleta ->
            assertEquals(paleta, PaletteVariant.fromKey(paleta.key))
        }
    }

    @Test
    fun `una clave desconocida vuelve a azul noche`() {
        assertEquals(PaletteVariant.AzulNoche, PaletteVariant.fromKey("otro"))
        assertEquals(PaletteVariant.AzulNoche, PaletteVariant.fromKey(null))
    }

    @Test
    fun `cada paleta usa el color primario del diseno`() {
        assertEquals(0xFFA8CCFF.toInt(), PaletteVariant.AzulNoche.tokens(isDark = false).primary)
        assertEquals(0xFF4C8DFF.toInt(), PaletteVariant.AzulNoche.tokens(isDark = true).primary)
        assertEquals(0xFF2E7D5B.toInt(), PaletteVariant.VerdeBosque.tokens(isDark = false).primary)
        assertEquals(0xFF5BD98A.toInt(), PaletteVariant.VerdeBosque.tokens(isDark = true).primary)
        assertEquals(0xFFC8861E.toInt(), PaletteVariant.Ambar.tokens(isDark = false).primary)
        assertEquals(0xFFF5C451.toInt(), PaletteVariant.Ambar.tokens(isDark = true).primary)
        assertEquals(0xFF8AD6F2.toInt(), PaletteVariant.Aqua.tokens(isDark = false).primary)
        assertEquals(0xFF45C8F0.toInt(), PaletteVariant.Aqua.tokens(isDark = true).primary)
        assertEquals(0xFF88976C.toInt(), PaletteVariant.VerdeSalvia.tokens(isDark = false).primary)
        assertEquals(0xFFCFE1B9.toInt(), PaletteVariant.VerdeSalvia.tokens(isDark = true).primary)
        assertEquals(0xFFFCA311.toInt(), PaletteVariant.Elegancia.tokens(isDark = false).primary)
        assertEquals(0xFFFCA311.toInt(), PaletteVariant.Elegancia.tokens(isDark = true).primary)
        assertEquals(0xFFA9F00C.toInt(), PaletteVariant.NeonNocturno.tokens(isDark = false).primary)
        assertEquals(0xFF95FE0C.toInt(), PaletteVariant.NeonNocturno.tokens(isDark = true).primary)
        assertEquals(0xFFFFBB7C.toInt(), PaletteVariant.LavaFundida.tokens(isDark = false).primary)
        assertEquals(0xFFFFBB7C.toInt(), PaletteVariant.LavaFundida.tokens(isDark = true).primary)
    }

    @Test
    fun `las paletas no comparten el color primario`() {
        val primarios = PaletteVariant.entries.map { it.tokens(isDark = false).primary }

        assertEquals(primarios.size, primarios.toSet().size)
    }

    @Test
    fun `ningun token se queda sin definir`() {
        PaletteVariant.entries.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                val sinDefinir = TOKENS.all { tokens.token(it) == 0 }

                assertEquals(
                    "$paleta en oscuro=$oscuro tiene tokens sin definir",
                    false,
                    sinDefinir,
                )
            }
        }
    }

    @Test
    fun `los tokens oscuros de cada paleta son los del diseno`() {
        val verde = PaletteVariant.VerdeBosque.tokens(isDark = true)
        assertEquals(0xFF5BD98A.toInt(), verde.primary)
        assertEquals(0xFF1B4332.toInt(), verde.primaryContainer)
        assertEquals(0xFF4FB3A6.toInt(), verde.statusIdle)
        assertEquals(0xFF5BD98A.toInt(), verde.statusConnected)
        assertEquals(0xFF001A1A.toInt(), verde.bottomBarContainer)
        assertEquals(0xFF5BD98A.toInt(), verde.bottomBarActive)

        val ambar = PaletteVariant.Ambar.tokens(isDark = true)
        assertEquals(0xFFF5C451.toInt(), ambar.primary)
        assertEquals(0xFF7A5000.toInt(), ambar.primaryContainer)
        assertEquals(0xFFE8A53C.toInt(), ambar.statusIdle)
        assertEquals(0xFFF5C451.toInt(), ambar.statusConnected)
        assertEquals(0xFF1A1000.toInt(), ambar.bottomBarContainer)
        assertEquals(0xFFF5C451.toInt(), ambar.bottomBarActive)

        val aqua = PaletteVariant.Aqua.tokens(isDark = true)
        assertEquals(0xFF45C8F0.toInt(), aqua.primary)
        assertEquals(0xFF0B5C82.toInt(), aqua.primaryContainer)
        assertEquals(0xFF6FDCF7.toInt(), aqua.statusIdle)
        assertEquals(0xFF34D3C0.toInt(), aqua.statusConnected)
        assertEquals(0xFF001A2E.toInt(), aqua.bottomBarContainer)
        assertEquals(0xFF45C8F0.toInt(), aqua.bottomBarActive)
        // En claro el activo se oscurece para mantener 4.5 sobre el contenedor #CCF2FD.
        assertEquals(
            0xFF0A6B90.toInt(),
            PaletteVariant.Aqua.tokens(isDark = false).bottomBarActive,
        )

        val salvia = PaletteVariant.VerdeSalvia.tokens(isDark = true)
        assertEquals(0xFFCFE1B9.toInt(), salvia.primary)
        assertEquals(0xFF2A3A24.toInt(), salvia.primaryContainer)
        assertEquals(0xFFB6C99B.toInt(), salvia.statusConnected)
        assertEquals(0xFF07120C.toInt(), salvia.bottomBarContainer)

        val elegancia = PaletteVariant.Elegancia.tokens(isDark = true)
        assertEquals(0xFFFCA311.toInt(), elegancia.primary)
        assertEquals(0xFF6B4A00.toInt(), elegancia.primaryContainer)
        assertEquals(0xFF000000.toInt(), elegancia.background)
        assertEquals(0xFF000000.toInt(), elegancia.bottomBarContainer)

        val neon = PaletteVariant.NeonNocturno.tokens(isDark = true)
        assertEquals(0xFF95FE0C.toInt(), neon.primary)
        assertEquals(0xFF2A3D0A.toInt(), neon.primaryContainer)
        assertEquals(0xFF050F1B.toInt(), neon.background)
        assertEquals(0xFF050F1B.toInt(), neon.bottomBarContainer)

        val lava = PaletteVariant.LavaFundida.tokens(isDark = true)
        assertEquals(0xFFFFBB7C.toInt(), lava.primary)
        assertEquals(0xFF6B3A1A.toInt(), lava.primaryContainer)
        assertEquals(0xFF1C130E.toInt(), lava.background)
        assertEquals(0xFF140D09.toInt(), lava.bottomBarContainer)
    }

    @Test
    fun `los swatches de cada paleta son distintos`() {
        // Las cinco muestras de la fila de paleta tienen que distinguirse: si dos
        // coinciden, la fila muestra dos circulos del mismo color.
        // (En Aqua claro, primaryContainer y surfaceVariant son el mismo cian por
        // diseño: por eso la fila usa outline en lugar de primaryContainer.)
        PaletteVariant.entries.forEach { paleta ->
            listOf(false, true).forEach { oscuro ->
                val tokens = paleta.tokens(isDark = oscuro)
                val swatches = listOf(
                    tokens.primary,
                    tokens.surfaceVariant,
                    tokens.background,
                    tokens.secondary,
                    tokens.outline,
                )
                assertEquals(
                    "$paleta en oscuro=$oscuro tiene swatches repetidos",
                    swatches.size,
                    swatches.toSet().size,
                )
            }
        }
    }

    @Test
    fun `las claves guardadas siguen resolviendo la misma paleta`() {
        // Una app ya instalada tiene su paleta guardada por clave: al anadir
        // variantes al enum, las claves viejas no pueden cambiar de significado.
        assertEquals(PaletteVariant.AzulNoche, PaletteVariant.fromKey("azul_noche"))
        assertEquals(PaletteVariant.VerdeBosque, PaletteVariant.fromKey("verde_bosque"))
        assertEquals(PaletteVariant.Ambar, PaletteVariant.fromKey("ambar"))
        assertEquals(PaletteVariant.Aqua, PaletteVariant.fromKey("aqua"))
    }

    @Test
    fun `cada paleta oscura se distingue de las otras`() {
        val oscuras = PaletteVariant.entries.map { it.tokens(isDark = true) }

        oscuras.indices.forEach { i ->
            (i + 1 until oscuras.size).forEach { j ->
                assertNotEquals(
                    "las paletas oscuras ${i} y ${j} comparten todos sus tokens",
                    oscuras[i],
                    oscuras[j],
                )
            }
        }
    }

    @Test
    fun `el ping es el mismo en todas las paletas de cada modo`() {
        val claro = PaletteVariant.entries.map { it.tokens(isDark = false) }
        val oscuro = PaletteVariant.entries.map { it.tokens(isDark = true) }

        listOf(claro, oscuro).forEach { paletas ->
            val pings = paletas.map {
                listOf(it.pingGood, it.pingWarn, it.pingBad, it.pingUnknown)
            }
            pings.forEach { assertEquals(pings.first(), it) }
        }
    }

    @Test
    fun `el modo oscuro no usa los tokens del modo claro`() {
        PaletteVariant.entries.forEach { paleta ->
            assertNotEquals(paleta.tokens(isDark = false), paleta.tokens(isDark = true))
        }
    }

    /** Todos los tokens de la paleta, para comprobar que ninguno se queda a cero. */
    private enum class Token {
        Primary, OnPrimary, PrimaryContainer, Background, Surface, SurfaceVariant, Outline, Secondary, Error,
        StatusIdle, StatusConnected, StatusError,
        PingGood, PingWarn, PingBad, PingUnknown,
        BottomBarContainer, BottomBarActive, BottomBarInactive, BottomBarActiveLabel, BottomBarInactiveLabel,
        CalmTop, CalmBottom, DriftingTop, DriftingBottom, FlowingTop, FlowingBottom, AlertTop, AlertBottom,
    }

    private companion object {
        val TOKENS = Token.entries

        fun PaletteTokens.token(token: Token): Int = when (token) {
            Token.Primary -> primary
            Token.OnPrimary -> onPrimary
            Token.PrimaryContainer -> primaryContainer
            Token.Background -> background
            Token.Surface -> surface
            Token.SurfaceVariant -> surfaceVariant
            Token.Outline -> outline
            Token.Secondary -> secondary
            Token.Error -> error
            Token.StatusIdle -> statusIdle
            Token.StatusConnected -> statusConnected
            Token.StatusError -> statusError
            Token.PingGood -> pingGood
            Token.PingWarn -> pingWarn
            Token.PingBad -> pingBad
            Token.PingUnknown -> pingUnknown
            Token.BottomBarContainer -> bottomBarContainer
            Token.BottomBarActive -> bottomBarActive
            Token.BottomBarInactive -> bottomBarInactive
            Token.BottomBarActiveLabel -> bottomBarActiveLabel
            Token.BottomBarInactiveLabel -> bottomBarInactiveLabel
            Token.CalmTop -> calmTop
            Token.CalmBottom -> calmBottom
            Token.DriftingTop -> driftingTop
            Token.DriftingBottom -> driftingBottom
            Token.FlowingTop -> flowingTop
            Token.FlowingBottom -> flowingBottom
            Token.AlertTop -> alertTop
            Token.AlertBottom -> alertBottom
        }
    }
}
