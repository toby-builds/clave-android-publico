package com.x8bit.bitwarden.ui.vault.feature.vault

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.platform.theme.ClaveDimens
import com.x8bit.bitwarden.ui.platform.components.listitem.BitwardenListItem
import com.x8bit.bitwarden.ui.platform.components.listitem.SelectionItemData
import com.x8bit.bitwarden.ui.vault.feature.item.icon.ClaveBuiltInIcons
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import com.x8bit.bitwarden.ui.vault.feature.itemlisting.model.ListingItemOverflowAction
import java.io.File
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A Composable function that displays a row item for different types of vault entries.
 *
 * @param startIcon The [IconData] object used to draw the icon at the start of the item.
 * @param startIconTestTag The test tag for the [startIcon].
 * @param label The primary text label to display for the item.
 * @param supportingLabel An optional secondary text label to display beneath the primary label.
 * @param onClick The lambda to be invoked when the item is clicked.
 * @param overflowOptions List of options to display for the item.
 * @param onOverflowOptionClick The lambda to be invoked when an overflow option is clicked.
 * @param cardStyle Indicates the type of card style to be applied.
 * @param modifier An optional [Modifier] for this Composable, defaulting to an empty Modifier.
 * This allows the caller to specify things like padding, size, etc.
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
    customIconOverride: EntryIconSelection? = null,
) {
    val fallbackIconRes = (startIcon as? IconData.Local)?.iconRes
        ?: (startIcon as? IconData.Network)?.fallbackIconRes
        ?: BitwardenDrawable.ic_globe

    // Clave: la imagen de galeria se decodifica a mapa de bits (el file:// no se pinta en la lista).
    val customFile: EntryIconSelection.CustomFile? =
        customIconOverride as? EntryIconSelection.CustomFile
    val customBitmap: ImageBitmap? by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = customFile?.path,
    ) {
        value = customFile?.let { selection ->
            withContext(Dispatchers.IO) {
                val file = File(selection.path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }
        }
    }

    val resolvedStartIcon: IconData = when (customIconOverride) {
        is EntryIconSelection.CustomFile -> startIcon

        is EntryIconSelection.BuiltIn -> {
            ClaveBuiltInIcons.drawableForKey(customIconOverride.key)
                ?.let { IconData.Local(iconRes = it) }
                ?: startIcon
        }

        null -> startIcon
    }

    BitwardenListItem(
        modifier = modifier.heightIn(min = ClaveDimens.listRowMinHeight),
        label = label,
        supportingLabel = supportingLabel,
        startIcon = resolvedStartIcon,
        startIconTestTag = startIconTestTag,
        trailingLabelIcons = trailingLabelIcons,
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
        cardStyle = cardStyle,
        startIconBitmap = customBitmap,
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

