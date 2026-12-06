package com.usipipo.vpn.ui.settings.about

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.ui.components.AppLogo
import com.usipipo.vpn.ui.components.UsipipoCard
import com.usipipo.vpn.ui.settings.components.SettingsFooter
import com.usipipo.vpn.ui.settings.components.SettingsRow
import com.usipipo.vpn.ui.theme.UsipipoTheme
import com.usipipo.vpn.ui.theme.rememberReduceMotion

/**
 * Pantalla Acerca de: marca, empresa, comunidad y los textos legales plegables
 * (abrir uno cierra el anterior). Recibe valores planos para poder previsualizarla
 * sin depender del ciclo de vida, como el resto de subpantallas de Ajustes.
 */
@Composable
fun AboutScreen(
    version: String,
    onOpenCompany: () -> Unit,
    onOpenRate: () -> Unit,
    onOpenTelegramGroup: () -> Unit,
    onOpenTelegramChannel: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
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

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppLogo(size = 64.dp)
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.version_label, version),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = stringResource(R.string.about_created_by),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp),
            )
            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(
                    iconRes = R.drawable.ic_logo_u,
                    title = R.string.about_company,
                    summaryText = stringResource(R.string.about_company_reserved),
                    onClick = onOpenCompany,
                    external = true,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                SettingsRow(
                    iconRes = R.drawable.ic_star_filled,
                    title = R.string.about_rate,
                    summaryText = stringResource(R.string.about_rate_summary),
                    onClick = onOpenRate,
                    external = true,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            Text(
                text = stringResource(R.string.about_community),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp),
            )
            UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(
                    iconRes = R.drawable.ic_telegram,
                    title = R.string.about_telegram_group,
                    summaryText = stringResource(R.string.about_telegram_group_summary),
                    onClick = onOpenTelegramGroup,
                    external = true,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                SettingsRow(
                    iconRes = R.drawable.ic_telegram,
                    title = R.string.about_telegram_channel,
                    summaryText = stringResource(R.string.about_telegram_channel_summary),
                    onClick = onOpenTelegramChannel,
                    external = true,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            Text(
                text = stringResource(R.string.about_legal),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp),
            )
            LegalAccordion(
                items = listOf(
                    LegalItem(
                        title = stringResource(R.string.about_legal_security),
                        text = stringResource(R.string.about_legal_security_text),
                    ),
                    LegalItem(
                        title = stringResource(R.string.about_legal_terms),
                        text = stringResource(R.string.about_legal_terms_text),
                    ),
                    LegalItem(
                        title = stringResource(R.string.about_legal_privacy),
                        text = stringResource(R.string.about_legal_privacy_text),
                    ),
                ),
            )

            SettingsFooter(version = version)
        }
    }
}

private data class LegalItem(val title: String, val text: String)

/**
 * Acordeón legal: al abrir un plegable se cierra el anterior. Sin animación de
 * giro cuando el sistema pide movimiento reducido.
 */
@Composable
private fun LegalAccordion(items: List<LegalItem>) {
    var abierto by remember { mutableStateOf<String?>(null) }
    val reduceMotion = rememberReduceMotion()

    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
                val expandido = abierto == item.title
                val angulo by animateFloatAsState(
                    targetValue = if (expandido) 180f else 0f,
                    animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
                    label = "plegable",
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            abierto = if (expandido) null else item.title
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (expandido) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            modifier = Modifier.rotate(angulo),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (expandido) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    UsipipoTheme {
        AboutScreen(
            version = "10.3",
            onOpenCompany = {},
            onOpenRate = {},
            onOpenTelegramGroup = {},
            onOpenTelegramChannel = {},
            onBack = {},
        )
    }
}