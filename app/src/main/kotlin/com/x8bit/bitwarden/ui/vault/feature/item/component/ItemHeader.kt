// app/src/main/kotlin/com/x8bit/bitwarden/ui/vault/feature/item/component/ItemHeader.kt
package com.x8bit.bitwarden.ui.vault.feature.item.component

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import com.x8bit.bitwarden.ui.vault.feature.item.icon.ClaveBuiltInIcons
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import com.x8bit.bitwarden.ui.vault.feature.item.model.VaultItemLocation
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val ItemIconSize = 60.dp
// Clave: la misma forma que en la lista (circulo), para que todos los iconos se vean iguales.
private val ItemIconShape = CircleShape
private val VaultPillShape = RoundedCornerShape(24.dp)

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
    customIconOverride: EntryIconSelection? = null,
    onIconClick: (() -> Unit)? = null,
    onExpandClick: () -> Unit,
) {
    val organizationLocation = relatedLocations
        .firstOrNull { it is VaultItemLocation.Organization }
    val collectionLocations = relatedLocations
        .filterIsInstance<VaultItemLocation.Collection>()
    val folderLocations = relatedLocations
        .filterIsInstance<VaultItemLocation.Folder>()

    val locationName: String? = organizationLocation?.name
        ?: folderLocations.firstOrNull()?.name
        ?: collectionLocations.firstOrNull()?.name
        ?: "Mi caja fuerte"

    item {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .standardHorizontalMargin()
                .padding(top = 8.dp, bottom = 4.dp),
        ) {
            OverlayPinnedBadge(
                isShown = isFavorite,
                content = {
                    ItemHeaderIcon(
                        iconData = iconData,
                        customIconOverride = customIconOverride,
                        testTag = iconTestTag,
                        applyBackgroundFill = applyIconBackground,
                        modifier = Modifier
                            .size(ItemIconSize)
                            .clip(ItemIconShape)
                            .then(
                                if (onIconClick != null) {
                                    Modifier.clickable(onClick = onIconClick)
                                } else {
                                    Modifier
                                },
                            ),
                    )
                },
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val titleColor = if (isSystemInDarkTheme()) {
                    Color(0xFFD1D1D4)
                } else {
                    Color(0xFF333333)
                }
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 0.03.sp,
                    lineHeight = 34.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = titleColor,
                    modifier = Modifier.nullableTestTag(textFieldTestTag),
                )

                if (locationName != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = BitwardenTheme.colorScheme.statusBadge.success.background,
                                shape = VaultPillShape,
                            )
                            .clip(VaultPillShape)
                            .background(
                                color = BitwardenTheme.colorScheme.statusBadge.success.background,
                                shape = VaultPillShape,
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = BitwardenDrawable.ic_shield),
                            contentDescription = null,
                            tint = BitwardenTheme.colorScheme.statusBadge.success.text,
                            modifier = Modifier.height(12.dp),
                        )
                        Text(
                            text = locationName,
                            style = BitwardenTheme.typography.bodyMedium,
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
        Box(modifier = Modifier.padding(start = 0.dp, top = 6.dp, end = 6.dp, bottom = 6.dp)) {
            content()
        }
        AnimatedVisibility(
            visible = isShown,
            enter = scaleIn(),
            exit = scaleOut(),
            modifier = Modifier.align(Alignment.BottomEnd),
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
    Icon(
        painter = painterResource(id = BitwardenDrawable.ic_favorite_full),
        contentDescription = contentDescription,
        tint = BitwardenTheme.colorScheme.background.primary,
        modifier = modifier
            .size(24.dp)
            .border(width = 2.dp, color = BitwardenTheme.colorScheme.background.primary, shape = CircleShape)
            .padding(2.dp)
            .background(color = backgroundColor, shape = CircleShape)
            .padding(4.dp),
    )
}

@Composable
private fun ItemHeaderIcon(
    iconData: IconData,
    customIconOverride: EntryIconSelection?,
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
        when (customIconOverride) {
            is EntryIconSelection.CustomFile -> {
                val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = customIconOverride.path) {
                    value = withContext(Dispatchers.IO) {
                        val file = File(customIconOverride.path)
                        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                    }
                }
                bitmap?.let { img ->
                    Image(
                        bitmap = img,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .nullableTestTag(testTag),
                    )
                }
            }
            is EntryIconSelection.BuiltIn -> {
                val resId = ClaveBuiltInIcons.drawableForKey(customIconOverride.key)
                if (resId != null) {
                    Icon(
                        painter = painterResource(id = resId),
                        contentDescription = null,
                        tint = BitwardenTheme.colorScheme.icon.primary,
                        modifier = Modifier
                            .size(32.dp)
                            .nullableTestTag(testTag),
                    )
                }
            }
            null -> {
                BitwardenIcon(
                    iconData = iconData,
                    tint = if (applyBackgroundFill) {
                        BitwardenTheme.colorScheme.illustration.stroke
                    } else {
                        Color.Unspecified
                    },
                    modifier = Modifier
                        .nullableTestTag(testTag)
                        .then(if (!applyBackgroundFill) Modifier.fillMaxSize() else Modifier),
                )
            }
        }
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
        modifier = modifier.padding(8.dp),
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
                iconData = IconData.Local(iconRes = BitwardenDrawable.ic_globe),
                relatedLocations = persistentListOf(),
                isExpanded = isExpanded,
                onExpandClick = { isExpanded = !isExpanded },
                applyIconBackground = true,
            )
        }
    }
}

