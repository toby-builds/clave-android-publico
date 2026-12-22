package com.x8bit.bitwarden.ui.platform.feature.settings.folders.addedit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bitwarden.ui.platform.base.util.EventsEffect
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.appbar.BitwardenTopAppBar
import com.bitwarden.ui.platform.components.appbar.action.BitwardenOverflowActionItem
import com.bitwarden.ui.platform.components.appbar.model.OverflowMenuItemData
import com.bitwarden.ui.platform.components.button.BitwardenTextButton
import com.bitwarden.ui.platform.components.content.BitwardenErrorContent
import com.bitwarden.ui.platform.components.content.BitwardenLoadingContent
import com.bitwarden.ui.platform.components.dialog.BitwardenBasicDialog
import com.bitwarden.ui.platform.components.dialog.BitwardenLoadingDialog
import com.bitwarden.ui.platform.components.dialog.BitwardenTwoButtonDialog
import com.bitwarden.ui.platform.components.field.BitwardenTextField
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.ui.vault.feature.item.icon.ClaveBuiltInIcons
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryCustomIconRepository
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconPickerSheet
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.collections.immutable.persistentListOf

/**
 * Displays the screen for adding or editing a folder item.
 */
@Suppress("LongMethod")
@Composable
fun FolderAddEditScreen(
    onNavigateBack: () -> Unit,
    viewModel: FolderAddEditViewModel,
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    // Clave: icono de la boveda, elegido de un catalogo amplio.
    val context = LocalContext.current
    val iconRepository = remember(context) {
        EntryPointAccessors
            .fromApplication(context.applicationContext, FolderIconEntryPoint::class.java)
            .entryCustomIconRepository()
    }
    val folderIcons by iconRepository.selections.collectAsStateWithLifecycle()
    val folderIdForIcon = state.folderAddEditType.folderId
    val currentIconKey = folderIdForIcon
        ?.let { id -> folderIcons[id] as? EntryIconSelection.BuiltIn }
        ?.key
    var showIconPicker by rememberSaveable { mutableStateOf(false) }

    if (showIconPicker && folderIdForIcon != null) {
        EntryIconPickerSheet(
            builtInIcons = ClaveBuiltInIcons.defaults,
            hasCustomOrOverrideIcon = currentIconKey != null,
            onDismiss = { showIconPicker = false },
            onGalleryImageSelected = { showIconPicker = false },
            onBuiltInIconSelected = { option ->
                iconRepository.setBuiltIn(cipherId = folderIdForIcon, key = option.key)
                showIconPicker = false
            },
            onClearIcon = {
                iconRepository.clearForCipher(cipherId = folderIdForIcon)
                showIconPicker = false
            },
        )
    }

    EventsEffect(viewModel = viewModel) { event ->
        when (event) {
            is FolderAddEditEvent.NavigateBack -> onNavigateBack.invoke()
        }
    }

    FolderAddEditItemDialogs(
        dialogState = state.dialog,
        onDismissRequest = { viewModel.trySendAction(FolderAddEditAction.DismissDialog) },
    )

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    BitwardenScaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BitwardenTopAppBar(
                title = state.screenDisplayName.invoke(),
                scrollBehavior = scrollBehavior,
                navigationIcon = rememberVectorPainter(id = BitwardenDrawable.ic_close),
                navigationIconContentDescription = stringResource(id = BitwardenString.close),
                onNavigationIconClick = { viewModel.trySendAction(FolderAddEditAction.CloseClick) },
                actions = {
                    BitwardenTextButton(
                        label = stringResource(id = BitwardenString.save),
                        onClick = { viewModel.trySendAction(FolderAddEditAction.SaveClick) },
                        modifier = Modifier.testTag("SaveButton"),
                    )
                    BitwardenOverflowActionItem(
                        isVisible = state.shouldShowOverflowMenu,
                        menuItemDataList = persistentListOf(
                            OverflowMenuItemData(
                                text = stringResource(id = BitwardenString.delete),
                                // Clave: la boveda se borra en un solo paso.
                                onClick = {
                                    viewModel.trySendAction(FolderAddEditAction.DeleteClick)
                                },
                            ),
                        ),
                    )
                },
            )
        },
    ) {
        when (val viewState = state.viewState) {
            is FolderAddEditState.ViewState.Content -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Spacer(modifier = Modifier.height(height = 12.dp))
                    if (folderIdForIcon != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                            modifier = Modifier
                                .standardHorizontalMargin()
                                .fillMaxWidth()
                                .clip(shape = CircleShape)
                                .clickable { showIconPicker = true }
                                .padding(vertical = 8.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(size = 44.dp)
                                    .background(
                                        color = BitwardenTheme.colorScheme.background.secondary,
                                        shape = CircleShape,
                                    ),
                            ) {
                                Icon(
                                    painter = rememberVectorPainter(
                                        id = currentIconKey
                                            ?.let { ClaveBuiltInIcons.drawableForKey(it) }
                                            ?: BitwardenDrawable.ic_folder,
                                    ),
                                    contentDescription = null,
                                    tint = BitwardenTheme.colorScheme.icon.primary,
                                    modifier = Modifier.size(size = 24.dp),
                                )
                            }
                            Text(
                                text = "Icono de la bóveda",
                                style = BitwardenTheme.typography.bodyLarge,
                                color = BitwardenTheme.colorScheme.text.primary,
                            )
                        }
                        Spacer(modifier = Modifier.height(height = 8.dp))
                    }
                    BitwardenTextField(
                        label = stringResource(id = BitwardenString.name),
                        value = viewState.folderName,
                        onValueChange = {
                            viewModel.trySendAction(FolderAddEditAction.NameTextChange(it))
                        },
                        textFieldTestTag = "FolderNameField",
                        cardStyle = CardStyle.Full,
                        modifier = Modifier
                            .standardHorizontalMargin()
                            .fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }

            is FolderAddEditState.ViewState.Error -> {
                BitwardenErrorContent(
                    message = viewState.message(),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            is FolderAddEditState.ViewState.Loading -> {
                BitwardenLoadingContent(
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun FolderAddEditItemDialogs(
    dialogState: FolderAddEditState.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        is FolderAddEditState.DialogState.Loading -> {
            BitwardenLoadingDialog(text = dialogState.label())
        }

        is FolderAddEditState.DialogState.Error -> BitwardenBasicDialog(
            title = stringResource(id = BitwardenString.an_error_has_occurred),
            message = dialogState.message(),
            onDismissRequest = onDismissRequest,
            throwable = dialogState.throwable,
        )

        null -> Unit
    }
}

/**
 * Clave: acceso al repositorio de iconos desde la pantalla.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
private interface FolderIconEntryPoint {
    fun entryCustomIconRepository(): EntryCustomIconRepository
}
