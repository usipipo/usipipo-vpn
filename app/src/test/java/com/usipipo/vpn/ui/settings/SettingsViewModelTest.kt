package com.usipipo.vpn.ui.settings

import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Resúmenes del hub de Ajustes. */
class SettingsViewModelTest {

    private val settings = AppSettings(FakeSharedPreferences())

    @Test
    fun `almacenamiento resume el tamaño que ocupa la app`() {
        val viewModel = SettingsViewModel(settings) { 2_621_440L }

        assertEquals("2,5 MB", viewModel.summary(SettingsRoute.Storage))
    }

    @Test
    fun `almacenamiento recien instalada resume cero`() {
        val viewModel = SettingsViewModel(settings) { 0L }

        assertEquals("0 B", viewModel.summary(SettingsRoute.Storage))
    }

    @Test
    fun `las demas secciones no dependen del tamaño`() {
        val viewModel = SettingsViewModel(settings) { 2_621_440L }

        val resumen = viewModel.summary(SettingsRoute.Appearance)

        // El resumen de Apariencia habla de tema y paleta, nunca de bytes.
        assertFalse(resumen.contains("MB"))
        assertTrue(resumen.startsWith("Tema:"))
    }

    @Test
    fun `actualizaciones resume la comprobacion automatica`() {
        settings.updateAutoCheck = false

        assertEquals("Desactivada", SettingsViewModel(settings).summary(SettingsRoute.Updates))
    }

    @Test
    fun `pantalla inicial y panel resume pais mostrado por defecto`() {
        assertEquals("País: Mostrado", SettingsViewModel(settings).summary(SettingsRoute.HomeScreen))
    }

    @Test
    fun `pantalla inicial y panel resume pais oculto`() {
        settings.widgetShowCountry = false

        assertEquals("País: Oculto", SettingsViewModel(settings).summary(SettingsRoute.HomeScreen))
    }

    @Test
    fun `rutas sin destinos resume todo por la VPN`() {
        settings.routesMode = "all_except"
        settings.routesEntries = ""

        assertEquals("Todo por la VPN", SettingsViewModel(settings).summary(SettingsRoute.Routes))
    }

    @Test
    fun `rutas en modo excepto cuenta las excepciones`() {
        settings.routesMode = "all_except"
        settings.routesEntries = "a.com,10.0.0.0/8"

        assertEquals("2 excepciones", SettingsViewModel(settings).summary(SettingsRoute.Routes))
    }

    @Test
    fun `rutas en modo solo resume los destinos`() {
        settings.routesMode = "only"
        settings.routesEntries = "a.com"

        assertEquals("Solo 1", SettingsViewModel(settings).summary(SettingsRoute.Routes))
    }

    @Test
    fun `bloqueo de anuncios desactivado por defecto`() {
        assertEquals("Desactivado", SettingsViewModel(settings).summary(SettingsRoute.AdBlock))
    }

    @Test
    fun `bloqueo de anuncios resume el preset elegido`() {
        settings.adBlockPreset = "adguard_family"

        assertEquals("AdGuard familia", SettingsViewModel(settings).summary(SettingsRoute.AdBlock))
    }
}
