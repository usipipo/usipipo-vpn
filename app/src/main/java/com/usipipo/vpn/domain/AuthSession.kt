package com.usipipo.vpn.domain

/** Sesión de usuario activa: email, token JWT, plan y si es premium. */
data class AuthSession(
    val email: String,
    val token: String,
    val plan: String,
    val isPremium: Boolean,
)
