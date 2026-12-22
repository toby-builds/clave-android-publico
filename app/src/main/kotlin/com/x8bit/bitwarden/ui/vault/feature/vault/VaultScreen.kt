package com.x8bit.bitwarden.ui.vault.feature.vault

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bitwarden.ui.platform.base.util.EventsEffect
import com.bitwarden.ui.platform.base.util.LifecycleEventEffect
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.account.BitwardenAccountSwitcher
import com.bitwarden.ui.platform.components.animation.AnimateNullableContentVisibility
import com.bitwarden.ui.platform.components.appbar.BitwardenMediumTopAppBar
import com.bitwarden.ui.platform.components.appbar.NavigationIcon
import com.bitwarden.ui.platform.components.appbar.action.BitwardenOverflowActionItem
import com.bitwarden.ui.platform.components.appbar.model.OverflowMenuItemData
import com.bitwarden.ui.platform.components.appbar.model.TopAppBarDividerStyle
import com.bitwarden.ui.platform.components.button.model.BitwardenButtonData
import com.bitwarden.ui.platform.components.card.actionCardExitAnimation
import com.bitwarden.ui.platform.components.content.BitwardenErrorContent
import com.bitwarden.ui.platform.components.content.BitwardenLoadingContent
import com.bitwarden.ui.platform.components.dialog.BitwardenBasicDialog
import com.bitwarden.ui.platform.components.dialog.BitwardenLoadingDialog
import com.bitwarden.ui.platform.components.dialog.BitwardenSelectionDialog
import com.bitwarden.ui.platform.components.dialog.BitwardenTwoButtonDialog
import com.bitwarden.ui.platform.components.dialog.PremiumRequiredDialog
import com.bitwarden.ui.platform.components.dialog.row.BitwardenBasicDialogRow
import com.bitwarden.ui.platform.components.fab.BitwardenFloatingActionButton
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.bitwarden.ui.platform.components.scaffold.model.BitwardenPullToRefreshState
import com.bitwarden.ui.platform.components.scaffold.model.rememberBitwardenPullToRefreshState
import com.bitwarden.ui.platform.components.snackbar.BitwardenSnackbar
import com.bitwarden.ui.platform.components.snackbar.BitwardenSnackbarHost
import com.bitwarden.ui.platform.components.snackbar.model.BitwardenSnackbarHostState
import com.bitwarden.ui.platform.components.snackbar.model.rememberBitwardenSnackbarHostState
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.composition.LocalIntentManager
import com.bitwarden.ui.platform.manager.IntentManager
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenPlurals
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.bitwarden.ui.util.asText
import com.x8bit.bitwarden.ui.platform.components.dialog.BitwardenMasterPasswordDialog
import com.x8bit.bitwarden.ui.platform.composition.LocalAppReviewManager
import com.x8bit.bitwarden.ui.platform.feature.search.model.SearchType
import com.x8bit.bitwarden.ui.platform.feature.vaultunlocked.VaultUnlockedGraph
import com.x8bit.bitwarden.ui.platform.manager.review.AppReviewManager
import com.x8bit.bitwarden.ui.platform.util.ScreenTags
import com.x8bit.bitwarden.ui.vault.components.ClaveCreateChoice
import com.x8bit.bitwarden.ui.vault.components.ClaveCreateItemSheet
import com.x8bit.bitwarden.ui.vault.components.model.CreateVaultItemType
import com.x8bit.bitwarden.ui.vault.feature.item.icon.ClaveBuiltInIcons
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryCustomIconRepository
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import com.x8bit.bitwarden.ui.vault.feature.vault.handlers.VaultHandlers
import com.x8bit.bitwarden.ui.vault.model.VaultAddEditType
import com.x8bit.bitwarden.ui.vault.model.VaultItemListingType
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val APP_REVIEW_DELAY = 3000L

/**
 * The vault screen for the application.
 */
@Suppress("LongMethod", "CyclomaticComplexMethod")
@Composable
fun VaultScreen(
    viewModel: VaultViewModel = hiltViewModel(),
    onNavigateToVaultAddItemScreen: (route: VaultUnlockedGraph.VaultAddEditRoute) -> Unit,
    onNavigateToGenerator: () -> Unit = {},
    onNavigateToVaultItemScreen: (route: VaultUnlockedGraph.VaultItemRoute) -> Unit,
    onNavigateToVaultEditItemScreen: (route: VaultUnlockedGraph.VaultAddEditRoute) -> Unit,
    onNavigateToVerificationCodeScreen: () -> Unit,
    onNavigateToVaultItemListingScreen: (vaultItemType: VaultItemListingType) -> Unit,
    onNavigateToSearchVault: (searchType: SearchType.Vault) -> Unit,
    onDimBottomNavBarRequest: (shouldDim: Boolean) -> Unit,
    onNavigateToImportLogins: () -> Unit,
    onNavigateToSetupAutofill: () -> Unit,
    onNavigateToSetupBrowserAutofill: () -> Unit,
    onNavigateToAddFolderScreen: (selectedFolderId: String?) -> Unit,
    onNavigateToEditFolderScreen: (folderId: String) -> Unit,
    onNavigateToAboutScreen: () -> Unit,
    onNavigateToAutofillScreen: () -> Unit,
    onNavigateToPlan: () -> Unit,
    intentManager: IntentManager = LocalIntentManager.current,
    appReviewManager: AppReviewManager = LocalAppReviewManager.current,
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberBitwardenPullToRefreshState(
        isEnabled = state.isPullToRefreshEnabled,
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.trySendAction(VaultAction.RefreshPull) },
    )
    val snackbarHostState = rememberBitwardenSnackbarHostState()
    LifecycleEventEffect { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                viewModel.trySendAction(VaultAction.LifecycleResumed)
            }

            else -> Unit
        }
    }
    val scope = rememberCoroutineScope()
    val launchPrompt = remember {
        {
            scope.launch {
                delay(APP_REVIEW_DELAY.milliseconds)
                appReviewManager.promptForReview()
            }
        }
    }
    EventsEffect(viewModel = viewModel) { event ->
        when (event) {
            is VaultEvent.NavigateToAddItemScreen -> {
                onNavigateToVaultAddItemScreen(
                    VaultUnlockedGraph.VaultAddEditRoute(
                        vaultAddEditType = VaultAddEditType.AddItem(),
                        vaultItemCipherType = event.type,
                    ),
                )
            }

            VaultEvent.NavigateToVaultSearchScreen -> onNavigateToSearchVault(SearchType.Vault.All)

            is VaultEvent.NavigateToVerificationCodeScreen -> {
                onNavigateToVerificationCodeScreen()
            }

            is VaultEvent.NavigateToVaultItem -> {
                onNavigateToVaultItemScreen(
                    VaultUnlockedGraph.VaultItemRoute(
                        vaultItemId = event.itemId,
                        cipherType = event.type,
                    ),
                )
            }

            is VaultEvent.NavigateToEditVaultItem -> {
                onNavigateToVaultEditItemScreen(
                    VaultUnlockedGraph.VaultAddEditRoute(
                        vaultAddEditType = VaultAddEditType.EditItem(vaultItemId = event.itemId),
                        vaultItemCipherType = event.type,
                    ),
                )
            }

            is VaultEvent.NavigateToItemListing -> {
                onNavigateToVaultItemListingScreen(event.itemListingType)
            }

            is VaultEvent.NavigateToUrl -> intentManager.launchUri(event.url.toUri())
            VaultEvent.NavigateToImportLogins -> onNavigateToImportLogins()
            VaultEvent.NavigateToSetupAutofill -> onNavigateToSetupAutofill()
            VaultEvent.NavigateToSetupBrowserAutofill -> onNavigateToSetupBrowserAutofill()
            is VaultEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.data)
            VaultEvent.PromptForAppReview -> {
                launchPrompt.invoke()
            }

            VaultEvent.NavigateToAddFolder -> {
                onNavigateToAddFolderScreen(null)
            }

            VaultEvent.NavigateToAbout -> onNavigateToAboutScreen()

            is VaultEvent.ShowShareSheet -> {
                intentManager.shareText(event.content)
            }

            VaultEvent.NavigateToAutofillSettings -> onNavigateToAutofillScreen()

            VaultEvent.NavigateToUpgradePremium -> onNavigateToPlan()
        }
    }
    val vaultHandlers = remember(viewModel) { VaultHandlers.create(viewModel) }
    VaultScreenScaffold(
        state = state,
        pullToRefreshState = pullToRefreshState,
        vaultHandlers = vaultHandlers,
        onDimBottomNavBarRequest = onDimBottomNavBarRequest,
        snackbarHostState = snackbarHostState,
        onNavigateToAddFolderScreen = onNavigateToAddFolderScreen,
        onNavigateToEditFolderScreen = onNavigateToEditFolderScreen,
        onNavigateToGenerator = onNavigateToGenerator,
        onCreateFolder = { name, iconKey ->
            viewModel.trySendAction(VaultAction.AddFolderClick(name = name, iconKey = iconKey))
        },
        onDeleteFolder = { folderId ->
            viewModel.trySendAction(VaultAction.DeleteFolderClick(folderId = folderId))
        },
    )
}

/**
 * Scaffold for the [VaultScreen]
 */
@Suppress("LongMethod")
@Composable
private fun VaultScreenScaffold(
    state: VaultState,
    pullToRefreshState: BitwardenPullToRefreshState,
    vaultHandlers: VaultHandlers,
    onDimBottomNavBarRequest: (shouldDim: Boolean) -> Unit,
    snackbarHostState: BitwardenSnackbarHostState,
    onNavigateToAddFolderScreen: (selectedFolderId: String?) -> Unit = {},
    onNavigateToEditFolderScreen: (folderId: String) -> Unit = {},
    onNavigateToGenerator: () -> Unit = {},
    onCreateFolder: (String, String?) -> Unit = { _, _ -> },
    onDeleteFolder: (String) -> Unit = {},
) {
    var accountMenuVisible by rememberSaveable {
        mutableStateOf(false)
    }
    // Clave: la boveda se crea aqui mismo, con el nombre, y aparece al instante en el cajon.
    var showNewFolderDialog by rememberSaveable { mutableStateOf(false) }
    var newFolderName by rememberSaveable { mutableStateOf("") }
    var newFolderIconKey by rememberSaveable { mutableStateOf("folder") }
    val updateAccountMenuVisibility = { shouldShowMenu: Boolean ->
        accountMenuVisible = shouldShowMenu
        onDimBottomNavBarRequest(shouldShowMenu)
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(
        state = rememberTopAppBarState(),
        canScroll = { !accountMenuVisible },
    )

    // Clave: iconos propios elegidos en las fichas, para pintarlos tambien en la lista.
    val context = LocalContext.current
    val iconRepository = remember(context) {
        EntryPointAccessors
            .fromApplication(context.applicationContext, ClaveIconEntryPoint::class.java)
            .entryCustomIconRepository()
    }
    val customIcons by iconRepository.selections.collectAsState()

    // Clave: cajon lateral con las bovedas (carpetas) y filtro de la lista por boveda.
    var selectedFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val contentState = state.viewState as? VaultState.ViewState.Content
    val folders = contentState?.folderItems.orEmpty()
    val selectedFolderName: String? = folders
        .firstOrNull { it.id == selectedFolderId }
        ?.name
        ?.invoke()
    val totalItemCount: Int = contentState?.noFolderItems?.size ?: 0
    // Clave: boveda cuyo menu de tres puntos esta abierto.
    var menuFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    val menuFolderName: String? = folders
        .firstOrNull { it.id == menuFolderId }
        ?.name
        ?.invoke()
    menuFolderId?.let { folderId ->
        BitwardenSelectionDialog(
            title = menuFolderName ?: "",
            onDismissRequest = { menuFolderId = null },
            selectionItems = {
                BitwardenBasicDialogRow(
                    text = "Editar bóveda",
                    onClick = {
                        menuFolderId = null
                        onNavigateToEditFolderScreen(folderId)
                    },
                )
                BitwardenBasicDialogRow(
                    text = "Eliminar bóveda",
                    onClick = {
                        menuFolderId = null
                        onDeleteFolder(folderId)
                    },
                )
            },
        )
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text(text = "Nueva bóveda") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        label = { Text(text = "Nombre") },
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(height = 12.dp))
                    Text(
                        text = "Icono",
                        style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BitwardenTheme.colorScheme.text.secondary,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        items(ClaveBuiltInIcons.defaults.size) { index ->
                            val option = ClaveBuiltInIcons.defaults[index]
                            val selected = option.key == newFolderIconKey
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(size = 40.dp)
                                    .clip(shape = CircleShape)
                                    .background(
                                        color = if (selected) {
                                            BitwardenTheme.colorScheme.text.interaction
                                        } else {
                                            BitwardenTheme.colorScheme.background.secondary
                                        },
                                    )
                                    .clickable { newFolderIconKey = option.key },
                            ) {
                                Icon(
                                    painter = rememberVectorPainter(id = option.drawableRes),
                                    contentDescription = option.label,
                                    tint = if (selected) {
                                        BitwardenTheme.colorScheme.icon.reversed
                                    } else {
                                        BitwardenTheme.colorScheme.icon.primary
                                    },
                                    modifier = Modifier.size(size = 22.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newFolderName.trim()
                        showNewFolderDialog = false
                        newFolderName = ""
                        if (name.isNotEmpty()) onCreateFolder(name, newFolderIconKey)
                    },
                ) {
                    Text(text = "Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }

    VaultDialogs(
        dialogState = state.dialog,
        vaultHandlers = vaultHandlers,
        onNavigateToGenerator = onNavigateToGenerator,
    )
    ModalNavigationDrawer(
        drawerState = drawerState,
        // Clave: la cortina del cajon, negro al 60%, como la de su app (clave_scrim #99000000).
        scrimColor = Color(color = 0x99000000),
        drawerContent = {
            // Clave: el panel mide 300 dp, como el de su app (activity_vault_list.xml:200).
            ModalDrawerSheet(
                modifier = Modifier.width(width = 300.dp),
                // Clave: panel plano y con el mismo fondo que la app, como el cajon de Contrasenas.
                drawerShape = RectangleShape,
                drawerContainerColor = if (
                    BitwardenTheme.colorScheme.background.primary.luminance() < 0.5f
                ) {
                    Color(color = 0xFF13131D)
                } else {
                    Color(color = 0xFFFFFFFF)
                },
            ) {
                ClaveVaultDrawer(
                    folders = folders,
                    folderIcons = customIcons,
                    totalItemCount = totalItemCount,
                    selectedFolderId = selectedFolderId,
                    onSelectFolder = { folderId ->
                        selectedFolderId = folderId
                        drawerScope.launch { drawerState.close() }
                    },
                    onOpenFolderMenu = { folderId -> menuFolderId = folderId },
                    onAddFolder = {
                        showNewFolderDialog = true
                    },
                    onDeleteFolder = onDeleteFolder,
                    trashItemCount = state.viewState
                        .let { (it as? VaultState.ViewState.Content)?.trashItemsCount ?: 0 },
                    onTrashClick = {
                        drawerScope.launch { drawerState.close() }
                        vaultHandlers.trashClick()
                    },
                )
            }
        },
    ) {
        BitwardenScaffold(
            topBar = {
                BitwardenMediumTopAppBar(
                    title = selectedFolderName ?: "Todos los elementos", // HomeContent.kt:190-191 (equivalente AllVaults de Clave)
                    scrollBehavior = scrollBehavior,
                    navigationIcon = NavigationIcon(
                        navigationIcon = rememberVectorPainter(id = BitwardenDrawable.ic_clave_menu),
                        navigationIconContentDescription = "Bóvedas",
                        onNavigationIconClick = {
                            drawerScope.launch { drawerState.open() }
                        },
                    ),
                    dividerStyle = state
                        .vaultFilterDataWithFilter
                        ?.let { TopAppBarDividerStyle.STATIC } // HomeContent.kt:238-240
                        ?: TopAppBarDividerStyle.ON_SCROLL, // HomeContent.kt:240
                    actions = {
                        // Clave: se quito el boton "Crear" de la barra; para crear esta el "+" de abajo.
                        BitwardenOverflowActionItem( // HomeContent.kt:564-569 (ThreeDotsMenuButton adaptado a Clave)
                            menuItemDataList = persistentListOf(
                                OverflowMenuItemData(
                                    text = stringResource(id = BitwardenString.sync),
                                    onClick = vaultHandlers.syncAction,
                                ),
                                OverflowMenuItemData(
                                    text = stringResource(id = BitwardenString.lock),
                                    onClick = vaultHandlers.lockAction,
                                ),
                            ),
                        )
                    },
                )
            },
            snackbarHost = {
                AnimateNullableContentVisibility(
                    targetState = state.flightRecorderSnackBar,
                    label = "AnimateFlightRecorderSnackbar",
                ) { data ->
                    BitwardenSnackbar(
                        bitwardenSnackbarData = data,
                        onDismiss = vaultHandlers.dismissFlightRecorderSnackbar,
                        onActionClick = vaultHandlers.flightRecorderGoToSettingsClick,
                    )
                }
                if (state.flightRecorderSnackBar == null) {
                    BitwardenSnackbarHost(
                        bitwardenHostState = snackbarHostState,
                    )
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = false,
                    enter = scaleIn(),
                    exit = scaleOut(),
                ) {
                    BitwardenFloatingActionButton(
                        onClick = vaultHandlers.selectAddItemTypeClickAction,
                        painter = rememberVectorPainter(id = BitwardenDrawable.ic_plus_large),
                        contentDescription = stringResource(id = BitwardenString.add_item),
                        modifier = Modifier.testTag(tag = "AddItemButton"),
                    )
                }
            },
            overlay = {
                BitwardenAccountSwitcher(
                    isVisible = accountMenuVisible,
                    accountSummaries = state.accountSummaries,
                    onSwitchAccountClick = vaultHandlers.accountSwitchClickAction,
                    onLockAccountClick = vaultHandlers.accountLockClickAction,
                    onLogoutAccountClick = vaultHandlers.accountLogoutClickAction,
                    onAddAccountClick = vaultHandlers.addAccountClickAction,
                    onDismissRequest = { updateAccountMenuVisibility(false) },
                    topAppBarScrollBehavior = scrollBehavior,
                    modifier = Modifier.fillMaxSize(),
                )
            },
            pullToRefreshState = pullToRefreshState,
            modifier = Modifier
                .background(BitwardenTheme.colorScheme.background.primary) // HomeScreen.kt:897 (backgroundStrong equivalente)
                .statusBarsPadding() // HomeContent.kt:142
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .testTag(tag = ScreenTags.VAULT),
        ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            when (val viewState = state.viewState) {
                is VaultState.ViewState.Content -> VaultContent(
                    state = viewState,
                    actionCardState = state.actionCard,
                    collapsedSections = state.collapsedSections,
                    vaultHandlers = vaultHandlers,
                    modifier = Modifier.fillMaxSize(),
                    selectedFolderId = selectedFolderId,
                    customIcons = customIcons,
                )

                is VaultState.ViewState.Loading -> BitwardenLoadingContent(
                    modifier = Modifier.fillMaxSize(),
                )

                is VaultState.ViewState.NoItems -> {
                    AnimateNullableContentVisibility(
                        targetState = state.actionCard,
                        exit = actionCardExitAnimation(),
                        label = "VaultNoItemsActionCard",
                    ) { actionCard ->
                        VaultActionCard(
                            actionCardState = actionCard,
                            vaultHandlers = vaultHandlers,
                            modifier = Modifier
                                .fillMaxWidth()
                                .standardHorizontalMargin() // HomeEmptyContent.kt:77-101 equivalente
                                .padding(top = 12.dp), // DESVIACION: VaultScreen.kt:345 (Spacing.mediumSmall equivalente)
                        )
                    }
                    VaultNoItems(
                        vectorRes = BitwardenDrawable.ill_items,
                        headerText = stringResource(
                            id = BitwardenString.save_and_protect_your_data,
                        ),
                        message = stringResource(
                            BitwardenString.the_vault_protects_more_than_just_passwords,
                        ),
                        buttonText = stringResource(id = BitwardenString.add_login),
                        policyDisablesSend = false,
                        addItemClickAction = {
                            vaultHandlers.addItemClickAction(CreateVaultItemType.LOGIN)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                is VaultState.ViewState.Error -> BitwardenErrorContent(
                    message = viewState.message(),
                    buttonData = BitwardenButtonData(
                        label = BitwardenString.try_again.asText(),
                        onClick = vaultHandlers.tryAgainClick,
                    ),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun VaultDialogs(
    dialogState: VaultState.DialogState?,
    vaultHandlers: VaultHandlers,
    onNavigateToGenerator: () -> Unit,
) {
    when (dialogState) {
        is VaultState.DialogState.ArchiveRequiresPremium -> {
            PremiumRequiredDialog(
                message = stringResource(id = BitwardenString.archiving_items_is_a_premium_feature),
                isInAppUpgradeAvailable = dialogState.isInAppUpgradeAvailable,
                onUpgradeToPremiumClick = vaultHandlers.upgradeToPremiumClick,
                onDismissRequest = vaultHandlers.dialogDismiss,
            )
        }

        is VaultState.DialogState.Loading -> {
            BitwardenLoadingDialog(text = dialogState.message())
        }

        is VaultState.DialogState.Syncing -> BitwardenLoadingDialog(
            text = stringResource(id = BitwardenString.syncing),
        )

        is VaultState.DialogState.Error -> BitwardenBasicDialog(
            title = dialogState.title(),
            message = dialogState.message(),
            throwable = dialogState.error,
            onDismissRequest = vaultHandlers.dialogDismiss,
        )

        is VaultState.DialogState.SelectVaultAddItemType -> ClaveCreateItemSheet(
            onOptionSelected = { choice ->
                when (choice) {
                    is ClaveCreateChoice.Item -> vaultHandlers.addItemClickAction(choice.type)
                    ClaveCreateChoice.GeneratorPassword,
                    ClaveCreateChoice.GeneratorAlias,
                    -> {
                        vaultHandlers.dialogDismiss()
                        onNavigateToGenerator()
                    }
                }
            },
            onDismissRequest = vaultHandlers.dialogDismiss,
            excludedOptions = dialogState.excludedOptions,
        )

        is VaultState.DialogState.CipherDecryptionError -> {
            BitwardenTwoButtonDialog(
                title = dialogState.title(),
                message = dialogState.message(),
                confirmButtonText = stringResource(BitwardenString.copy_error_report),
                dismissButtonText = stringResource(BitwardenString.close),
                onConfirmClick = {
                    vaultHandlers.onShareCipherDecryptionErrorClick(dialogState.selectedCipherId)
                },
                onDismissClick = vaultHandlers.dialogDismiss,
                onDismissRequest = vaultHandlers.dialogDismiss,
            )
        }

        is VaultState.DialogState.ThirdPartyBrowserAutofill -> {
            BitwardenTwoButtonDialog(
                title = stringResource(
                    id = BitwardenString.enable_browser_autofill_to_keep_filling_passwords,
                ),
                message = stringResource(
                    id = BitwardenString.your_browser_recently_updated_how_autofill_works_singular,
                ),
                confirmButtonText = stringResource(id = BitwardenString.go_to_settings),
                dismissButtonText = stringResource(id = BitwardenString.not_now),
                onConfirmClick = vaultHandlers.onEnabledThirdPartyAutofillClick,
                onDismissClick = vaultHandlers.onDismissThirdPartyAutofillDialogClick,
                onDismissRequest = vaultHandlers.onDismissThirdPartyAutofillDialogClick,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            )
        }

        is VaultState.DialogState.VaultLoadCipherDecryptionError -> {
            BitwardenTwoButtonDialog(
                title = dialogState.title(),
                message = pluralStringResource(
                    id = BitwardenPlurals
                        .bitwarden_could_not_decrypt_x_vault_item_copy_and_share_description_long,
                    count = dialogState.cipherCount,
                    dialogState.cipherCount,
                ),
                confirmButtonText = stringResource(BitwardenString.copy_error_report),
                dismissButtonText = stringResource(BitwardenString.close),
                onConfirmClick = {
                    vaultHandlers.onShareAllCipherDecryptionErrorsClick()
                },
                onDismissClick = vaultHandlers.dialogDismiss,
                onDismissRequest = vaultHandlers.dialogDismiss,
            )
        }

        is VaultState.DialogState.VaultLoadKdfUpdateRequired -> {
            BitwardenMasterPasswordDialog(
                title = dialogState.title(),
                message = dialogState.message(),
                dismissButtonText = stringResource(BitwardenString.later),
                onConfirmClick = {
                    vaultHandlers.onKdfUpdatePasswordRepromptSubmit(it)
                },
                onDismissRequest = vaultHandlers.dialogDismiss,
            )
        }

        is VaultState.DialogState.SyncError -> {
            BitwardenTwoButtonDialog(
                title = dialogState.title(),
                message = dialogState.message(),
                confirmButtonText = stringResource(id = BitwardenString.try_again),
                dismissButtonText = stringResource(id = BitwardenString.not_now),
                onConfirmClick = vaultHandlers.tryAgainClick,
                onDismissClick = vaultHandlers.dialogDismiss,
                onDismissRequest = vaultHandlers.dialogDismiss,
            )
        }

        null -> Unit
    }
}


/**
 * Clave: cajon lateral con las bovedas (carpetas) y una fila "Todos los elementos" para volver.
 */
@Composable
private fun ClaveVaultDrawer(
    folders: List<VaultState.ViewState.FolderItem>,
    folderIcons: Map<String, EntryIconSelection>,
    totalItemCount: Int,
    selectedFolderId: String?,
    onSelectFolder: (String?) -> Unit,
    onOpenFolderMenu: (String) -> Unit,
    onAddFolder: () -> Unit,
    onDeleteFolder: (String) -> Unit,
    trashItemCount: Int,
    onTrashClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
    ) {
        Text(
            text = "Bóvedas",
            style = BitwardenTheme.typography.titleMedium.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            ),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        ClaveVaultDrawerRow(
            label = "Todos los elementos",
            itemCount = totalItemCount,
            isSelected = selectedFolderId == null,
            onClick = { onSelectFolder(null) },
            iconRes = BitwardenDrawable.ic_vault,
        )
        folders.forEach { folder ->
            ClaveVaultDrawerRow(
                label = folder.name(),
                itemCount = folder.itemCount,
                isSelected = selectedFolderId == folder.id,
                onClick = { folder.id?.let { onSelectFolder(it) } },
                onEditClick = folder.id?.let { folderId -> { onOpenFolderMenu(folderId) } },
                iconRes = folder.id
                    ?.let { id -> folderIcons[id] }
                    ?.let { selection ->
                        (selection as? EntryIconSelection.BuiltIn)
                            ?.let { ClaveBuiltInIcons.drawableForKey(it.key) }
                    }
                    ?: BitwardenDrawable.ic_folder,
            )
        }
        ClaveVaultDrawerRow(
            label = "Papelera",
            itemCount = trashItemCount,
            isSelected = false,
            onClick = onTrashClick,
            iconRes = BitwardenDrawable.ic_trash,
        )
        ClaveVaultDrawerRow(
            label = "Nueva bóveda",
            itemCount = null,
            isSelected = false,
            onClick = onAddFolder,
            showPlus = true,
        )
    }
}

@Composable
private fun ClaveVaultDrawerRow(
    label: String,
    itemCount: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    showPlus: Boolean = false,
    iconRes: Int? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        iconRes?.let { icon ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(size = 40.dp)
                    .background(
                        color = BitwardenTheme.colorScheme.background.secondary,
                        shape = CircleShape,
                    ),
            ) {
                Icon(
                    painter = rememberVectorPainter(id = icon),
                    contentDescription = null,
                    tint = if (isSelected) {
                        BitwardenTheme.colorScheme.text.interaction
                    } else {
                        BitwardenTheme.colorScheme.icon.primary
                    },
                    modifier = Modifier.size(size = 26.dp),
                )
            }
        }
        Text(
            text = label,
            style = BitwardenTheme.typography.bodyLarge.copy(fontSize = 17.sp),
            color = if (isSelected) {
                BitwardenTheme.colorScheme.text.interaction
            } else {
                BitwardenTheme.colorScheme.text.primary
            },
        )
        Spacer(modifier = Modifier.width(width = 8.dp))
        itemCount?.let { count ->
            Text(
                text = count.toString(),
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = BitwardenTheme.colorScheme.text.secondary,
            )
        }
        if (showPlus) {
            Icon(
                painter = rememberVectorPainter(id = BitwardenDrawable.ic_plus_small),
                contentDescription = null,
                tint = BitwardenTheme.colorScheme.text.secondary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        onEditClick?.let { edit ->
            Icon(
                painter = rememberVectorPainter(id = BitwardenDrawable.ic_ellipsis_horizontal),
                contentDescription = "Opciones de la bóveda",
                tint = BitwardenTheme.colorScheme.text.secondary,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clickable(onClick = edit),
            )
        }
    }
}

/**
 * Clave: punto de entrada para el repositorio de iconos propios.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
private interface ClaveIconEntryPoint {
    fun entryCustomIconRepository(): EntryCustomIconRepository
}
