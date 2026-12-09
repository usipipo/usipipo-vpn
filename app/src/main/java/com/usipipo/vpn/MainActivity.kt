package com.usipipo.vpn

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.fragment.app.FragmentActivity
import com.usipipo.vpn.settings.darkTheme
import com.usipipo.vpn.ui.UsipipoRoot
import com.usipipo.vpn.ui.nav.MainTab
import com.usipipo.vpn.ui.splash.SplashScreen
import com.usipipo.vpn.ui.theme.UsipipoTheme
import com.usipipo.vpn.ui.theme.rememberAppearanceState

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as UsipipoApp).container
        val initialTab = MainTab.fromKey(intent.getStringExtra(EXTRA_INITIAL_TAB))
        val initialShowDetails = intent.getBooleanExtra(EXTRA_SHOW_DETAILS, false)
        setContent {
            // El aspecto visual vive en el almacen: cada cambio se aplica de inmediato.
            val appearance = rememberAppearanceState(container.appSettings)
            val dark = appearance.themeMode.darkTheme(isSystemInDarkTheme())
            // Los iconos de las barras del sistema siguen al tema de la app, no al del
            // sistema: con el tema oscuro forzado y el sistema en claro salian oscuros
            // sobre fondo oscuro.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(NAV_SCRIM_LIGHT, NAV_SCRIM_DARK) { dark },
                )
                onDispose { }
            }
            var mostrarSplash by rememberSaveable { mutableStateOf(true) }
            UsipipoTheme(
                darkTheme = dark,
                palette = appearance.palette,
                animationsEnabled = appearance.animationsEnabled,
                dynamicColor = appearance.dynamicColor,
            ) {
                if (mostrarSplash) {
                    SplashScreen(onFinished = {
                        // La barra de progreso dura lo mismo que el retraso, así que
                        // el cambio de pantalla coincide con el final de la animacion.
                        mostrarSplash = false
                    })
                } else {
                    UsipipoRoot(container, initialTab, initialShowDetails)
                }
            }
        }
    }

    companion object {
        // Mismos velos que usa enableEdgeToEdge() por defecto: solo se ven con la
        // navegacion de tres botones.
        private val NAV_SCRIM_LIGHT = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
        private val NAV_SCRIM_DARK = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

        const val EXTRA_INITIAL_TAB: String = "com.usipipo.vpn.extra.INITIAL_TAB"

        /**
         * Abre la app con la pantalla Detalles del perfil activo ya abierta. Lo usa
         * la burbuja de tráfico al tocarla.
         */
        const val EXTRA_SHOW_DETAILS: String = "com.usipipo.vpn.extra.SHOW_DETAILS"
    }
}
