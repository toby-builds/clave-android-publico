package com.bitwarden.ui.platform.components.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.base.util.interactiveBorder
import com.bitwarden.ui.platform.components.badge.NotificationBadge
import com.bitwarden.ui.platform.components.navigation.color.bitwardenNavigationBarItemColors
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenPlurals
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * A custom Bitwarden-themed bottom app bar item.
 *
 * @param labelRes The custom label for the navigation item.
 * @param iconRes The icon to be displayed on the navigation item.
 * @param isSelected Indicates that the navigation item is selected.
 * @param onClick The lambda to be invoked when the navigation item is clicked.
 * @param modifier A [Modifier] that you can use to apply custom modifications to the composable.
 * @param interactionSource A [MutableInteractionSource] for observing and emitting interactions
 * for this component.
 * @param notificationCount The notification count for the navigation item.
 */
@Suppress("LongMethod")
@Composable
fun RowScope.BitwardenNavigationBarItem(
    @StringRes labelRes: Int,
    @DrawableRes iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    notificationCount: Int = 0,
    isCenterAction: Boolean = false,
) {
    NavigationBarItem(
        icon = {
            BadgedBox(
                badge = {
                    NotificationBadge(
                        notificationCount = notificationCount,
                        isVisible = notificationCount > 0,
                    )
                },
            ) {
                if (isCenterAction) {
                    // Clave: el del centro, en un circulo violeta de 40 dp con el "+" blanco.
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(size = 40.dp)
                            .background(
                                color = if (
                                    BitwardenTheme.colorScheme.background.primary.luminance() <
                                    0.5f
                                ) {
                                    Color(color = 0xFF9292F9)
                                } else {
                                    Color(color = 0xFF6243E6)
                                },
                                shape = CircleShape,
                            ),
                    ) {
                        Icon(
                            painter = rememberVectorPainter(id = iconRes),
                            contentDescription = stringResource(id = labelRes),
                            tint = Color.White,
                            modifier = Modifier.size(size = 20.dp),
                        )
                    }
                } else {
                    Icon(
                        painter = rememberVectorPainter(id = iconRes),
                        contentDescription = stringResource(id = labelRes),
                        // Clave: icono de 24 dp, el tamano de Proton Pass.
                        tint = LocalContentColor.current,
                        // Clave: icono de 32 dp, como el de Proton Pass (medido sobre su captura).
                        modifier = Modifier.size(size = 32.dp),
                    )
                }
            }
        },
        label = null,
        selected = isSelected,
        onClick = onClick,
        colors = bitwardenNavigationBarItemColors(),
        interactionSource = interactionSource,
        modifier = modifier.interactiveBorder(
            interactionSource = interactionSource,
            shape = BitwardenTheme.shapes.button,
        ),
    )
}
