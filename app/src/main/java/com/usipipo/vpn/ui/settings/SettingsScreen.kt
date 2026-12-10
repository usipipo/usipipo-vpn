package com.usipipo.vpn.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.ui.components.AppHeader
import com.usipipo.vpn.ui.components.UsipipoCard
import com.usipipo.vpn.ui.settings.SettingsRoute
import com.usipipo.vpn.ui.settings.components.SettingsFooter
import com.usipipo.vpn.ui.settings.components.SettingsRow

/**
 * Pantalla hub de Ajustes: las secciones van agrupadas en tarjetas con un encabezado por
 * grupo, y cada fila muestra el resumen de su valor actual. Las secciones y su orden
 * salen del [SettingsCatalog]; aquí solo se pintan.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSectionClick: (SettingsRoute) -> Unit,
    version: String,
    onReportProblem: () -> Unit,
    onInviteFriends: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            // Sin esto el reloj y los iconos de la barra de estado se dibujan sobre el
            // logo: el resto de pantallas lo resuelven con contentWindowInsets del Scaffold.
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        AppHeader()
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Fila de Cuenta: primera fila antes que los grupos del hub.
            // Resumen: email si hay sesión, "Iniciar sesión" si no.
            item {
                val summary = viewModel.summary(SettingsRoute.Account) ?: stringResource(R.string.btn_login)
                SettingsRow(
                    iconRes = R.drawable.ic_account,
                    title = R.string.settings_account,
                    summaryText = summary,
                    external = false,
                    onClick = { onSectionClick(SettingsRoute.Account) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
            }

            items(SETTINGS_GROUPS + masGroup(onReportProblem, onInviteFriends), key = { it.titleRes }) { group ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(group.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                        val filas = mutableListOf<HubRow>()
                        // Las acciones van antes que las secciones: en «Más» eso deja
                        // «Acerca de» al final de la tarjeta, como estaba.
                        group.actions.forEach { accion ->
                            filas += HubRow(
                                iconRes = accion.iconRes,
                                titleRes = accion.titleRes,
                                summaryText = accion.summaryRes?.let { stringResource(it) },
                                external = accion.summaryRes != null,
                                onClick = accion.action,
                            )
                        }
                        group.entries.forEach { entrada ->
                            filas += HubRow(
                                iconRes = entrada.iconRes,
                                titleRes = entrada.titleRes,
                                summaryText = viewModel.summary(entrada.route),
                                external = false,
                                onClick = { onSectionClick(entrada.route) },
                            )
                        }
                        filas.forEachIndexed { index, fila ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            SettingsRow(
                                iconRes = fila.iconRes,
                                title = fila.titleRes,
                                summaryText = fila.summaryText,
                                external = fila.external,
                                onClick = fila.onClick,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
            item {
                SettingsFooter(version = version)
            }
        }
    }
}

/** Fila ya resuelta: el texto y el destino, listos para pintar. */
private data class HubRow(
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    val summaryText: String?,
    val external: Boolean,
    val onClick: (() -> Unit)?,
)
