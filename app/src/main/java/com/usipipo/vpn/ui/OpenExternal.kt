package com.usipipo.vpn.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.usipipo.vpn.diagnostics.AppLog

/**
 * Abre un enlace externo en el navegador. Si el dispositivo no tiene ninguna app
 * que sepa abrirlo, queda registrado en el diagnóstico en lugar de romper.
 */
internal fun openExternalLink(context: Context, url: String, fallbackMessage: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Enlaces", fallbackMessage)
    }
}