package com.usipipo.vpn.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.update.ReleaseInfo
import com.usipipo.vpn.update.UpdatePhase

/**
 * Ventana de actualización. En reposo ofrece actualizar (o abrir la página si el release
 * no trae APK); después muestra el progreso, el permiso que falta o el error sin salir de
 * la app. Hereda los colores del tema (claro y oscuro).
 *
 * [onDismiss] es el descarte pasivo (botón atrás o toque fuera): solo cierra la ventana.
 * Posponer la versión es cosa explícita del botón «Más tarde» ([onPostpone]).
 */
@Composable
fun UpdateDialog(
    info: ReleaseInfo,
    phase: UpdatePhase,
    onUpdate: () -> Unit,
    onBrowser: () -> Unit,
    onPostpone: () -> Unit,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val busy = phase is UpdatePhase.Downloading || phase is UpdatePhase.Verifying || phase is UpdatePhase.Installing
    val version = info.version.toString()

    AlertDialog(
        // Mientras se descarga no se cierra con un toque fuera: para eso está «Cancelar».
        onDismissRequest = { if (!busy) onDismiss() },
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_update),
                contentDescription = stringResource(R.string.update_cd_icon),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        },
        title = {
            Text(
                text = when (phase) {
                    is UpdatePhase.Downloading -> stringResource(R.string.update_title_downloading, version)
                    UpdatePhase.Verifying -> stringResource(R.string.update_title_verifying)
                    UpdatePhase.Installing -> stringResource(R.string.update_title_installing, version)
                    UpdatePhase.NeedsPermission -> stringResource(R.string.update_title_permission)
                    is UpdatePhase.Failed -> stringResource(R.string.update_title_failed)
                    UpdatePhase.Idle -> stringResource(R.string.update_title)
                },
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpdateBody(info, phase)
            }
        },
        confirmButton = {
            when (phase) {
                UpdatePhase.Idle -> Button(onClick = if (info.apk != null) onUpdate else onBrowser) {
                    Text(stringResource(if (info.apk != null) R.string.update_action_update else R.string.update_download))
                }
                UpdatePhase.NeedsPermission -> Button(onClick = onOpenSettings) {
                    Text(stringResource(R.string.update_open_settings))
                }
                // Apiladas a todo el ancho: con fuente grande los textos largos se parten en
                // varias líneas en vez de salirse de la ventana.
                is UpdatePhase.Failed -> Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End,
                ) {
                    TextButton(onClick = onUpdate) {
                        Text(stringResource(R.string.update_retry), textAlign = TextAlign.End)
                    }
                    TextButton(onClick = onBrowser) {
                        Text(stringResource(R.string.update_use_browser), textAlign = TextAlign.End)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.update_close), textAlign = TextAlign.End)
                    }
                }
                else -> TextButton(onClick = onCancel, enabled = phase is UpdatePhase.Downloading) {
                    Text(stringResource(R.string.update_cancel))
                }
            }
        },
        dismissButton = {
            when (phase) {
                UpdatePhase.Idle -> TextButton(onClick = onPostpone) {
                    Text(stringResource(R.string.update_later))
                }
                UpdatePhase.NeedsPermission -> TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.update_not_now))
                }
                else -> Unit
            }
        },
    )
}

@Composable
private fun UpdateBody(info: ReleaseInfo, phase: UpdatePhase) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.bodyMedium
    val version = info.version.toString()
    when (phase) {
        UpdatePhase.Idle -> Text(
            text = if (info.apk != null) {
                stringResource(R.string.update_body_install, version)
            } else {
                stringResource(R.string.update_body, version)
            },
            color = color,
            style = style,
        )
        is UpdatePhase.Downloading -> {
            LinearProgressIndicator(progress = { phase.percent / 100f }, modifier = Modifier.fillMaxWidth())
            Text(text = stringResource(R.string.update_percent, phase.percent), color = color, style = style)
        }
        UpdatePhase.Verifying -> {
            CircularProgressIndicator()
            Text(text = stringResource(R.string.update_verifying_text), color = color, style = style)
        }
        UpdatePhase.Installing -> {
            CircularProgressIndicator()
            Text(text = stringResource(R.string.update_installing_text), color = color, style = style)
        }
        UpdatePhase.NeedsPermission ->
            Text(text = stringResource(R.string.update_permission_text), color = color, style = style)
        is UpdatePhase.Failed -> Column(Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
            Text(text = phase.reason, color = color, style = style)
        }
    }
}
