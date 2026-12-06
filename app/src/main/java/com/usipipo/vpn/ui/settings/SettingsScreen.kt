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
import com.usipipo.vpn.ui.settings.components.SettingsFooter
import com.usipipo.vpn.ui.settings.components.SettingsRow

/**
 * Pantalla hub de Ajustes: las secciones van agrupadas en tarjetas con un encabezado por
 * grupo, y cada fila muestra el resumen de su valor actual. Las subpantallas de cada
 * sección se activan sección a sección en las fases siguientes.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSectionClick: ((SettingsRoute) -> Unit)? = null,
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
            items(GROUPS + masGroup(onReportProblem, onInviteFriends), key = { it.titleRes }) { group ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(group.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
                        group.sections.forEachIndexed { index, section ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            val ruta = section.route
                            SettingsRow(
                                iconRes = section.iconRes,
                                title = section.titleRes,
                                summaryText = ruta?.let { viewModel.summary(it) }
                                    ?: section.summaryRes?.let { stringResource(it) },
                                onClick = section.action
                                    ?: ruta?.let { route ->
                                        { onSectionClick?.invoke(route) }
                                    },
                                // En «Más» cada fila lleva su propio icono final: enlace
                                // externo, flecha de navegación o nada.
                                external = section.route == null && section.summaryRes != null,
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

internal data class Section(
    val route: SettingsRoute? = null,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int? = null,
    val action: (() -> Unit)? = null,
)

internal data class Group(
    @StringRes val titleRes: Int,
    val sections: List<Section>,
)

internal val GROUPS = listOf(
    Group(
        R.string.settings_group_personalization,
        listOf(
            Section(SettingsRoute.Appearance, R.drawable.ic_settings_appearance, R.string.settings_appearance),
            Section(SettingsRoute.HomeScreen, R.drawable.ic_settings_widget, R.string.settings_home_screen),
            Section(SettingsRoute.TrafficBubble, R.drawable.ic_settings_bubble, R.string.settings_traffic_bubble),
        ),
    ),
    Group(
        R.string.settings_group_privacy,
        listOf(
            Section(SettingsRoute.Security, R.drawable.ic_shield_check, R.string.settings_security),
            Section(SettingsRoute.AdBlock, R.drawable.ic_settings_adblock, R.string.settings_adblock),
            Section(SettingsRoute.Routes, R.drawable.ic_settings_routes, R.string.settings_routes),
        ),
    ),
    Group(
        R.string.settings_group_app,
        listOf(
            Section(SettingsRoute.Notifications, R.drawable.ic_settings_notifications, R.string.settings_notifications),
            Section(SettingsRoute.Updates, R.drawable.ic_update, R.string.settings_updates),
            Section(SettingsRoute.Backup, R.drawable.ic_settings_backup, R.string.settings_backup),
            Section(SettingsRoute.Storage, R.drawable.ic_settings_storage, R.string.settings_storage),
        ),
    ),
)

/**
 * Grupo «Más»: acciones directas (Telegram, compartir) más la pantalla Acerca de.
 * Donar queda sin acción hasta que exista una forma de donar definida.
 */
internal fun masGroup(onReportProblem: () -> Unit, onInviteFriends: () -> Unit) = Group(
    R.string.settings_more,
    listOf(
        Section(
            iconRes = R.drawable.ic_report,
            titleRes = R.string.settings_more_report,
            summaryRes = R.string.settings_more_report_summary,
            action = onReportProblem,
        ),
        Section(
            iconRes = R.drawable.ic_share,
            titleRes = R.string.settings_more_invite,
            action = onInviteFriends,
        ),
        Section(
            iconRes = R.drawable.ic_volunteer,
            titleRes = R.string.settings_more_donate,
            summaryRes = R.string.settings_more_donate_summary,
        ),
        Section(
            route = SettingsRoute.About,
            iconRes = R.drawable.ic_info,
            titleRes = R.string.about_title,
        ),
    ),
)