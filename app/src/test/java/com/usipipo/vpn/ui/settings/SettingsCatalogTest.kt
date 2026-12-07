package com.usipipo.vpn.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * El catálogo de Ajustes es la fuente única de qué secciones existen y cómo se abren.
 *
 * Estos tests convierten en fallo lo que antes era un olvido silencioso: una sección
 * dibujada en el hub que no abría nada, porque su nombre faltaba en la lista de
 * navegación.
 */
class SettingsCatalogTest {

    @Test
    fun `toda ruta del enum tiene su entrada en el catalogo`() {
        val rutas = SettingsRoute.entries.toSet()
        val catalogadas = SETTINGS_ENTRIES.map { it.route }.toSet()

        assertEquals(rutas, catalogadas)
    }

    @Test
    fun `ninguna entrada del catalogo se repite`() {
        val repetidas = SETTINGS_ENTRIES.groupBy { it.route }.filterValues { it.size > 1 }

        assertTrue("entradas repetidas: ${repetidas.keys}", repetidas.isEmpty())
    }

    @Test
    fun `cada grupo de ajustes tiene al menos una fila`() {
        val vacios = SETTINGS_GROUPS.filter { it.entries.isEmpty() && it.actions.isEmpty() }

        assertTrue("grupos vacios: ${vacios.map { it.titleRes }}", vacios.isEmpty())
    }

    @Test
    fun `las entradas del catalogo aparecen todas en algun grupo`() {
        val enGrupo = (SETTINGS_GROUPS.flatMap { it.entries } + masGroup({}, {}).entries)
            .map { it.route }
            .toSet()

        assertEquals(SETTINGS_ENTRIES.map { it.route }.toSet(), enGrupo)
    }

    @Test
    fun `el grupo Mas solo tiene Acerca de con ruta`() {
        val mas = masGroup(onReportProblem = {}, onInviteFriends = {})

        assertEquals(listOf(SettingsRoute.About), mas.entries.map { it.route })
        assertEquals(3, mas.actions.size)
    }
}
