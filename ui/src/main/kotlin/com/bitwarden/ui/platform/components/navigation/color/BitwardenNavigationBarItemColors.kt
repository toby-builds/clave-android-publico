package com.bitwarden.ui.platform.components.navigation.color

import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Provides a default set of Bitwarden-styled colors for navigation bar items.
 */
@Composable
fun bitwardenNavigationBarItemColors(): NavigationBarItemColors = NavigationBarItemColors(
    selectedIconColor = if (
        BitwardenTheme.colorScheme.background.primary.luminance() < 0.5f
    ) {
        Color(color = 0xFF9292F9)
    } else {
        Color(color = 0xFF6243E6)
    },
    unselectedIconColor = BitwardenTheme.colorScheme.text.primary,
    disabledIconColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedTextColor = BitwardenTheme.colorScheme.text.primary,
    unselectedTextColor = BitwardenTheme.colorScheme.text.primary,
    disabledTextColor = BitwardenTheme.colorScheme.outlineButton.foregroundDisabled,
    selectedIndicatorColor = Color.Transparent,
)
