package com.bitwarden.ui.platform.components.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
        // Clave: barra de 56 dp pegada al fondo, sin raya ni etiquetas, como la de su app.
        containerColor = BitwardenTheme.colorScheme.background.primary,
        contentColor = Color.Unspecified,
        windowInsets = windowInsets,
        modifier = modifier.height(height = 56.dp),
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
