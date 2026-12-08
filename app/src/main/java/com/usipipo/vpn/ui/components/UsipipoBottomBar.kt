package com.usipipo.vpn.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.usipipo.vpn.ui.nav.MainTab
import com.usipipo.vpn.ui.nav.iconRes
import com.usipipo.vpn.ui.nav.labelRes
import com.usipipo.vpn.ui.nav.selectedIconRes
import com.usipipo.vpn.ui.theme.LocalBottomBarColors
import com.usipipo.vpn.ui.theme.MotionTokens
import com.usipipo.vpn.ui.theme.rememberReduceMotion
import com.usipipo.vpn.ui.theme.UsipipoTheme

/**
 * Barra inferior con las cuatro pestañas principales: píldora tonal tras la activa, etiqueta
 * siempre visible, icono de contorno en las inactivas y relleno en la activa.
 *
 * El icono y la etiqueta activos usan `onPrimaryContainer` sobre `primaryContainer`: es el
 * par con contraste suficiente en las ocho paletas (el token `bottomBarActive` en Ámbar
 * claro sobre la píldora daba 2,59:1). El fondo y el color inactivo siguen siendo de la paleta.
 */
@Composable
fun UsipipoBottomBar(
    tab: MainTab,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bar = LocalBottomBarColors.current
    val scheme = MaterialTheme.colorScheme
    val reduceMotion = rememberReduceMotion()
    NavigationBar(
        modifier = modifier,
        containerColor = bar.container,
    ) {
        for (entry in MainTab.entries) {
            val selected = entry == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onTabClick(entry) },
                icon = {
                    AnimatedContent(
                        targetState = selected,
                        transitionSpec = {
                            if (reduceMotion) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                (fadeIn(tween(MotionTokens.FAST)) + scaleIn(tween(MotionTokens.FAST), initialScale = 0.85f))
                                    .togetherWith(
                                        fadeOut(tween(MotionTokens.FAST)) + scaleOut(tween(MotionTokens.FAST), targetScale = 0.85f),
                                    )
                            }
                        },
                        label = "navIcon",
                    ) { isSelected ->
                        Icon(
                            painter = painterResource(if (isSelected) entry.selectedIconRes else entry.iconRes),
                            // La etiqueta ya está a la vista: TalkBack no debe leerla dos veces.
                            contentDescription = null,
                        )
                    }
                },
                label = { Text(stringResource(entry.labelRes)) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = scheme.onPrimaryContainer,
                    selectedTextColor = scheme.onPrimaryContainer,
                    indicatorColor = scheme.primaryContainer,
                    unselectedIconColor = bar.inactive,
                    unselectedTextColor = bar.inactive,
                ),
            )
        }
    }
}

@Preview(name = "Barra inferior")
@Preview(name = "Barra inferior oscura", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewUsipipoBottomBar() {
    UsipipoTheme {
        Surface {
            UsipipoBottomBar(tab = MainTab.Home, onTabClick = {})
        }
    }
}
