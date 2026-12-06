package com.usipipo.vpn.update

import kotlinx.coroutines.flow.MutableStateFlow

/** Etapas visibles de la actualización dentro de la app. */
sealed interface UpdatePhase {
    data object Idle : UpdatePhase
    data class Downloading(val percent: Int) : UpdatePhase
    data object Verifying : UpdatePhase
    data object Installing : UpdatePhase

    /** Falta el permiso «Instalar apps desconocidas» para uSipipo VPN. */
    data object NeedsPermission : UpdatePhase
    data class Failed(val reason: String) : UpdatePhase
}

/**
 * Estado global de la actualización. Es un objeto porque el receptor del instalador
 * (otro componente del sistema, sin acceso al contenedor) también lo escribe.
 */
object UpdateFlow {
    val phase: MutableStateFlow<UpdatePhase> = MutableStateFlow(UpdatePhase.Idle)
}
