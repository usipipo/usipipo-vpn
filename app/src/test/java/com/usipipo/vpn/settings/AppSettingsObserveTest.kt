package com.usipipo.vpn.settings

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * [AppSettings.observe]: el estado derivado de los ajustes que pintan los interruptores.
 * Cubre el fallo de los interruptores que no cambiaban en pantalla aunque el ajuste si se
 * guardaba (el cambio llegaba a un flujo sin repeticion que nadie estaba escuchando).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppSettingsObserveTest {

    private val prefs = FakeSharedPreferences()
    private val settings = AppSettings(prefs)

    @Test
    fun `emite el valor actual al suscribirse`() = runTest {
        settings.biometricEnabled = true
        val valores = mutableListOf<Boolean>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            settings.observe { settings.biometricEnabled }.collect { valores.add(it) }
        }

        assertEquals(listOf(true), valores)
    }

    @Test
    fun `emite el valor nuevo cuando cambia el ajuste`() = runTest {
        val valores = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            settings.observe { settings.notificationsEnabled }.collect { valores.add(it) }
        }

        settings.notificationsEnabled = false
        settings.notificationsEnabled = true

        assertEquals(listOf(true, false, true), valores)
    }

    @Test
    fun `no repite el valor cuando cambia un ajuste ajeno`() = runTest {
        val valores = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            settings.observe { settings.biometricEnabled }.collect { valores.add(it) }
        }

        settings.animationsEnabled = false

        assertEquals(listOf(false), valores)
    }

    @Test
    fun `un cambio anterior a la suscripcion se refleja en el primer valor`() = runTest {
        settings.widgetShowCountry = false
        val valores = mutableListOf<Boolean>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            settings.observe { settings.widgetShowCountry }.collect { valores.add(it) }
        }

        assertEquals(listOf(false), valores)
    }

    @Test
    fun `libera su listener al cancelar el colector`() = runTest {
        val propios = prefs.listenerCount()
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            settings.observe { settings.biometricEnabled }.collect {}
        }
        assertEquals(propios + 1, prefs.listenerCount())

        job.cancel()
        job.join()

        assertEquals(propios, prefs.listenerCount())
    }
}
