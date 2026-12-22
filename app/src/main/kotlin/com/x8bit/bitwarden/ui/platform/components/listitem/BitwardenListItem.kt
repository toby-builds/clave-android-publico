package com.x8bit.bitwarden.ui.platform.components.listitem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.nullableTestTag
import com.bitwarden.ui.platform.base.util.orNullIfBlank
import com.bitwarden.ui.platform.components.button.BitwardenStandardIconButton
import com.bitwarden.ui.platform.components.dialog.BitwardenSelectionDialog
import com.bitwarden.ui.platform.components.dialog.row.BitwardenBasicDialogRow
import com.bitwarden.ui.platform.components.icon.BitwardenIcon
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.platform.theme.ClaveDimens
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A Composable function that displays a row item aligned with ItemRow.kt of Proton Pass.
 */
@Suppress("LongMethod")
@Composable
fun BitwardenListItem(
    label: String,
    startIcon: IconData,
    onClick: () -> Unit,
    selectionDataList: ImmutableList<SelectionItemData>,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
    labelTestTag: String? = null,
    optionsTestTag: String? = null,
    secondSupportingLabel: String? = null,
    secondSupportingLabelTestTag: String? = null,
    supportingLabel: String? = null,
    supportingLabelTestTag: String? = null,
    startIconTestTag: String? = null,
    trailingLabelIcons: ImmutableList<IconData> = persistentListOf(),
    // Clave: icono propio ya decodificado (imagen de galeria); si viene, manda sobre startIcon.
    startIconBitmap: ImageBitmap? = null,
) {
    var shouldShowDialog by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth() // ItemRow.kt:72
            .height(IntrinsicSize.Min) // ItemRow.kt:73
            .cardStyle(
                cardStyle = cardStyle,
                onClick = onClick,
                role = Role.Button,
                paddingStart = 16.dp, // FolderListRow.kt:62 (Spacing.medium)
                paddingEnd = 4.dp, // DESVIACION: BitwardenListItem.kt:92 (espacio para boton overflow)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp), // Clave: VaultListActivity.kt:1084
    ) {
        // Clave: recuadro y icono con las medidas de Clave (ClaveDimens), un poco mas grandes.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size = ClaveDimens.listIconBoxSize)
                .background(
                    color = BitwardenTheme.colorScheme.background.secondary,
                    shape = BitwardenTheme.shapes.favicon,
                ),
        ) {
            if (startIconBitmap != null) {
                Image(
                    bitmap = startIconBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .nullableTestTag(tag = startIconTestTag)
                        .size(size = ClaveDimens.listIconSize)
                        .clip(BitwardenTheme.shapes.favicon),
                )
            } else {
                BitwardenIcon(
                    iconData = startIcon,
                    tint = BitwardenTheme.colorScheme.icon.primary,
                    modifier = Modifier
                        .nullableTestTag(tag = startIconTestTag)
                        .size(size = ClaveDimens.listIconSize)
                        .clip(BitwardenTheme.shapes.favicon),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 20.dp) // ItemRow.kt:78 (end = 20.dp)
                .fillMaxHeight(), // ItemRow.kt:79
            verticalArrangement = Arrangement.Center, // ItemRow.kt:80
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically, // ItemRow.kt:83
                horizontalArrangement = Arrangement.spacedBy(4.dp), // ItemRow.kt:84 (Spacing.extraSmall)
            ) {
                Text(
                    text = label,
                    style = BitwardenTheme.typography.bodyLarge.copy(
                        fontSize = ClaveDimens.listTitleSize, // Clave: ClaveDimens
                        fontWeight = FontWeight.SemiBold, // DESVIACION: BitwardenListItem.kt:114
                    ),
                    color = BitwardenTheme.colorScheme.text.primary, // ItemRow.kt:101
                    maxLines = 1, // ItemRow.kt:100
                    overflow = TextOverflow.Ellipsis, // ItemRow.kt:99
                    modifier = Modifier
                        .nullableTestTag(tag = labelTestTag)
                        .weight(weight = 1f, fill = false), // ItemRow.kt:96
                )

                trailingLabelIcons.forEach { iconData ->
                    Spacer(modifier = Modifier.width(8.dp)) // DESVIACION: BitwardenListItem.kt:125
                    BitwardenIcon(
                        iconData = iconData, // ItemRow.kt:104-111
                        tint = BitwardenTheme.colorScheme.icon.primary, // ItemRow.kt:109
                        modifier = Modifier.size(size = 16.dp), // ItemRow.kt:106 (Spacing.medium equivalente)
                    )
                }
            }

            secondSupportingLabel.orNullIfBlank()?.let { secondSupportLabel ->
                Text(
                    text = secondSupportLabel,
                    style = BitwardenTheme.typography.bodyMedium.copy(
                        fontSize = ClaveDimens.listSubtitleSize,
                    ), // Clave: ClaveDimens
                    color = BitwardenTheme.colorScheme.text.secondary, // ItemRow.kt:130
                    maxLines = 1, // ItemRow.kt:132
                    overflow = TextOverflow.Ellipsis, // ItemRow.kt:131
                    modifier = Modifier.nullableTestTag(tag = secondSupportingLabelTestTag),
                )
            }

            supportingLabel.orNullIfBlank()?.let { supportLabel ->
                Text(
                    text = supportLabel,
                    style = BitwardenTheme.typography.bodyMedium.copy(
                        fontSize = ClaveDimens.listSubtitleSize,
                    ), // Clave: ClaveDimens
                    color = BitwardenTheme.colorScheme.text.secondary, // ItemRow.kt:130
                    maxLines = 1, // ItemRow.kt:132
                    overflow = TextOverflow.Ellipsis, // ItemRow.kt:131
                    modifier = Modifier.nullableTestTag(tag = supportingLabelTestTag),
                )
            }
        }

        if (selectionDataList.isNotEmpty()) {
            BitwardenStandardIconButton(
                vectorIconRes = BitwardenDrawable.ic_ellipsis_horizontal,
                contentDescription = stringResource(id = BitwardenString.more_options),
                onClick = { shouldShowDialog = true },
                modifier = Modifier.nullableTestTag(tag = optionsTestTag),
            )
        }
    }

    if (shouldShowDialog) {
        BitwardenSelectionDialog(
            title = label,
            onDismissRequest = { shouldShowDialog = false },
            selectionItems = {
                selectionDataList.forEach { itemData ->
                    BitwardenBasicDialogRow(
                        modifier = Modifier
                            .semantics { contentDescription = itemData.contentDescription }
                            .testTag(tag = "AlertSelectionOption"),
                        text = itemData.text,
                        onClick = {
                            shouldShowDialog = false
                            itemData.onClick()
                        },
                    )
                }
            },
        )
    }
}

/**
 * Wrapper for an individual selection item's data.
 */
data class SelectionItemData(
    val text: String,
    val onClick: () -> Unit,
    val contentDescription: String = text,
    val testTag: String? = null,
)

@Preview
@Composable
private fun BitwardenListItem_preview() {
    BitwardenTheme {
        BitwardenListItem(
            label = "Sample Label",
            supportingLabel = "Jan 3, 2024, 10:35 AM",
            startIcon = IconData.Local(BitwardenDrawable.ic_file_text),
            onClick = {},
            selectionDataList = persistentListOf(),
            cardStyle = CardStyle.Full,
        )
    }
}

