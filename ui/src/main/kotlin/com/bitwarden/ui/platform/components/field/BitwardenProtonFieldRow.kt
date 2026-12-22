package com.bitwarden.ui.platform.components.field

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.base.util.cardStyle
import com.bitwarden.ui.platform.base.util.nullableTestTag
import com.bitwarden.ui.platform.components.icon.BitwardenIcon
import com.bitwarden.ui.platform.components.icon.model.IconData
import com.bitwarden.ui.platform.components.model.CardStyle
import com.bitwarden.ui.platform.components.row.BitwardenRowOfActions
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Fila de solo lectura estilo Proton Pass para la ficha del elemento (etiqueta, valor y acciones).
 * No modifica ni reemplaza BitwardenTextField.
 */
@Composable
fun BitwardenProtonFieldRow(
    label: String,
    value: String,
    cardStyle: CardStyle?,
    modifier: Modifier = Modifier,
    leadingIconData: IconData? = null,
    showLeadingIcon: Boolean = true,
    iconTint: Color = BitwardenTheme.colorScheme.icon.primary, // DESVIACION: Bitwarden no expone PassItemColors.norm en este modulo.
    isSelectable: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    onClick: (() -> Unit)? = null,
    valueTestTag: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically, // PassItemDetailFieldRow.kt:82
        horizontalArrangement = Arrangement.spacedBy(8.dp), // PassItemDetailFieldRow.kt:83; PassDimens.kt:52
        modifier = modifier
            .fillMaxWidth() // PassItemDetailFieldRow.kt:75
            .cardStyle(
                cardStyle = cardStyle,
                paddingTop = 0.dp,
                paddingBottom = 0.dp,
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick) // PassItemDetailFieldRow.kt:77-80
                } else {
                    Modifier
                },
            )
            .padding(start = 16.dp, top = 14.dp, end = 12.dp, bottom = 14.dp), // Clave: VaultEntryActivity.kt:321
    ) {
        if (showLeadingIcon && leadingIconData != null) {
            BitwardenIcon(
                iconData = leadingIconData,
                tint = iconTint, // PassItemDetailFieldRow.kt:89
                modifier = Modifier.size(24.dp), // androidx Icon.kt:191; PassItemDetailFieldRow.kt:86-90
            )
        }

        Column(
            modifier = Modifier.weight(1f), // PassItemDetailFieldRow.kt:93-95
        ) {
            Text(
                text = label,
                fontSize = 13.sp, // Clave: VaultEntryActivity.kt:345
                fontWeight = FontWeight.W400, // SectionTitle.kt:38
                color = BitwardenTheme.colorScheme.text.secondary, // SectionTitle.kt:33, 40 (textWeak equivalente)
                modifier = Modifier.padding(start = 8.dp), // PassItemDetailFieldRow.kt:99; PassDimens.kt:52
            )

            Spacer(modifier = Modifier.height(4.dp)) // PassItemDetailFieldRow.kt:103; PassDimens.kt:51

            if (isSelectable) {
                SelectionContainer { // PassItemDetailFieldRow.kt:105-117
                    Text(
                        text = value,
                        style = BitwardenTheme.typography.bodyLarge.copy(fontSize = 17.sp), // Clave: VaultEntryActivity.kt:352
                        color = BitwardenTheme.colorScheme.text.primary, // SectionSubtitle.kt:43-47
                        maxLines = maxLines,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 8.dp) // PassItemDetailFieldRow.kt:108
                            .nullableTestTag(tag = valueTestTag),
                    )
                }
            } else {
                Text(
                    text = value,
                    style = BitwardenTheme.typography.bodyLarge.copy(fontSize = 17.sp), // Clave: VaultEntryActivity.kt:352
                    color = BitwardenTheme.colorScheme.text.primary, // SectionSubtitle.kt:43-47
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = 8.dp) // PassItemDetailFieldRow.kt:120
                        .nullableTestTag(tag = valueTestTag),
                )
            }

            supportingContent?.invoke() // PassItemDetailFieldRow.kt:126
        }

        actions?.let {
            BitwardenRowOfActions(
                actions = it, // PassItemDetailFieldRow.kt:129
            )
        }
    }
}

