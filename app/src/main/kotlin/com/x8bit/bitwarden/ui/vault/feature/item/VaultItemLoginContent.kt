package com.x8bit.bitwarden.ui.vault.feature.item

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.base.util.toListItemCardStyle
import com.bitwarden.ui.platform.components.button.BitwardenStandardIconButton
import com.bitwarden.ui.platform.components.button.model.BitwardenHelpButtonData
import com.bitwarden.ui.platform.components.field.BitwardenHiddenPasswordField
import com.bitwarden.ui.platform.components.field.BitwardenProtonFieldRow
import com.bitwarden.ui.platform.components.field.BitwardenProtonMaskedFieldRow
import com.bitwarden.ui.platform.components.header.BitwardenListHeaderText
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.indicator.BitwardenCircularCountdownIndicator
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.text.BitwardenClickableText
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.ui.platform.components.footer.DesktopAppsFooter
import com.x8bit.bitwarden.ui.vault.feature.item.component.itemHeader
import com.x8bit.bitwarden.ui.vault.feature.item.component.vaultItemAttachments
import com.x8bit.bitwarden.ui.vault.feature.item.component.vaultItemCustomFields
import com.x8bit.bitwarden.ui.vault.feature.item.component.vaultItemHistory
import com.x8bit.bitwarden.ui.vault.feature.item.component.vaultItemNotes
import com.x8bit.bitwarden.ui.vault.feature.item.handlers.VaultCommonItemTypeHandlers
import com.x8bit.bitwarden.ui.vault.feature.item.handlers.VaultLoginItemTypeHandlers
import com.x8bit.bitwarden.ui.vault.feature.item.icon.EntryIconSelection
import com.x8bit.bitwarden.ui.vault.feature.item.model.TotpCodeItemData
import com.x8bit.bitwarden.ui.vault.feature.util.DESKTOP_APP_AUTOFILL_HELP_URL
import kotlinx.collections.immutable.ImmutableList

private const val AUTH_CODE_SPACING_INTERVAL = 3

/**
 * The top level content UI state for the [VaultItemScreen] when viewing a Login cipher.
 */
@Suppress("LongMethod")
@Composable
fun VaultItemLoginContent(
    commonState: VaultItemState.ViewState.Content.Common,
    loginItemState: VaultItemState.ViewState.Content.ItemType.Login,
    vaultCommonItemTypeHandlers: VaultCommonItemTypeHandlers,
    vaultLoginItemTypeHandlers: VaultLoginItemTypeHandlers,
    customIconOverride: EntryIconSelection? = null,
    onIconClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var isExpanded by rememberSaveable { mutableStateOf(value = false) }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
    ) {
        item {
            Spacer(Modifier.height(height = 12.dp))
        }
        itemHeader(
            value = commonState.name,
            isFavorite = commonState.favorite,
            isArchived = commonState.archived,
            iconData = commonState.iconData,
            relatedLocations = commonState.relatedLocations,
            iconTestTag = "LoginItemNameIcon",
            textFieldTestTag = "LoginItemNameEntry",
            isExpanded = isExpanded,
            onExpandClick = { isExpanded = !isExpanded },
            applyIconBackground = commonState.iconData is IconData.Local,
            customIconOverride = customIconOverride,
            onIconClick = onIconClick,
        )
        if (loginItemState.hasLoginCredentials) {
            item(key = "loginCredentialsHeader") {
                Spacer(modifier = Modifier.height(height = 16.dp))
                BitwardenListHeaderText(
                    label = stringResource(id = BitwardenString.login_credentials),
                    modifier = Modifier
                        .fillMaxWidth()
                        .standardHorizontalMargin()
                        .padding(horizontal = 16.dp)
                        .animateItem(),
                )
                Spacer(modifier = Modifier.height(height = 8.dp))
            }
        }

        loginItemState.username?.let { username ->
            item(key = "username") {
                UsernameField(
                    username = username,
                    onCopyUsernameClick = vaultLoginItemTypeHandlers.onCopyUsernameClick,
                    cardStyle = loginItemState
                        .passwordData
                        ?.let { CardStyle.Top(dividerPadding = 0.dp) }
                        ?: CardStyle.Full,
                    modifier = Modifier
                        .standardHorizontalMargin()
                        .fillMaxWidth()
                        .animateItem(),
                )
            }
        }

        loginItemState.passwordData?.let { passwordData ->
            item(key = "passwordData") {
                PasswordField(
                    passwordData = passwordData,
                    onShowPasswordClick = vaultLoginItemTypeHandlers.onShowPasswordClick,
                    onCheckForBreachClick = vaultLoginItemTypeHandlers.onCheckForBreachClick,
                    onCopyPasswordClick = vaultLoginItemTypeHandlers.onCopyPasswordClick,
                    cardStyle = loginItemState
                        .username
                        ?.let { CardStyle.Bottom }
                        ?: CardStyle.Full,
                    modifier = Modifier
                        .standardHorizontalMargin()
                        .fillMaxWidth()
                        .animateItem(),
                )
            }
        }

        loginItemState.fido2CredentialCreationDateText?.let { creationDate ->
            item(key = "creationDate") {
                Spacer(modifier = Modifier.height(8.dp))
                Fido2CredentialField(
                    creationDate = creationDate(),
                    modifier = Modifier
                        .standardHorizontalMargin()
                        .fillMaxWidth()
                        .animateItem(),
                )
            }
        }

        loginItemState.totpCodeItemData?.let { totpCodeItemData ->
            item(key = "totpCode") {
                Spacer(modifier = Modifier.height(8.dp))
                TotpField(
                    totpCodeItemData = totpCodeItemData,
                    enabled = loginItemState.canViewTotpCode,
                    onCopyTotpClick = vaultLoginItemTypeHandlers.onCopyTotpCodeClick,
                    onAuthenticatorHelpToolTipClick = vaultLoginItemTypeHandlers
                        .onAuthenticatorHelpToolTipClick,
                    onPremiumRequiredClick = vaultCommonItemTypeHandlers.onPremiumRequiredClick,
                    modifier = Modifier
                        .standardHorizontalMargin()
                        .fillMaxWidth()
                        .animateItem(),
                )
            }
        }

        urisSection(
            uris = loginItemState.uris,
            vaultLoginItemTypeHandlers = vaultLoginItemTypeHandlers,
        )

        vaultItemNotes(
            notes = commonState.notes,
            vaultCommonItemTypeHandlers = vaultCommonItemTypeHandlers,
        )

        vaultItemCustomFields(
            customFields = commonState.customFields,
            vaultCommonItemTypeHandlers = vaultCommonItemTypeHandlers,
        )

        vaultItemAttachments(
            isInAppUpgradeAvailable = commonState.isInAppUpgradeAvailable,
            attachments = commonState.attachments,
            vaultCommonItemTypeHandlers = vaultCommonItemTypeHandlers,
        )

        vaultItemHistory(
            commonState = commonState,
            vaultCommonItemTypeHandlers = vaultCommonItemTypeHandlers,
            loginPasswordRevisionDate = loginItemState.passwordRevisionDate,
        )

        item {
            Spacer(modifier = Modifier.height(88.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun Fido2CredentialField(
    creationDate: String,
    modifier: Modifier = Modifier,
) {
    BitwardenProtonFieldRow(
        label = stringResource(id = BitwardenString.passkey),
        value = creationDate,
        cardStyle = CardStyle.Full,
        modifier = modifier,
    )
}

@Composable
private fun PasswordField(
    passwordData: VaultItemState.ViewState.Content.ItemType.Login.PasswordData,
    onShowPasswordClick: (Boolean) -> Unit,
    onCheckForBreachClick: () -> Unit,
    onCopyPasswordClick: () -> Unit,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
) {
    if (passwordData.canViewPassword) {
        BitwardenProtonMaskedFieldRow(
            label = stringResource(id = BitwardenString.password),
            maskedValue = "•".repeat(passwordData.password.length.coerceAtLeast(8)),
            unmaskedValue = passwordData.password,
            initialMasked = !passwordData.isVisible,
            onVisibilityToggle = onShowPasswordClick,
            cardStyle = cardStyle,
            valueTestTag = "LoginPasswordEntry",
            showToggleTestTag = "LoginViewPasswordButton",
            actions = {
                BitwardenStandardIconButton(
                    vectorIconRes = BitwardenDrawable.ic_copy,
                    contentDescription = stringResource(id = BitwardenString.copy_password),
                    onClick = onCopyPasswordClick,
                    modifier = Modifier.testTag(tag = "LoginCopyPasswordButton"),
                )
            },
            supportingContent = {
                BitwardenClickableText(
                    label = stringResource(id = BitwardenString.check_password_for_data_breaches),
                    style = BitwardenTheme.typography.labelMedium,
                    onClick = onCheckForBreachClick,
                    innerPadding = PaddingValues(all = 16.dp),
                    shape = BitwardenTheme.shapes.contentBottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag = "LoginCheckPasswordButton"),
                )
            },
            modifier = modifier,
        )
    } else {
        BitwardenHiddenPasswordField(
            label = stringResource(id = BitwardenString.password),
            value = passwordData.password,
            passwordFieldTestTag = "LoginPasswordEntry",
            cardStyle = cardStyle,
            modifier = modifier,
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun TotpField(
    totpCodeItemData: TotpCodeItemData,
    enabled: Boolean,
    onCopyTotpClick: () -> Unit,
    onAuthenticatorHelpToolTipClick: () -> Unit,
    onPremiumRequiredClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (enabled) {
        BitwardenProtonFieldRow(
            label = stringResource(id = BitwardenString.authenticator_key),
            value = totpCodeItemData.verificationCode
                .chunked(AUTH_CODE_SPACING_INTERVAL)
                .joinToString(" "),
            cardStyle = CardStyle.Full,
            valueTestTag = "LoginTotpEntry",
            actions = {
                BitwardenStandardIconButton(
                    vectorIconRes = BitwardenDrawable.ic_question_circle,
                    contentDescription = stringResource(id = BitwardenString.authenticator_key_help),
                    onClick = onAuthenticatorHelpToolTipClick,
                )
                BitwardenCircularCountdownIndicator(
                    timeLeftSeconds = totpCodeItemData.timeLeftSeconds,
                    periodSeconds = totpCodeItemData.periodSeconds,
                )
                BitwardenStandardIconButton(
                    vectorIconRes = BitwardenDrawable.ic_copy,
                    contentDescription = stringResource(id = BitwardenString.copy_totp),
                    onClick = onCopyTotpClick,
                    modifier = Modifier.testTag(tag = "LoginCopyTotpButton"),
                )
            },
            modifier = modifier,
        )
    } else {
        BitwardenProtonFieldRow(
            label = stringResource(id = BitwardenString.authenticator_key),
            value = "",
            cardStyle = CardStyle.Full,
            actions = {
                BitwardenStandardIconButton(
                    vectorIconRes = BitwardenDrawable.ic_question_circle,
                    contentDescription = stringResource(id = BitwardenString.authenticator_key_help),
                    onClick = onAuthenticatorHelpToolTipClick,
                )
            },
            supportingContent = {
                BitwardenClickableText(
                    label = stringResource(id = BitwardenString.premium_subscription_required),
                    onClick = onPremiumRequiredClick,
                    style = BitwardenTheme.typography.labelMedium,
                    innerPadding = PaddingValues(all = 16.dp),
                    shape = BitwardenTheme.shapes.contentBottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag = "TotpPremiumRequiredButton"),
                )
            },
            modifier = modifier,
        )
    }
}

private fun LazyListScope.urisSection(
    uris: ImmutableList<VaultItemState.ViewState.Content.ItemType.Login.UriData>,
    vaultLoginItemTypeHandlers: VaultLoginItemTypeHandlers,
) {
    uris.takeUnless { it.isEmpty() }?.let { uris ->
        item(key = "urisHeader") {
            Spacer(modifier = Modifier.height(height = 16.dp))
            BitwardenListHeaderText(
                label = stringResource(id = BitwardenString.autofill_options),
                modifier = Modifier
                    .fillMaxWidth()
                    .standardHorizontalMargin()
                    .padding(horizontal = 16.dp)
                    .animateItem(),
            )
            Spacer(modifier = Modifier.height(height = 8.dp))
        }

        itemsIndexed(
            items = uris,
            key = { index, _ -> "uri_$index" },
        ) { index, uriData ->
            UriField(
                uriData = uriData,
                onCopyUriClick = vaultLoginItemTypeHandlers.onCopyUriClick,
                onLaunchUriClick = vaultLoginItemTypeHandlers.onLaunchUriClick,
                cardStyle = uris.toListItemCardStyle(index = index, dividerPadding = 0.dp),
                modifier = Modifier
                    .standardHorizontalMargin()
                    .fillMaxWidth()
                    .animateItem(),
            )
        }

        if (uris.any { it is VaultItemState.ViewState.Content.ItemType.Login.UriData.DesktopApp }) {
            item(key = "desktop_apps_footer") {
                Spacer(modifier = Modifier.height(height = 12.dp))
                DesktopAppsFooter(
                    onLearnMoreClick = {
                        vaultLoginItemTypeHandlers.onLaunchUriClick(DESKTOP_APP_AUTOFILL_HELP_URL)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .standardHorizontalMargin()
                        .padding(horizontal = 12.dp)
                        .animateItem()
                        .testTag(tag = "DesktopAppsFooter"),
                )
            }
        }
    }
}

@Composable
private fun UriField(
    uriData: VaultItemState.ViewState.Content.ItemType.Login.UriData,
    onCopyUriClick: (String) -> Unit,
    onLaunchUriClick: (String) -> Unit,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
) {
    when (uriData) {
        is VaultItemState.ViewState.Content.ItemType.Login.UriData.Website -> {
            BitwardenProtonFieldRow(
                label = stringResource(id = BitwardenString.website_uri),
                value = uriData.uri,
                isSelectable = true,
                cardStyle = cardStyle,
                valueTestTag = "LoginUriEntry",
                actions = {
                    if (uriData.isLaunchable) {
                        BitwardenStandardIconButton(
                            vectorIconRes = BitwardenDrawable.ic_external_link,
                            contentDescription = stringResource(
                                id = BitwardenString.external_link_format,
                                formatArgs = arrayOf(stringResource(id = BitwardenString.launch)),
                            ),
                            onClick = { onLaunchUriClick(uriData.uri) },
                            modifier = Modifier.testTag(tag = "LoginLaunchUriButton"),
                        )
                    }
                    if (uriData.isCopyable) {
                        BitwardenStandardIconButton(
                            vectorIconRes = BitwardenDrawable.ic_copy,
                            contentDescription = stringResource(id = BitwardenString.copy),
                            onClick = { onCopyUriClick(uriData.uri) },
                            modifier = Modifier.testTag(tag = "LoginCopyUriButton"),
                        )
                    }
                },
                modifier = modifier,
            )
        }

        is VaultItemState.ViewState.Content.ItemType.Login.UriData.DesktopApp -> {
            BitwardenProtonFieldRow(
                label = stringResource(id = BitwardenString.desktop_app),
                value = uriData.appName(),
                cardStyle = cardStyle,
                valueTestTag = "LoginDesktopAppEntry",
                supportingContent = uriData.takeUnless { it.isValid }?.let {
                    {
                        Text(
                            text = stringResource(id = BitwardenString.this_pairing_cant_be_read),
                            style = BitwardenTheme.typography.bodySmall,
                            color = BitwardenTheme.colorScheme.text.secondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, top = 4.dp),
                        )
                    }
                },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun UsernameField(
    username: String,
    onCopyUsernameClick: () -> Unit,
    cardStyle: CardStyle,
    modifier: Modifier = Modifier,
) {
    BitwardenProtonFieldRow(
        label = stringResource(id = BitwardenString.username),
        value = username,
        cardStyle = cardStyle,
        valueTestTag = "LoginUsernameEntry",
        actions = {
            BitwardenStandardIconButton(
                vectorIconRes = BitwardenDrawable.ic_copy,
                contentDescription = stringResource(id = BitwardenString.copy_username),
                onClick = onCopyUsernameClick,
                modifier = Modifier.testTag(tag = "LoginCopyUsernameButton"),
            )
        },
        modifier = modifier,
    )
}

