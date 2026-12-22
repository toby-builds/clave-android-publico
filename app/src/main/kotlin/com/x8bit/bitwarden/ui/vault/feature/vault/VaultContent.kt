package com.x8bit.bitwarden.ui.vault.feature.vault

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.base.util.toListItemCardStyle
import com.bitwarden.ui.platform.components.dialog.BitwardenTwoButtonDialog
import com.bitwarden.ui.platform.components.header.BitwardenExpandingListHeader
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.data.platform.repository.model.VaultSection
import com.x8bit.bitwarden.ui.platform.components.dialog.BitwardenMasterPasswordDialog
import com.x8bit.bitwarden.ui.platform.components.listitem.BitwardenGroupItem
import com.x8bit.bitwarden.ui.platform.composition.util.vfo1Foundation
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import com.x8bit.bitwarden.ui.vault.feature.itemlisting.model.ListingItemOverflowAction
import com.x8bit.bitwarden.ui.vault.feature.vault.handlers.VaultHandlers
import kotlinx.collections.immutable.ImmutableSet

private const val TOTP_TYPES_COUNT: Int = 1
private const val HIDDEN_TYPES_COUNT: Int = 2

/**
 * Content view for the [VaultScreen].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
@Suppress("LongMethod")
fun VaultContent(
    state: VaultState.ViewState.Content,
    actionCardState: VaultState.ActionCardState?,
    collapsedSections: ImmutableSet<VaultSection>,
    vaultHandlers: VaultHandlers,
    modifier: Modifier = Modifier,
    // Clave: null = todos los elementos; si trae id, solo los de esa boveda (carpeta).
    selectedFolderId: String? = null,
    // Clave: icono propio de cada elemento, para que se vea tambien en la lista.
    customIcons: Map<String, EntryIconSelection> = emptyMap(),
) {
    var masterPasswordRepromptItem by rememberSaveable {
        mutableStateOf<VaultState.ViewState.VaultItem?>(value = null)
    }
    masterPasswordRepromptItem?.let { action ->
        BitwardenMasterPasswordDialog(
            onConfirmClick = { password ->
                masterPasswordRepromptItem = null
                vaultHandlers.masterPasswordRepromptSubmit(action, password)
            },
            onDismissRequest = { masterPasswordRepromptItem = null },
        )
    }

    var overflowMasterPasswordRepromptAction by rememberSaveable {
        mutableStateOf<ListingItemOverflowAction.VaultAction?>(value = null)
    }
    overflowMasterPasswordRepromptAction?.let { action ->
        BitwardenMasterPasswordDialog(
            onConfirmClick = { password ->
                overflowMasterPasswordRepromptAction = null
                vaultHandlers.overflowMasterPasswordRepromptSubmit(action, password)
            },
            onDismissRequest = { overflowMasterPasswordRepromptAction = null },
        )
    }

    var overflowSpeedBumpAction: ListingItemOverflowAction.VaultAction? by rememberSaveable {
        mutableStateOf(value = null)
    }
    overflowSpeedBumpAction?.let { action ->
        action
            .speedBump
            ?.let { speedBump ->
                BitwardenTwoButtonDialog(
                    twoButtonDialogData = speedBump,
                    onConfirmClick = {
                        overflowSpeedBumpAction = null
                        vaultHandlers.overflowOptionClick(action)
                    },
                    onDismissClick = { overflowSpeedBumpAction = null },
                    onDismissRequest = { overflowSpeedBumpAction = null },
                )
            }
            ?: run {
                overflowSpeedBumpAction = null
                vaultHandlers.overflowOptionClick(action)
            }
    }

    val onVaultItemClick: (VaultState.ViewState.VaultItem) -> Unit = { item ->
        if (item.shouldShowMasterPasswordReprompt) {
            masterPasswordRepromptItem = item
        } else {
            vaultHandlers.vaultItemClick(item)
        }
    }
    val onVaultItemOverflowOptionClick: (
        VaultState.ViewState.VaultItem,
        ListingItemOverflowAction.VaultAction,
    ) -> Unit = { item, action ->
        if (item.shouldShowMasterPasswordReprompt && action.requiresPasswordReprompt) {
            overflowMasterPasswordRepromptAction = action
        } else if (action.speedBump != null) {
            overflowSpeedBumpAction = action
        } else {
            vaultHandlers.overflowOptionClick(action)
        }
    }
    val collectionsLabelRes = vfo1Foundation(
        new = BitwardenString.shared_folders,
        old = BitwardenString.collections,
    )
    LazyColumn(
        modifier = modifier, // ItemsList.kt:200
    ) {
        // Clave: la barra de buscar se queda fija arriba al hacer scroll, como en Proton Pass.
        stickyHeader(key = "clave_search_bar") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = BitwardenTheme.colorScheme.background.primary),
            ) {
                ClaveSearchBar(
                    onClick = vaultHandlers.searchIconClickAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp), // SearchTopBar.kt:56-57
                )
            }
        }

        claveFlatSection(
            state = state,
            onVaultItemClick = onVaultItemClick,
            onVaultItemOverflowOptionClick = onVaultItemOverflowOptionClick,
            selectedFolderId = selectedFolderId,
            customIcons = customIcons,
        )

        collectionsSection(
            state = state,
            collapsedSections = collapsedSections,
            vaultHandlers = vaultHandlers,
            labelRes = collectionsLabelRes,
        )

        item(key = "bottom_padding") {
            Spacer(modifier = Modifier.height(height = 88.dp)) // DESVIACION: VaultContent.kt:184 (espacio para barra inferior de Clave)
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}


/**
 * Clave: todas las fichas de una en una, sin agrupado por tipos. Si hay una boveda elegida
 * (selectedFolderId), solo se pintan las fichas de esa boveda.
 */
private fun LazyListScope.claveFlatSection(
    state: VaultState.ViewState.Content,
    onVaultItemClick: (VaultState.ViewState.VaultItem) -> Unit,
    onVaultItemOverflowOptionClick: (
        VaultState.ViewState.VaultItem,
        ListingItemOverflowAction.VaultAction,
    ) -> Unit,
    selectedFolderId: String? = null,
    customIcons: Map<String, EntryIconSelection> = emptyMap(),
) {
    val matchesFolder: (VaultState.ViewState.VaultItem) -> Boolean = { item ->
        selectedFolderId == null || state.folderIdByItemId[item.id] == selectedFolderId
    }
    val favoritos = state.favoriteItems.filter(matchesFolder)
    val favoritosIds = favoritos.map { it.id }.toSet()
    // Clave: los mismos grupos por fecha de la Clave vieja: Hoy, Ultimas dos semanas y el resto.
    val hoy = state
        .todayItems
        .filter(matchesFolder)
        .filterNot { it.id in favoritosIds }
    val hoyIds = hoy.map { it.id }.toSet()
    val dosSemanas = state
        .lastTwoWeeksItems
        .filter(matchesFolder)
        .filterNot { it.id in favoritosIds || it.id in hoyIds }
    val dosSemanasIds = dosSemanas.map { it.id }.toSet()
    // Clave: el resto sigue en orden alfabetico, sin repetir los de arriba.
    val resto = state
        .noFolderItems
        .filter(matchesFolder)
        .filterNot { it.id in favoritosIds || it.id in hoyIds || it.id in dosSemanasIds }
    if (favoritos.isEmpty() && hoy.isEmpty() && dosSemanas.isEmpty() && resto.isEmpty()) return

    claveItems(
        items = favoritos,
        onVaultItemClick = onVaultItemClick,
        onVaultItemOverflowOptionClick = onVaultItemOverflowOptionClick,
        customIcons = customIcons,
        keyPrefix = "fav",
    )
    if (hoy.isNotEmpty()) {
        item(key = "clave_header_hoy") {
            ClaveListHeader(label = "Hoy")
        }
        claveItems(
            items = hoy,
            onVaultItemClick = onVaultItemClick,
            onVaultItemOverflowOptionClick = onVaultItemOverflowOptionClick,
            customIcons = customIcons,
            keyPrefix = "hoy",
        )
    }
    if (dosSemanas.isNotEmpty()) {
        item(key = "clave_header_dos_semanas") {
            ClaveListHeader(label = "Últimas dos semanas")
        }
        claveItems(
            items = dosSemanas,
            onVaultItemClick = onVaultItemClick,
            onVaultItemOverflowOptionClick = onVaultItemOverflowOptionClick,
            customIcons = customIcons,
            keyPrefix = "dossemanas",
        )
    }
    claveItems(
        items = resto,
        onVaultItemClick = onVaultItemClick,
        onVaultItemOverflowOptionClick = onVaultItemOverflowOptionClick,
        customIcons = customIcons,
        keyPrefix = "item",
    )
}

/**
 * Clave: titulo de grupo dentro de la lista, con el mismo estilo del titulo del cajon.
 */
@Composable
private fun ClaveListHeader(label: String) {
    Text(
        text = label,
        style = BitwardenTheme.typography.titleMedium.copy(
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .standardHorizontalMargin()
            .padding(top = 12.dp, bottom = 4.dp),
    )
}

private fun LazyListScope.claveItems(
    items: List<VaultState.ViewState.VaultItem>,
    onVaultItemClick: (VaultState.ViewState.VaultItem) -> Unit,
    onVaultItemOverflowOptionClick: (
        VaultState.ViewState.VaultItem,
        ListingItemOverflowAction.VaultAction,
    ) -> Unit,
    customIcons: Map<String, EntryIconSelection>,
    keyPrefix: String,
) {
    if (items.isEmpty()) return
    itemsIndexed(
        items = items,
        key = { _, item -> "clave_item_${keyPrefix}_${item.id}" },
    ) { index, item ->
        VaultEntryListItem(
            startIcon = item.startIcon,
            startIconTestTag = item.startIconTestTag,
            trailingLabelIcons = item.extraIconList,
            label = item.name(),
            supportingLabel = item.supportingLabel?.invoke(),
            onClick = { onVaultItemClick(item) },
            overflowOptions = item.overflowOptions,
            onOverflowOptionClick = { action ->
                onVaultItemOverflowOptionClick(item, action)
            },
            customIconOverride = customIcons[item.id],
            cardStyle = items.toListItemCardStyle(index = index, dividerPadding = 56.dp), // DESVIACION: VaultContent.kt:221
            modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .testTag("CipherCell")
                .standardHorizontalMargin(), // FolderListRow.kt:62 (Spacing.medium horizontal)
        )
    }
}

private fun LazyListScope.collectionsSection(
    state: VaultState.ViewState.Content,
    collapsedSections: ImmutableSet<VaultSection>,
    vaultHandlers: VaultHandlers,
    @StringRes labelRes: Int,
) {
    if (state.collectionItems.isEmpty()) return
    expandingSectionHeader(
        section = VaultSection.COLLECTIONS,
        labelRes = labelRes,
        supportingLabel = state.collectionItems.count().toString(),
        collapsedSections = collapsedSections,
        onClick = vaultHandlers.sectionHeaderClick,
    )
    if (VaultSection.COLLECTIONS in collapsedSections) return
    itemsIndexed(
        items = state.collectionItems,
        key = { _, collection -> "collection_${collection.id}" },
    ) { index, collection ->
        BitwardenGroupItem(
            startIcon = IconData.Local(
                iconRes = vfo1Foundation(
                    new = BitwardenDrawable.ic_shared_folder,
                    old = BitwardenDrawable.ic_collections,
                ),
            ),
            label = collection.name,
            supportingLabel = collection.itemCount.toString(),
            onClick = { vaultHandlers.collectionClick(collection) },
            cardStyle = state
                .collectionItems
                .toListItemCardStyle(index = index, dividerPadding = 56.dp), // DESVIACION: VaultContent.kt:602
            modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .testTag("CollectionFilter")
                .standardHorizontalMargin(),
        )
    }
}

private fun LazyListScope.expandingSectionHeader(
    section: VaultSection,
    @StringRes labelRes: Int,
    supportingLabel: String,
    collapsedSections: ImmutableSet<VaultSection>,
    onClick: (VaultSection) -> Unit,
) {
    item(key = "${section.name.lowercase()}_header") {
        BitwardenExpandingListHeader(
            label = stringResource(id = labelRes),
            supportingLabel = supportingLabel,
            isExpanded = section !in collapsedSections,
            onClick = { onClick(section) },
            modifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .standardHorizontalMargin(),
        )
    }
}

/**
 * Barra de busqueda alineada con SearchTextField.kt / SearchTopBar.kt de Proton Pass.
 */
@Composable
private fun ClaveSearchBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically, // SearchTextField.kt:88
        horizontalArrangement = Arrangement.spacedBy(8.dp), // SearchTextField.kt:89
        modifier = modifier
            .height(height = 48.dp) // SearchTextField.kt:75
            .clip(shape = RoundedCornerShape(size = 16.dp)) // SearchTextField.kt:76
            .background(color = BitwardenTheme.colorScheme.background.tertiary) // SearchTextField.kt:79 (searchBarBackground equivalente)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp), // SearchTextField.kt:86
    ) {
        Icon(
            painter = rememberVectorPainter(id = BitwardenDrawable.ic_search), // SearchTextField.kt:93
            contentDescription = null,
            tint = BitwardenTheme.colorScheme.text.secondary, // SearchTextField.kt:95 (textWeak equivalente)
            modifier = Modifier.size(size = 20.dp), // DESVIACION: VaultContent.kt:707 (icono 20.dp de Clave)
        )
        Text(
            text = "Buscar en todos los elementos", // HomeContent.kt:150
            style = BitwardenTheme.typography.bodyLarge, // SearchTextField.kt:101 (defaultNorm equivalente)
            color = BitwardenTheme.colorScheme.text.secondary, // SearchTextField.kt:95
        )
    }
}

