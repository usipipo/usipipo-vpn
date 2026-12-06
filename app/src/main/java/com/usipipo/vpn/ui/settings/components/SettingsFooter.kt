package com.usipipo.vpn.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.ui.openExternalLink

/**
 * Pie de Ajustes: marca y versión, copyright con los enlaces de la empresa
 * (perfil y organización de GitHub), el lema de la app y nada más. Compartido
 * por el hub de Ajustes y la pantalla Acerca de.
 */
@Composable
fun SettingsFooter(
    version: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val fallbackMessage = stringResource(R.string.err_no_browser)
    val profileUrl = stringResource(R.string.link_github_profile)
    val teamUrl = stringResource(R.string.link_github_team)
    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = MaterialTheme.colorScheme.primary),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "${stringResource(R.string.app_name)} $version",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.about_copyright_line))
                withLink(LinkAnnotation.Url(profileUrl, linkStyle) {
                    openExternalLink(context, profileUrl, fallbackMessage)
                }) { append(stringResource(R.string.about_company)) }
                append(" · ")
                withLink(LinkAnnotation.Url(teamUrl, linkStyle) {
                    openExternalLink(context, teamUrl, fallbackMessage)
                }) { append(stringResource(R.string.about_team)) }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.settings_footer_tagline),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}