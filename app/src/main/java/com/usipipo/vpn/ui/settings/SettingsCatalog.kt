package com.usipipo.vpn.ui.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.usipipo.vpn.R

/**
 * Catálogo de Ajustes: la lista de secciones que existen, en qué grupo van y con qué
 * icono se pintan. Es la fuente única: añadir una sección obliga a declararla aquí y
 * en un grupo, y la navegación usa el mismo enum de rutas.
 *
 * Una [SettingsEntry] es una sección con pantalla propia (navega a una ruta). Una
 * [SettingsAction] es una fila que hace algo directamente (abrir un enlace, compartir)
 * y por eso no tiene ruta.
 */
internal data class SettingsEntry(
    val route: SettingsRoute,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
)

/** Fila que ejecuta una acción en vez de navegar a otra pantalla. */
internal data class SettingsAction(
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int? = null,
    val action: (() -> Unit)? = null,
)

/** Grupo del hub: un encabezado y las filas que cuelgan de él. */
internal data class SettingsGroup(
    @StringRes val titleRes: Int,
    val entries: List<SettingsEntry> = emptyList(),
    val actions: List<SettingsAction> = emptyList(),
)

private val appearance = SettingsEntry(
    SettingsRoute.Appearance,
    R.drawable.ic_settings_appearance,
    R.string.settings_appearance,
)
private val security = SettingsEntry(
    SettingsRoute.Security,
    R.drawable.ic_shield_check,
    R.string.settings_security,
)
private val homeScreen = SettingsEntry(
    SettingsRoute.HomeScreen,
    R.drawable.ic_settings_widget,
    R.string.settings_home_screen,
)
private val trafficBubble = SettingsEntry(
    SettingsRoute.TrafficBubble,
    R.drawable.ic_settings_bubble,
    R.string.settings_traffic_bubble,
)
private val notifications = SettingsEntry(
    SettingsRoute.Notifications,
    R.drawable.ic_settings_notifications,
    R.string.settings_notifications,
)
private val updates = SettingsEntry(
    SettingsRoute.Updates,
    R.drawable.ic_update,
    R.string.settings_updates,
)
private val routes = SettingsEntry(
    SettingsRoute.Routes,
    R.drawable.ic_settings_routes,
    R.string.settings_routes,
)
private val adBlock = SettingsEntry(
    SettingsRoute.AdBlock,
    R.drawable.ic_settings_adblock,
    R.string.settings_adblock,
)
private val backup = SettingsEntry(
    SettingsRoute.Backup,
    R.drawable.ic_settings_backup,
    R.string.settings_backup,
)
private val storage = SettingsEntry(
    SettingsRoute.Storage,
    R.drawable.ic_settings_storage,
    R.string.settings_storage,
)
private val diagnosis = SettingsEntry(
    SettingsRoute.Diagnosis,
    R.drawable.ic_nav_diagnostics,
    R.string.settings_diagnosis,
)
private val about = SettingsEntry(
    SettingsRoute.About,
    R.drawable.ic_info,
    R.string.about_title,
)

private val account = SettingsEntry(
    SettingsRoute.Account,
    R.drawable.ic_account,
    R.string.settings_account,
)

/** Todas las secciones con pantalla, una por ruta del enum. */
internal val SETTINGS_ENTRIES = listOf(
    appearance,
    security,
    homeScreen,
    trafficBubble,
    notifications,
    updates,
    routes,
    adBlock,
    backup,
    storage,
    diagnosis,
    about,
    account,
)

/** Los grupos del hub, en el orden en que se pintan. */
internal val SETTINGS_GROUPS = listOf(
    SettingsGroup(
        R.string.settings_group_personalization,
        entries = listOf(appearance, homeScreen, trafficBubble),
    ),
    SettingsGroup(
        R.string.settings_group_privacy,
        entries = listOf(security, adBlock, routes),
    ),
    SettingsGroup(
        R.string.settings_group_app,
        entries = listOf(notifications, updates, backup, storage, diagnosis, account),
    ),
)

/**
 * Grupo «Más»: acciones directas (Telegram, compartir) más la pantalla Acerca de.
 * Donar queda sin acción hasta que exista una forma de donar definida.
 */
internal fun masGroup(onReportProblem: () -> Unit, onInviteFriends: () -> Unit) = SettingsGroup(
    titleRes = R.string.settings_more,
    entries = listOf(about),
    actions = listOf(
        SettingsAction(
            iconRes = R.drawable.ic_report,
            titleRes = R.string.settings_more_report,
            summaryRes = R.string.settings_more_report_summary,
            action = onReportProblem,
        ),
        SettingsAction(
            iconRes = R.drawable.ic_share,
            titleRes = R.string.settings_more_invite,
            action = onInviteFriends,
        ),
        SettingsAction(
            iconRes = R.drawable.ic_volunteer,
            titleRes = R.string.settings_more_donate,
            summaryRes = R.string.settings_more_donate_summary,
        ),
    ),
)
