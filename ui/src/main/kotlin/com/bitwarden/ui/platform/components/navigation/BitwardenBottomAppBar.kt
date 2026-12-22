package com.bitwarden.ui.platform.components.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import com.bitwarden.ui.platform.components.navigation.model.NavigationItem
import com.bitwarden.ui.platform.theme.BitwardenTheme
import kotlinx.collections.immutable.ImmutableList

/**
 * A custom Bitwarden-themed bottom app bar.
 */
@Composable
fun BitwardenBottomAppBar(
    navigationItems: ImmutableList<NavigationItem>,
    selectedItem: NavigationItem?,
    onClick: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = BottomAppBarDefaults.windowInsets,
) {
    BottomAppBar(
        // Clave: barra de 56 dp sin etiquetas. Fondo de Proton Pass:
        // #13131D (ShadowyCove) en oscuro y #FFFFFF (White100) en claro.
        containerColor = if (BitwardenTheme.colorScheme.background.primary.luminance() < 0.5f) {
            Color(color = 0xFF13131D)
        } else {
            Color(color = 0xFFFFFFFF)
        },
        contentColor = Color.Unspecified,
        windowInsets = windowInsets,
        modifier = modifier.height(height = 70.dp), // Clave: 70 dp (un 10% mas que 64) para los iconos de 35 dp.
    ) {
        navigationItems.forEach { navigationItem ->
            BitwardenNavigationBarItem(
                labelRes = navigationItem.labelRes,
                iconRes = navigationItem.iconRes,
                notificationCount = navigationItem.notificationCount,
                isCenterAction = navigationItem.isCenterAction,
                isSelected = selectedItem == navigationItem,
                onClick = { onClick(navigationItem) },
                // Clave: los cinco reparten el ancho por igual, como en su barra.
                modifier = Modifier
                    .weight(weight = 1f)
                    .testTag(tag = navigationItem.testTag),
            )
        }
    }
}
