package com.usipipo.vpn.ui

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Cada sección construye su propio ViewModel a partir del `AppContainer`.
 *
 * El contrato es entre archivos: `UsipipoRoot` navega, pero no sabe cómo se arma
 * ningún ViewModel. Sin esta regla la raíz vuelve a crecer con cada sección nueva,
 * que es justo lo que pasó con las quince fábricas de ViewModel que vivían en ella.
 *
 * En la JVM no se puede instanciar un composable (ADR 0005), así que el contrato se
 * fija leyendo el fuente; la compilación de CI confirma que las APIs existen.
 */
class RouteViewModelOwnershipTest {

    @Test
    fun `la raiz no arma ViewModels`() {
        val codigo = File(RAIZ).readText()

        assertFalse(
            "UsipipoRoot no debe crear ViewModels: lo hace cada ruta",
            codigo.contains("viewModelFactory"),
        )
        assertFalse(
            "UsipipoRoot no debe crear ViewModels: lo hace cada ruta",
            codigo.contains("viewModel<"),
        )
    }

    @Test
    fun `cada ruta construye su propio ViewModel`() {
        RUTAS.forEach { ruta ->
            val archivo = File(ruta)

            assertTrue("no existe el archivo de ruta $ruta", archivo.exists())
            assertTrue(
                "$ruta debe construir su propio ViewModel",
                archivo.readText().contains("viewModel<"),
            )
        }
    }

    private companion object {
        const val RAIZ = "src/main/java/com/usipipo/vpn/ui/UsipipoRoot.kt"

        /** Cada sección con su ruta: la lista crece con las secciones nuevas. */
        val RUTAS: List<String> = listOf(
            "src/main/java/com/usipipo/vpn/ui/home/HomeRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/configs/ConfigsRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/importer/ImportRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/details/CountryPingProvider.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/appearance/AppearanceRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/security/SecurityRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/notifications/NotificationsRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/bubble/TrafficBubbleRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/backup/BackupRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/storage/StorageRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/homescreen/HomeScreenSettingsRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/updates/UpdatesRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/routes/RoutesRoute.kt",
            "src/main/java/com/usipipo/vpn/ui/settings/adblock/AdBlockRoute.kt",
        )
    }
}
