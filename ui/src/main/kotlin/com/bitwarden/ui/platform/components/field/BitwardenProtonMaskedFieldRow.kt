package com.bitwarden.ui.platform.components.field

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.bitwarden.ui.platform.components.button.BitwardenStandardIconButton
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Fila de solo lectura con valor oculto y control de revelar estilo PassItemDetailMaskedFieldRow.
 * No modifica ni reemplaza BitwardenPasswordField.
 */
@Composable
fun BitwardenProtonMaskedFieldRow(
    label: String,
    maskedValue: String,
    unmaskedValue: String,
    cardStyle: CardStyle?,
    modifier: Modifier = Modifier,
    leadingIconData: IconData? = null,
    showLeadingIcon: Boolean = true,
    iconTint: Color = BitwardenTheme.colorScheme.icon.primary, // DESVIACION: Bitwarden no expone PassItemColors.norm en este modulo.
    isSelectable: Boolean = false,
    isToggleable: Boolean = true,
    initialMasked: Boolean = true,
    onVisibilityToggle: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    valueTestTag: String? = null,
    showToggleTestTag: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
) {
    var isMasked by remember { mutableStateOf(initialMasked) } // PassItemDetailMaskedFieldRow.kt:47

    BitwardenProtonFieldRow(
        label = label,
        value = if (isMasked) maskedValue else unmaskedValue, // PassItemDetailMaskedFieldRow.kt:54-60
        cardStyle = cardStyle,
        modifier = modifier,
        leadingIconData = leadingIconData,
        showLeadingIcon = showLeadingIcon,
        iconTint = iconTint, // PassItemDetailMaskedFieldRow.kt:61
        isSelectable = isSelectable,
        onClick = onClick,
        valueTestTag = valueTestTag,
        supportingContent = supportingContent,
        actions = {
            actions?.invoke(this) // PassItemDetailMaskedFieldRow.kt:65-68
            if (isToggleable) {
                BitwardenStandardIconButton(
                    vectorIconRes = if (!isMasked) {
                        BitwardenDrawable.ic_eye_slash
                    } else {
                        BitwardenDrawable.ic_eye
                    },
                    contentDescription = stringResource(
                        id = if (!isMasked) {
                            BitwardenString.hide
                        } else {
                            BitwardenString.show
                        },
                    ),
                    onClick = {
                        val nextMasked = !isMasked
                        isMasked = nextMasked
                        onVisibilityToggle?.invoke(!nextMasked)
                    }, // PassItemDetailMaskedFieldRow.kt:69-74
                )
            }
        },
    )
}

