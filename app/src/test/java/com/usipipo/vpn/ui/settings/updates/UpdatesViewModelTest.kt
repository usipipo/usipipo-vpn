package com.usipipo.vpn.ui.settings.updates

import com.usipipo.vpn.settings.AppSettings
import com.usipipo.vpn.settings.FakeSharedPreferences
import com.usipipo.vpn.update.UpdateStateStore
import com.usipipo.vpn.update.UpdateStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Sección de actualizaciones: comprobación automática, versión pospuesta y resultado. */
@OptIn(ExperimentalCoroutinesApi::class)
class UpdatesViewModelTest {

    private val prefs = FakeSharedPreferences()
    private val settings = AppSettings(prefs)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `la comprobacion automatica esta activa por defecto`() = runTest {
        val viewModel = viewModel()

        assertTrue(viewModel.uiState.value.autoCheck)
    }

    @Test
    fun `apagar la comprobacion automatica la persiste`() = runTest {
        val viewModel = viewModel()

        viewModel.setAutoCheck(false)

        assertFalse(viewModel.uiState.value.autoCheck)
        assertFalse(prefs.getBoolean("update_auto_check", true))
    }

    @Test
    fun `la version pospuesta aparece en el estado`() = runTest {
        val viewModel = viewModel(estado = FakeUpdateStateStore(skipped = "1.2.0"))

        assertEquals("1.2.0", viewModel.uiState.value.postponedVersion)
    }

    @Test
    fun `quitar el posponer lo borra del store y del estado`() = runTest {
        val estado = FakeUpdateStateStore(skipped = "1.2.0")
        val viewModel = viewModel(estado = estado)

        viewModel.clearPostponed()

        assertNull(estado.skippedVersion)
        assertNull(viewModel.uiState.value.postponedVersion)
    }

    @Test
    fun `comprobar ahora deja el resultado y quita el progreso`() = runTest {
        val viewModel = viewModel(comprobacion = { UpdateStatus.UpToDate })

        viewModel.checkNow()

        assertEquals(UpdateStatus.UpToDate, viewModel.uiState.value.lastResult)
        assertFalse(viewModel.uiState.value.isChecking)
    }

    private fun viewModel(
        estado: FakeUpdateStateStore = FakeUpdateStateStore(),
        comprobacion: suspend () -> UpdateStatus = { UpdateStatus.UpToDate },
    ) = UpdatesViewModel(
        appSettings = settings,
        stateStore = estado,
        currentVersion = "1.0.0",
        checkForUpdates = comprobacion,
    )

    /** Memoria de la comprobación en memoria: misma interfaz, sin Android. */
    private class FakeUpdateStateStore(skipped: String? = null) : UpdateStateStore {
        override var skippedVersion: String? = skipped
        override var lastCheckAt: Long = 0L
    }
}