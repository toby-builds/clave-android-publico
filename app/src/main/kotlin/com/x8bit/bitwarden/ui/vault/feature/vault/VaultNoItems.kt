package com.x8bit.bitwarden.ui.vault.feature.vault

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.base.util.standardHorizontalMargin
import com.bitwarden.ui.platform.components.button.BitwardenFilledButton
import com.bitwarden.ui.platform.components.card.BitwardenInfoCalloutCard
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * No items view for the [VaultScreen], aligned with EmptyList.kt of Proton Pass.
 */
@Composable
fun VaultNoItems(
    addItemClickAction: () -> Unit,
    policyDisablesSend: Boolean,
    message: String,
    buttonText: String,
    modifier: Modifier = Modifier,
    @DrawableRes vectorRes: Int? = null,
    headerText: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize() // EmptyList.kt:56
            .verticalScroll(rememberScrollState())
            .padding(16.dp), // EmptyList.kt:57
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically), // EmptyList.kt:58
        horizontalAlignment = Alignment.CenterHorizontally, // EmptyList.kt:59
    ) {
        if (policyDisablesSend) {
            BitwardenInfoCalloutCard(
                text = stringResource(id = BitwardenString.send_disabled_warning),
                modifier = Modifier
                    .standardHorizontalMargin()
                    .fillMaxWidth(),
            )
        }

        vectorRes?.let {
            Image(
                painter = rememberVectorPainter(id = it), // EmptyList.kt:61-64
                contentDescription = null,
                modifier = Modifier
                    .standardHorizontalMargin()
                    .size(100.dp), // DESVIACION: VaultNoItems.kt:65 (tamano de ilustracion en Clave)
            )

            Spacer(modifier = Modifier.height(16.dp)) // EmptyList.kt:65
        }
        headerText?.let {
            Text(
                textAlign = TextAlign.Center, // EmptyList.kt:70
                text = it,
                style = BitwardenTheme.typography.titleMedium, // EmptyList.kt:69 (headlineNorm equivalente)
                color = BitwardenTheme.colorScheme.text.primary, // EmptyList.kt:69
                modifier = Modifier
                    .fillMaxWidth()
                    .standardHorizontalMargin(),
            )
        }
        Text(
            textAlign = TextAlign.Center, // EmptyList.kt:76
            text = message,
            style = BitwardenTheme.typography.bodyMedium, // EmptyList.kt:75 (defaultWeak equivalente)
            color = BitwardenTheme.colorScheme.text.secondary, // EmptyList.kt:75 (textWeak equivalente)
            modifier = Modifier
                .fillMaxWidth()
                .standardHorizontalMargin(),
        )

        Spacer(modifier = Modifier.height(8.dp)) // EmptyList.kt:78

        BitwardenFilledButton(
            icon = rememberVectorPainter(BitwardenDrawable.ic_plus_small), // DESVIACION: VaultNoItems.kt:95
            modifier = Modifier.standardHorizontalMargin(),
            onClick = addItemClickAction,
            label = buttonText,
        )

        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

@Preview(name = "Light theme")
@Preview(name = "Dark theme", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VaultNoItems_preview() {
    BitwardenTheme {
        Column(
            modifier = Modifier.background(BitwardenTheme.colorScheme.background.primary),
        ) {
            VaultNoItems(
                vectorRes = BitwardenDrawable.ill_items,
                headerText = stringResource(id = BitwardenString.save_and_protect_your_data),
                message = stringResource(
                    BitwardenString.the_vault_protects_more_than_just_passwords,
                ),
                buttonText = stringResource(id = BitwardenString.add_login),
                addItemClickAction = {},
                policyDisablesSend = false,
            )
        }
    }
}

@Preview(name = "Light theme")
@Preview(name = "Dark theme", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VaultNoItemsPolicyDisabled_preview() {
    BitwardenTheme {
        Column(
            modifier = Modifier.background(BitwardenTheme.colorScheme.background.primary),
        ) {
            VaultNoItems(
                message = stringResource(
                    BitwardenString.the_vault_protects_more_than_just_passwords,
                ),
                buttonText = stringResource(id = BitwardenString.add_login),
                addItemClickAction = {},
                policyDisablesSend = true,
            )
        }
    }
}

