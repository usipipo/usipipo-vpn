package com.usipipo.vpn.ui.settings.appearance

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.preferredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.usipipo.vpn.R
import com.usipipo.vpn.settings.PaletteVariant
import com.usipipo.vpn.settings.ThemeMode
import com.usipipo.vpn.settings.darkTheme
import com.usipipo.vpn.settings.tokens
import com.usipipo.vpn.ui.components.UsipipoCard
import com.usipipo.vpn.ui.components.UsipipoSwitch
import com.usipipo.vpn.ui.theme.LocalIsDarkTheme
import com.usipipo.vpn.ui.theme.MotionTokens
import com.usipipo.vpn.ui.theme.UsipipoTheme
import com.usipipo.vpn.ui.theme.rememberReduceMotion

/**
 * Subpantalla de Ajustes: modo de tema, animaciones y paleta de color.
 *
 * Recibe valores planos en lugar de un ViewModel para poder previsualizarla sin
 * depender del ciclo de vida. Cada cambio se avisa con su callback.
 */
@Composable
fun AppearanceScreen(
    themeMode: ThemeMode,
    animationsEnabled: Boolean,
    palette: PaletteVariant,
    dynamicColor: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onPaletteChange: (PaletteVariant) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    // Cosmos: el fondo cross-fade al cambiar de modo, no un corte seco.
    val container by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.background,
        animationSpec = tween(
            MotionTokens.duration(MotionTokens.NORMAL, reduceMotion),
            easing = FastOutSlowInEasing,
        ),
        label = "appearanceBackground",
    )
    Scaffold(
        containerColor = container,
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
            TarjetaTema(themeMode, palette, onThemeModeChange)
            TarjetaInterruptor(
                title = stringResource(R.string.appearance_animations),
                summary = stringResource(R.string.appearance_animations_summary),
                enabled = animationsEnabled,
                onChange = onAnimationsChange,
            )
            // Material You solo existe desde Android 12 (API 31): antes no hay colores que leer.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                TarjetaInterruptor(
                    title = stringResource(R.string.appearance_dynamic),
                    summary = stringResource(R.string.appearance_dynamic_summary),
                    enabled = dynamicColor,
                    onChange = onDynamicColorChange,
                )
            }
            TarjetaPaleta(palette, onPaletteChange)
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
            text = stringResource(R.string.appearance_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun TarjetaTema(themeMode: ThemeMode, palette: PaletteVariant, onChange: (ThemeMode) -> Unit) {
    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            TituloGrupo(stringResource(R.string.appearance_theme))
            SegmentedThemePicker(themeMode, onChange)
            PreviewTema(palette = palette, themeMode = themeMode)
        }
    }
}

/** Cosmos Theme Switcher: píldora deslizante con muelle sobre segmentos de misma anchura. */
@Composable
private fun SegmentedThemePicker(selected: ThemeMode, onChange: (ThemeMode) -> Unit) {
    val options = listOf(ThemeMode.System, ThemeMode.Light, ThemeMode.Dark)
    val labels = listOf(
        R.string.appearance_theme_system,
        R.string.appearance_theme_light,
        R.string.appearance_theme_dark,
    )
    val reduceMotion = rememberReduceMotion()
    val selectedIndex = options.indexOf(selected).takeIf { it >= 0 } ?: 0
    var contentWidthPx by remember { mutableStateOf(0f) }
    val slideProgress by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.75f, stiffness = 300f)
        },
        label = "themePill",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color = MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
    ) {
        val pillWidth = contentWidthPx / options.size
        if (contentWidthPx > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(with(LocalDensity.current) { pillWidth.toDp() })
                    .height(44.dp)
                    .graphicsLayer { translationX = slideProgress * pillWidth }
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                    ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { state -> contentWidthPx = state.size.width.toFloat() },
        ) {
            options.forEachIndexed { index, mode ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .preferredHeight(44.dp)
                        .selectable(selected = mode == selected, role = Role.RadioButton, onClick = { onChange(mode) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(labels[index]),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (mode == selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (mode == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Vista previa mock de la app: morph-a sus colores con el modo elegido (Cosmos). */
@Composable
private fun PreviewTema(
    palette: PaletteVariant,
    themeMode: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val effectiveDark = themeMode.darkTheme(isSystemInDarkTheme())
    val reduceMotion = rememberReduceMotion()
    val spec = tween(
        MotionTokens.duration(MotionTokens.NORMAL, reduceMotion),
        easing = FastOutSlowInEasing,
    )
    val tokens = palette.tokens(isDark = effectiveDark)
    // Los textos usan el esquema base de la app (como en la app real); solo los fondos
    // y acentos de la paleta morph-an, que es lo que el mock pretende enseñar.
    val background by animateColorAsState(Color(tokens.background), spec, "previewBackground")
    val surfaceVariant by animateColorAsState(Color(tokens.surfaceVariant), spec, "previewSurfaceVariant")
    val primary by animateColorAsState(Color(tokens.primary), spec, "previewPrimary")
    val onPrimary by animateColorAsState(Color(tokens.onPrimary), spec, "previewOnPrimary")
    val secondary by animateColorAsState(Color(tokens.secondary), spec, "previewSecondary")
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color = background)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(primary))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = onSurface,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.connect),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = onPrimary,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(primary, surfaceVariant, secondary).forEach { color ->
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(color))
                    }
                }
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(
                            when (themeMode) {
                                ThemeMode.System -> R.string.appearance_theme_system
                                ThemeMode.Light -> R.string.appearance_theme_light
                                ThemeMode.Dark -> R.string.appearance_theme_dark
                            },
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaInterruptor(
    title: String,
    summary: String,
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = enabled, role = Role.Switch, onValueChange = onChange)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            // El toggle lo gestiona la fila entera (accesibilidad): el Switch es solo visual.
            UsipipoSwitch(checked = enabled)
        }
    }
}

@Composable
private fun TarjetaPaleta(palette: PaletteVariant, onChange: (PaletteVariant) -> Unit) {
    UsipipoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            TituloGrupo(stringResource(R.string.appearance_palette))
            PALETAS.forEach { variante ->
                FilaPaleta(
                    label = stringResource(variante.labelRes()),
                    description = stringResource(variante.descriptionRes()),
                    palette = variante,
                    selected = palette == variante,
                    onClick = { onChange(variante) },
                )
            }
        }
    }
}

/**
 * Fila de paleta: cinco muestras de color, el nombre y una frase.
 *
 * Las muestras se pintan con los tokens de la paleta en el modo actual, no con
 * un color fijo: la fila tiene que enseñar la paleta como se vera al elegirla.
 */
@Composable
private fun FilaPaleta(
    label: String,
    description: String,
    palette: PaletteVariant,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = palette.tokens(isDark = LocalIsDarkTheme.current)
    val swatches = listOf(
        tokens.primary,
        tokens.surfaceVariant,
        tokens.background,
        tokens.secondary,
        tokens.outline,
    )
    val borde = if (selected) {
        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .then(borde)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            swatches.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(color)),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TituloGrupo(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

/** Las paletas de la pantalla, en el orden en que se muestran. */
private val PALETAS = listOf(
    PaletteVariant.AzulNoche,
    PaletteVariant.VerdeBosque,
    PaletteVariant.Ambar,
    PaletteVariant.Aqua,
    PaletteVariant.VerdeSalvia,
    PaletteVariant.Elegancia,
    PaletteVariant.NeonNocturno,
    PaletteVariant.LavaFundida,
)

@StringRes
private fun PaletteVariant.labelRes(): Int = when (this) {
    PaletteVariant.AzulNoche -> R.string.appearance_palette_azul_noche
    PaletteVariant.VerdeBosque -> R.string.appearance_palette_verde_bosque
    PaletteVariant.Ambar -> R.string.appearance_palette_ambar
    PaletteVariant.Aqua -> R.string.appearance_palette_aqua
    PaletteVariant.VerdeSalvia -> R.string.appearance_palette_verde_salvia
    PaletteVariant.Elegancia -> R.string.appearance_palette_elegancia
    PaletteVariant.NeonNocturno -> R.string.appearance_palette_neon_nocturno
    PaletteVariant.LavaFundida -> R.string.appearance_palette_lava_fundida
}

@StringRes
private fun PaletteVariant.descriptionRes(): Int = when (this) {
    PaletteVariant.AzulNoche -> R.string.appearance_palette_desc_azul_noche
    PaletteVariant.VerdeBosque -> R.string.appearance_palette_desc_verde_bosque
    PaletteVariant.Ambar -> R.string.appearance_palette_desc_ambar
    PaletteVariant.Aqua -> R.string.appearance_palette_desc_aqua
    PaletteVariant.VerdeSalvia -> R.string.appearance_palette_desc_verde_salvia
    PaletteVariant.Elegancia -> R.string.appearance_palette_desc_elegancia
    PaletteVariant.NeonNocturno -> R.string.appearance_palette_desc_neon_nocturno
    PaletteVariant.LavaFundida -> R.string.appearance_palette_desc_lava_fundida
}

@Preview(name = "Apariencia claro", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Apariencia oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppearanceScreenPreview() {
    UsipipoTheme {
        AppearanceScreen(
            themeMode = ThemeMode.System,
            animationsEnabled = true,
            palette = PaletteVariant.VerdeSalvia,
            dynamicColor = false,
            onThemeModeChange = {},
            onAnimationsChange = {},
            onPaletteChange = {},
            onDynamicColorChange = {},
            onBack = {},
        )
    }
}

@Preview(name = "Apariencia lava", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun AppearanceScreenLavaPreview() {
    UsipipoTheme {
        AppearanceScreen(
            themeMode = ThemeMode.System,
            animationsEnabled = true,
            palette = PaletteVariant.LavaFundida,
            dynamicColor = false,
            onThemeModeChange = {},
            onAnimationsChange = {},
            onPaletteChange = {},
            onDynamicColorChange = {},
            onBack = {},
        )
    }
}
