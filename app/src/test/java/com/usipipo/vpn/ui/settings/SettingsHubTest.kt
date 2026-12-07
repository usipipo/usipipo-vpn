package com.usipipo.vpn.ui.settings

import com.usipipo.vpn.R
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Estructura del hub de Ajustes: los grupos y sus filas. La composición concreta
 * la pinta SettingsScreen; aquí solo se fijan las invariantes del modelo.
 */
class SettingsHubTest {

    @Test
    fun `los tres grupos de rutas siguen intactos`() {
        assertEquals(
            listOf(
                R.string.settings_group_personalization,
                R.string.settings_group_privacy,
                R.string.settings_group_app,
            ),
            SETTINGS_GROUPS.map { it.titleRes },
        )
    }

    @Test
    fun `dentro del grupo Mas solo acerca de navega a una pantalla`() {
        val mas = masGroup(onReportProblem = {}, onInviteFriends = {})

        assertEquals(R.string.settings_more, mas.titleRes)
        assertEquals(4, mas.actions.size + mas.entries.size)
        assertEquals(listOf(SettingsRoute.About), mas.entries.map { it.route })
    }

    @Test
    fun `donar se queda sin accion a proposito`() {
        val mas = masGroup(onReportProblem = {}, onInviteFriends = {})

        val sinNada = mas.actions.filter { it.action == null }
        assertEquals(1, sinNada.size)
        assertEquals(R.string.settings_more_donate, sinNada.first().titleRes)
    }

    @Test
    fun `las acciones de Mas llegan a quien las cablea`() {
        var reportado = false
        var invitado = false
        val mas = masGroup(onReportProblem = { reportado = true }, onInviteFriends = { invitado = true })

        mas.actions.first { it.titleRes == R.string.settings_more_report }.action?.invoke()
        mas.actions.first { it.titleRes == R.string.settings_more_invite }.action?.invoke()

        assertEquals(true, reportado)
        assertEquals(true, invitado)
    }

    @Test
    fun `ninguna fila del hub navega a la ruta More eliminada`() {
        val rutas = (SETTINGS_GROUPS.flatMap { it.entries } + masGroup({}, {}).entries).map { it.route }

        assertEquals(false, rutas.any { it.name == "More" })
    }
}
