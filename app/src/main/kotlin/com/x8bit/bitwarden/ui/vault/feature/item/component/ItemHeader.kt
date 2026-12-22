package com.x8bit.bitwarden.ui.vault.feature.item.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.nullableTestTag
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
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

private val ItemIconSize = 60.dp // PassItemDetailTitleRow.kt:75-76, 97-98, 118-119, 139-140, 206-207
private val ItemIconShape = RoundedCornerShape(24.dp) // PassItemDetailTitleRow.kt:76; PassShapes.kt:48, 65-67
private val VaultPillShape = RoundedCornerShape(24.dp) // PassItemDetailSubtitle.kt:77-80, 109

/**
 * Reusable composable for displaying the cipher name, favorite status, and related locations.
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

    // DESVIACION: Bitwarden no expone Share.Vault en ItemHeader, por lo que se conserva el fallback local "Mi caja fuerte".
    val locationName: String? = organizationLocation?.name
        ?: folderLocations.firstOrNull()?.name
        ?: collectionLocations.firstOrNull()?.name
        ?: "Mi caja fuerte"

    item {
        Row(
            verticalAlignment = Alignment.CenterVertically, // PassItemDetailTitleRow.kt:238-241
            horizontalArrangement = Arrangement.spacedBy(16.dp), // PassItemDetailTitleRow.kt:241; PassDimens.kt:53
            modifier = Modifier
                .fillMaxWidth()
                .standardHorizontalMargin()
                .padding(top = 8.dp, bottom = 4.dp),
        ) {
            OverlayPinnedBadge(
                isShown = isFavorite, // PassItemDetailTitleRow.kt:243-252; OverlayBadge.kt:40-59
                content = {
                    ItemHeaderIcon(
                        iconData = iconData,
                        testTag = iconTestTag,
                        applyBackgroundFill = applyIconBackground,
                        modifier = Modifier
                            .size(ItemIconSize)
                            .clip(ItemIconShape),
                    )
                },
            )

            Column(
                modifier = Modifier.weight(1f), // PassItemDetailTitleRow.kt:254-256
                verticalArrangement = Arrangement.spacedBy(8.dp), // PassItemDetailTitleRow.kt:256; PassDimens.kt:52
            ) {
                val titleColor = if (isSystemInDarkTheme()) {
                    Color(0xFFD1D1D4) // PassItemDetailTitle.kt:50; PassColors.kt:154; PassPalette.kt:134 (textNorm oscuro)
                } else {
                    Color(0xFF333333) // PassItemDetailTitle.kt:50; PassColors.kt:239; PassPalette.kt:65 (textNorm claro)
                }
                Text(
                    text = value,
                    fontSize = 28.sp, // PassItemDetailTitle.kt:41
                    fontWeight = FontWeight.W700, // PassItemDetailTitle.kt:42
                    letterSpacing = 0.03.sp, // PassItemDetailTitle.kt:43
                    lineHeight = 34.sp, // PassItemDetailTitle.kt:44
                    maxLines = 2, // PassItemDetailTitle.kt:35, 45-46
                    overflow = TextOverflow.Ellipsis, // PassItemDetailTitle.kt:46
                    color = titleColor,
                    modifier = Modifier.nullableTestTag(textFieldTestTag),
                )

                if (locationName != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically, // PassItemDetailSubtitle.kt:97
                        horizontalArrangement = Arrangement.spacedBy(4.dp), // PassItemDetailSubtitle.kt:98; PassDimens.kt:51
                        modifier = Modifier
                            .border(
                                width = 1.dp, // PassItemDetailSubtitle.kt:77-80
                                color = BitwardenTheme.colorScheme.statusBadge.success.background,
                                shape = VaultPillShape,
                            )
                            .clip(VaultPillShape)
                            .background(
                                color = BitwardenTheme.colorScheme.statusBadge.success.background,
                                shape = VaultPillShape,
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp), // PassItemDetailSubtitle.kt:93-96
                    ) {
                        Icon(
                            painter = painterResource(id = BitwardenDrawable.ic_shield),
                            contentDescription = null,
                            tint = BitwardenTheme.colorScheme.statusBadge.success.text,
                            modifier = Modifier.height(12.dp), // PassItemDetailSubtitle.kt:100-105
                        )
                        Text(
                            text = locationName,
                            style = BitwardenTheme.typography.bodyMedium, // PassItemDetailSubtitle.kt:109 (body3Norm equivalente)
                            color = BitwardenTheme.colorScheme.statusBadge.success.text,
                        )
                    }
                }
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
private fun OverlayPinnedBadge(
    isShown: Boolean,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Box(modifier = Modifier.padding(start = 0.dp, top = 6.dp, end = 6.dp, bottom = 6.dp)) { // OverlayBadge.kt:47-49
            content()
        }
        AnimatedVisibility(
            visible = isShown,
            enter = scaleIn(),
            exit = scaleOut(),
            modifier = Modifier.align(Alignment.BottomEnd), // OverlayBadge.kt:50-57
        ) {
            CircledPinnedBadge(
                backgroundColor = BitwardenTheme.colorScheme.statusBadge.success.text,
                contentDescription = stringResource(id = BitwardenString.favorite),
            )
        }
    }
}

@Composable
private fun CircledPinnedBadge(
    backgroundColor: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val ratio = 1f
    Icon(
        painter = painterResource(id = BitwardenDrawable.ic_favorite_full), // CircledBadge.kt:46, 65
        contentDescription = contentDescription,
        tint = BitwardenTheme.colorScheme.background.primary, // CircledBadge.kt:47, 66
        modifier = modifier
            .size(24.dp * ratio) // CircledBadge.kt:53
            .border(
                width = 2.dp * ratio, // CircledBadge.kt:54-57
                color = BitwardenTheme.colorScheme.background.primary,
                shape = CircleShape,
            )
            .padding(2.dp * ratio) // CircledBadge.kt:59
            .background(
                color = backgroundColor, // CircledBadge.kt:60-63
                shape = CircleShape,
            )
            .padding(4.dp * ratio), // CircledBadge.kt:64; PassDimens.kt:51
    )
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
        modifier = modifier.background(
            color = if (applyBackgroundFill) {
                BitwardenTheme.colorScheme.illustration.fillPrimary
            } else {
                BitwardenTheme.colorScheme.background.secondary
            },
            shape = ItemIconShape,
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
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            style = BitwardenTheme.typography.bodyLarge,
            color = BitwardenTheme.colorScheme.text.secondary,
            modifier = Modifier.testTag("ItemLocationText"),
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

