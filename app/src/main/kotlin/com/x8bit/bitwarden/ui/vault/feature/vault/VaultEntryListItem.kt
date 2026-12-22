package com.x8bit.bitwarden.ui.vault.feature.vault

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.ui.platform.components.listitem.BitwardenListItem
import com.x8bit.bitwarden.ui.platform.components.listitem.SelectionItemData
import com.x8bit.bitwarden.ui.vault.feature.itemlisting.model.ListingItemOverflowAction
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * A Composable function that displays a row item for different types of vault entries.
 */
@Composable
fun VaultEntryListItem(
    startIcon: IconData,
    startIconTestTag: String,
    label: String,
    onClick: () -> Unit,
    overflowOptions: ImmutableList<ListingItemOverflowAction.VaultAction>,
    onOverflowOptionClick: (ListingItemOverflowAction.VaultAction) -> Unit,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
    trailingLabelIcons: ImmutableList<IconData> = persistentListOf(),
    supportingLabel: String? = null,
) {
    BitwardenListItem(
        modifier = modifier, // ItemRow.kt:71
        label = label, // ItemRow.kt:97
        supportingLabel = supportingLabel, // ItemRow.kt:129
        startIcon = startIcon, // ItemRow.kt:75
        startIconTestTag = startIconTestTag,
        trailingLabelIcons = trailingLabelIcons, // ItemRow.kt:104-111
        onClick = onClick,
        selectionDataList = overflowOptions
            .map { option ->
                SelectionItemData(
                    text = option.title(),
                    contentDescription = option.contentDescription(),
                    onClick = { onOverflowOptionClick(option) },
                )
            }
            .toImmutableList(),
        cardStyle = cardStyle, // DESVIACION: VaultEntryListItem.kt:61 (cardStyle de Clave)
    )
}

@Preview
@Composable
private fun VaultEntryListItem_preview() {
    BitwardenTheme {
        VaultEntryListItem(
            startIcon = IconData.Local(BitwardenDrawable.ic_globe),
            startIconTestTag = "Test Tag",
            label = "Example Login",
            supportingLabel = "Username",
            onClick = {},
            overflowOptions = persistentListOf(),
            onOverflowOptionClick = {},
            cardStyle = CardStyle.Full,
            modifier = Modifier,
        )
    }
}

