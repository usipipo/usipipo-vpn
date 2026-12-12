package com.usipipo.vpn.domain

/** Estado de la suscripción del usuario con usipipo-ctrl. */
sealed class SubscriptionStatus {

    /** Sin sesión ni suscripción activa. */
    object None : SubscriptionStatus()

    /** Plan gratuito: sin acceso a la VPN propia de usipipo. */
    object Free : SubscriptionStatus()

    /** Plan de pago: incluye el .conf de la VPN propia de usipipo. */
    object Paid : SubscriptionStatus()
}
