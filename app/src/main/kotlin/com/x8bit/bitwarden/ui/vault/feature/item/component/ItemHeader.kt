package com.x8bit.bitwarden.ui.vault.feature.item.component

import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.nullableTestTag
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.field.BitwardenTextField
import com.bitwarden.ui.platform.components.header.BitwardenExpandingHeader
import com.bitwarden.ui.platform.components.icon.BitwardenIcon
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.ui.vault.feature.item.model.VaultItemLocation
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Reusable composable for displaying the cipher name, favorite status, and related locations.
 *
 * @param value The name of the cipher.
 * @param isFavorite Whether the cipher is a favorite.
 * @param isArchived Whether the cipher is archived.
 * @param relatedLocations The locations the cipher is assigned to.
 * @param iconData The icon to be displayed.
 * @param isExpanded Whether the related locations are expanded.
 * @param applyIconBackground Whether a background should be applied to the header icon.
 * @param iconTestTag The test tag for the icon.
 * @param textFieldTestTag The test tag for the name field.
 * @param onExpandClick The action to be performed when the expandable text row is clicked.
 */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
fun LazyListScope.itemHeader(
    value: String,
    isFavorite: Boolean,
    isArchived: Boolean,
    relatedLocations: ImmutableList<VaultItemLocation>,
    iconData: IconData,
    isExpanded: Boolean,
    applyIconBackground: Boolean,
    iconTestTag: String? = null,
    textFieldTestTag: String? = null,
    onExpandClick: () -> Unit,
) {
    val organizationLocation = relatedLocations
        .firstOrNull { it is VaultItemLocation.Organization }

    val collectionLocations = relatedLocations
        .filterIsInstance<VaultItemLocation.Collection>()

    val folderLocations = relatedLocations
        .filterIsInstance<VaultItemLocation.Folder>()

    // Clave: la boveda va en una pildora verde debajo del nombre.
    val locationName: String? = organizationLocation?.name
        ?: folderLocations.firstOrNull()?.name
        ?: collectionLocations.firstOrNull()?.name
        ?: stringResource(id = BitwardenString.my_vault)

    item {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .standardHorizontalMargin()
                .padding(top = 8.dp, bottom = 4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        color = BitwardenTheme.colorScheme.background.secondary,
                        shape = BitwardenTheme.shapes.favicon,
                    )
                    .padding(8.dp),
            ) {
                ItemHeaderIcon(
                    iconData = iconData,
                    testTag = iconTestTag,
                    applyBackgroundFill = false,
                    modifier = Modifier.size(56.dp),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            ) {
                Text(
                    text = value,
                    style = BitwardenTheme.typography.titleMedium.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = BitwardenTheme.colorScheme.text.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.nullableTestTag(textFieldTestTag),
                )
                if (locationName != null) {
                    Text(
                        text = locationName,
                        style = BitwardenTheme.typography.labelMedium,
                        color = BitwardenTheme.colorScheme.statusBadge.success.text,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .background(
                                color = BitwardenTheme.colorScheme.statusBadge.success.background,
                                shape = RoundedCornerShape(percent = 50),
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
            if (isFavorite) {
                Icon(
                    painter = painterResource(id = BitwardenDrawable.ic_favorite_full),
                    contentDescription = stringResource(id = BitwardenString.favorite),
                    tint = BitwardenTheme.colorScheme.icon.primary,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }

    if (isArchived) {
        item(key = "archiveItem") {
            ItemLocationListItem(
                vectorPainter = rememberVectorPainter(id = BitwardenDrawable.ic_archive),
                text = stringResource(id = BitwardenString.archived),
                iconTestTag = "ArchiveIcon",
                modifier = Modifier
                    .standardHorizontalMargin()
                    .fillMaxWidth()
                    .animateItem()
                    .cardStyle(
                        cardStyle = CardStyle.Middle(hasDivider = false),
                        paddingVertical = 0.dp,
                        paddingHorizontal = 16.dp,
                    ),
            )
        }
    }

}

@Composable
private fun ItemHeaderIcon(
    iconData: IconData,
    applyBackgroundFill: Boolean,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.then(
            if (applyBackgroundFill) {
                Modifier.background(
                    color = BitwardenTheme.colorScheme.illustration.fillPrimary,
                    shape = BitwardenTheme.shapes.favicon,
                )
            } else {
                Modifier
            },
        ),
    ) {
        BitwardenIcon(
            iconData = iconData,
            tint = if (applyBackgroundFill) {
                BitwardenTheme.colorScheme.illustration.stroke
            } else {
                Color.Unspecified
            },
            modifier = Modifier
                .nullableTestTag(testTag)
                .then(
                    if (!applyBackgroundFill) Modifier.fillMaxSize() else Modifier,
                ),
        )
    }
}

@Composable
private fun LazyItemScope.ItemLocationListItem(
    vectorPainter: VectorPainter,
    iconTestTag: String?,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = modifier
            .padding(8.dp),
    ) {
        Icon(
            painter = vectorPainter,
            tint = BitwardenTheme.colorScheme.icon.primary,
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .nullableTestTag(iconTestTag),
        )
        Text(
            text = text,
            style = BitwardenTheme.typography.bodyLarge,
            color = BitwardenTheme.colorScheme.text.secondary,
            modifier = Modifier
                .padding(start = 16.dp)
                .testTag("ItemLocationText"),
        )
    }
}

//region Previews
@Composable
@Preview
private fun ItemHeaderWithLocalIcon_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Login without favicon",
                isFavorite = true,
                isArchived = false,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_globe,
                ),
                relatedLocations = persistentListOf(),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderWithNetworkIcon_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Login with favicon",
                isFavorite = true,
                isArchived = false,
                iconData = IconData.Network(
                    uri = "mockuri",
                    fallbackIconRes = BitwardenDrawable.ic_globe,
                ),
                relatedLocations = persistentListOf(),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = false,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderWithOrganization_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Login without favicon",
                isFavorite = true,
                isArchived = true,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_globe,
                ),
                relatedLocations = persistentListOf(
                    VaultItemLocation.Organization("Stark Industries"),
                ),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderWithOrgAndSingleCollection_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Login without favicon",
                isFavorite = true,
                isArchived = false,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_globe,
                ),
                relatedLocations = persistentListOf(
                    VaultItemLocation.Organization("Stark Industries"),
                    VaultItemLocation.Collection("Marketing"),
                ),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderWithOrgAndMultiCollection_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Login without favicon",
                isFavorite = true,
                isArchived = false,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_payment_card_brand_visa,
                ),
                relatedLocations = persistentListOf(
                    VaultItemLocation.Organization("Stark Industries"),
                    VaultItemLocation.Collection("Marketing"),
                    VaultItemLocation.Collection("Product"),
                ),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = false,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderWithOrgSingleCollectionAndFolder_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "Note without favicon",
                isFavorite = true,
                isArchived = true,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_note,
                ),
                relatedLocations = persistentListOf(
                    VaultItemLocation.Organization("Stark Industries"),
                    VaultItemLocation.Collection("Marketing"),
                    VaultItemLocation.Folder("Competition"),
                ),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}

@Composable
@Preview
private fun ItemHeaderFolderOnly_Preview() {
    var isExpanded by remember { mutableStateOf(false) }
    BitwardenTheme {
        LazyColumn {
            itemHeader(
                value = "SSH key in a folder",
                isFavorite = true,
                isArchived = true,
                iconData = IconData.Local(
                    iconRes = BitwardenDrawable.ic_ssh_key,
                ),
                relatedLocations = persistentListOf(
                    VaultItemLocation.Folder("Competition"),
                ),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}
//endregion Previews
