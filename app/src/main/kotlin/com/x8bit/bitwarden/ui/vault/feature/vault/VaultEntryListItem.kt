// app/src/main/kotlin/com/x8bit/bitwarden/ui/vault/feature/vault/VaultEntryListItem.kt
package com.x8bit.bitwarden.ui.vault.feature.vault

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.components.icon.BitwardenIcon
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.platform.theme.ClaveDimens
import com.x8bit.bitwarden.ui.vault.feature.item.icon.ClaveBuiltInIcons
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun VaultEntryListItem(
    title: String,
    subtitle: String?,
    defaultIconData: IconData,
    customIconOverride: EntryIconSelection?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ClaveDimens.listIconTextSpacing),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ClaveDimens.listRowMinHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(ClaveDimens.listIconBoxSize)
                .clip(RoundedCornerShape(12.dp))
                .background(BitwardenTheme.colorScheme.background.secondary),
        ) {
            when (customIconOverride) {
                is EntryIconSelection.CustomFile -> {
                    val bitmap by produceState<ImageBitmap?>(
                        initialValue = null,
                        key1 = customIconOverride.path,
                    ) {
                        value = withContext(Dispatchers.IO) {
                            val file = File(customIconOverride.path)
                            if (file.exists()) {
                                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                            } else {
                                null
                            }
                        }
                    }
                    bitmap?.let { img ->
                        Image(
                            bitmap = img,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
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
                            modifier = Modifier.size(ClaveDimens.listIconSize),
                        )
                    }
                }

                null -> {
                    BitwardenIcon(
                        iconData = defaultIconData,
                        tint = BitwardenTheme.colorScheme.icon.primary,
                        modifier = Modifier.size(ClaveDimens.listIconSize),
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = ClaveDimens.listTitleSize,
                color = BitwardenTheme.colorScheme.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = ClaveDimens.listSubtitleSize,
                    color = BitwardenTheme.colorScheme.text.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

