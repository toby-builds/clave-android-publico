package com.bitwarden.ui.platform.components.appbar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.bottomDivider
import com.bitwarden.ui.platform.base.util.mirrorIfRtl
import com.bitwarden.ui.platform.base.util.scrolledContainerBottomDivider
import com.bitwarden.ui.platform.components.appbar.color.bitwardenTopAppBarColors
import com.bitwarden.ui.platform.components.appbar.model.TopAppBarDividerStyle
import com.bitwarden.ui.platform.components.button.BitwardenStandardIconButton
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * A custom Bitwarden-themed medium top app bar with support for actions.
 */
@Composable
fun BitwardenMediumTopAppBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets
        .union(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
    navigationIcon: NavigationIcon? = null,
    dividerStyle: TopAppBarDividerStyle = TopAppBarDividerStyle.ON_SCROLL,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        windowInsets = windowInsets,
        colors = bitwardenTopAppBarColors(),
        scrollBehavior = scrollBehavior,
        expandedHeight = 56.dp, // DESVIACION: BitwardenMediumTopAppBar.kt:65 (SearchTopBar.kt:57 usa 16.dp + 48.dp + 16.dp)
        navigationIcon = {
            navigationIcon?.let {
                BitwardenStandardIconButton(
                    painter = it.navigationIcon,
                    contentDescription = it.navigationIconContentDescription,
                    onClick = it.onNavigationIconClick,
                    modifier = Modifier
                        .testTag(tag = "CloseButton")
                        .mirrorIfRtl(),
                )
            }
        },
        title = {
            Text(
                text = title,
                style = BitwardenTheme.typography.headlineMedium.copy(
                    // Clave: 20 sp y dos lineas para que el titulo se lea entero; a 28 sp
                    // "Todos los elementos" necesita 277 dp y solo hay unos 184 dp.
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 2,
                overflow = TextOverflow.Clip,
                modifier = Modifier.testTag(tag = "PageTitleLabel"),
            )
        },
        modifier = modifier
            .testTag(tag = "HeaderBarComponent")
            .scrolledContainerBottomDivider(
                topAppBarScrollBehavior = scrollBehavior,
                enabled = when (dividerStyle) {
                    TopAppBarDividerStyle.NONE -> false
                    TopAppBarDividerStyle.STATIC -> false
                    TopAppBarDividerStyle.ON_SCROLL -> true
                },
            )
            .bottomDivider(
                enabled = when (dividerStyle) {
                    TopAppBarDividerStyle.NONE -> false
                    TopAppBarDividerStyle.STATIC -> true
                    TopAppBarDividerStyle.ON_SCROLL -> false
                },
            ),
        actions = actions,
    )
}

@Preview(showBackground = true)
@Composable
private fun BitwardenMediumTopAppBar_preview() {
    BitwardenTheme {
        BitwardenMediumTopAppBar(
            title = "Preview Title",
            scrollBehavior = TopAppBarDefaults
                .exitUntilCollapsedScrollBehavior(
                    rememberTopAppBarState(),
                ),
            actions = {
                BitwardenStandardIconButton(
                    vectorIconRes = BitwardenDrawable.ic_ellipsis_vertical,
                    contentDescription = "",
                    onClick = { },
                )
            },
        )
    }
}

