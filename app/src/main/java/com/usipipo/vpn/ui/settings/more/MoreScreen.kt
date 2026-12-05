package com.usipipo.vpn.ui.settings.more

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.ui.components.UsipipoCard
import com.usipipo.vpn.ui.theme.UsipipoTheme

/**
 * Pantalla Más de Ajustes: acciones secundarias (reportar problema, invitar,
 * donar, acerca de).
 *
 * Recibe valores planos y callbacks para poder previsualizarla sin ciclo de vida.
 * Las acciones que necesitan Android (portapapeles, compartir) se resuelven aquí
 * con LocalContext; los callbacks se notifican al llamante para navegación.
 */
@Composable
fun MoreScreen(
    btcAddress: String,
    lightningAddress: String,
    appVersion: String,
    onReportIssue: () -> Unit,
    onInviteFriends: () -> Unit,
    onCopyBtc: (address: String) -> Unit,
    onCopyLightning: (address: String) -> Unit,
    onAbout: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val snackbar = remember { SnackbarHostState() }

    fun copyToClipboard(address: String, onCopy: (String) -> Unit) {
        clipboard.primaryClip = android.content.ClipData.newPlainText("donacion", address)
        snackbar.showSnackbar(stringResource(R.string.donate_copied))
        onCopy(address)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Cabecera(onBack)

            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    MoreRow(
                        iconRes = R.drawable.ic_shield_check,
                        title = stringResource(R.string.more_report_issue),
                        onClick = onReportIssue,
                    )
                    MoreRow(
                        iconRes = R.drawable.ic_add,
                        title = stringResource(R.string.more_invite_friends),
                        onClick = {
                            val texto = stringResource(R.string.more_invite_text, "https://github.com/usipipo/usipipo-vpn/releases/latest")
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, texto)
                            }
                            try {
                                context.startActivity(Intent.createChooser(intent, stringResource(R.string.more_invite_title)))
                            } catch (e: Exception) {
                                // No hay app para compartir; se ignora silenciosamente.
                            }
                        },
                    )
                    DonateRow(
                        title = stringResource(R.string.more_donate),
                        address = btcAddress,
                        label = "BTC",
                        onCopy = { copyToClipboard(it, onCopyBtc) },
                    )
                    DonateRow(
                        title = stringResource(R.string.more_donate),
                        address = lightningAddress,
                        label = "Lightning",
                        onCopy = { copyToClipboard(it, onCopyLightning) },
                    )
                    MoreRow(
                        iconRes = R.drawable.ic_empty_shield,
                        title = stringResource(R.string.more_about),
                        subtitle = appVersion,
                        onClick = onAbout,
                    )
                }
            }
        }
    }
}

@Composable
private fun Cabecera(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.cd_back),
            )
        }
        Text(
            text = stringResource(R.string.more_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun MoreRow(
    iconRes: Int,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
        )
    }
}

/** Fila de donación con dirección y botón de copiar al portapapeles. */
@Composable
private fun DonateRow(
    title: String,
    address: String,
    label: String,
    onCopy: (address: String) -> Unit,
) {
    val enabled = address.isNotEmpty() && !address.startsWith("PENDIENTE")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = { onCopy(address) })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_star_filled),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (enabled) "$label: $address" else stringResource(R.string.more_donate_pending),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (enabled) {
            TextButton(onClick = { onCopy(address) }) {
                Text(stringResource(R.string.donate_copy))
            }
        }
    }
}
