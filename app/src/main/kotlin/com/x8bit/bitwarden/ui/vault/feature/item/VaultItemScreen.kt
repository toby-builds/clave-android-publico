// app/src/main/kotlin/com/x8bit/bitwarden/ui/vault/feature/item/VaultItemScreen.kt
package com.x8bit.bitwarden.ui.vault.feature.item

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.x8bit.bitwarden.ui.vault.feature.item.component.itemHeader
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryCustomIconRepository
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconPickerSheet
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultItemScreen(
    cipherId: String,
    title: String,
    isFavorite: Boolean,
    isArchived: Boolean,
    iconData: IconData,
    iconRepository: EntryCustomIconRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selections by iconRepository.selections.collectAsState()
    val customOverride = selections[cipherId]
    var isPickerOpen by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    BitwardenScaffold(
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemHeader(
                value = title,
                isFavorite = isFavorite,
                isArchived = isArchived,
                relatedLocations = persistentListOf(),
                iconData = iconData,
                isExpanded = isExpanded,
                applyIconBackground = iconData is IconData.Local,
                customIconOverride = customOverride,
                onIconClick = { isPickerOpen = true },
                onExpandClick = { isExpanded = !isExpanded },
            )
        }
    }

    if (isPickerOpen) {
        EntryIconPickerSheet(
            hasCustomOrOverrideIcon = customOverride != null,
            onDismiss = { isPickerOpen = false },
            onGalleryImageSelected = { uri ->
                iconRepository.setFromGallery(cipherId, uri)
                isPickerOpen = false
            },
            onBuiltInIconSelected = { option ->
                iconRepository.setBuiltIn(cipherId, option.key)
                isPickerOpen = false
            },
            onClearIcon = {
                iconRepository.clearForCipher(cipherId)
                isPickerOpen = false
            },
        )
    }
}

