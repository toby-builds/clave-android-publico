package com.x8bit.bitwarden.ui.vault.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitwarden.ui.platform.theme.BitwardenTheme

/**
 * Clave: la parte de alias de la hoja del "+". Muestra el selector de servicio (SimpleLogin / DuckDuckGo),
 * gestiona sus claves cifradas y permite crear alias.
 */
@Composable
fun ClaveAliasPanel(
    state: ClaveAliasState,
    onBack: () -> Unit,
    onServiceSelected: (AliasService) -> Unit,
    onApiCodeChange: (String) -> Unit,
    onSaveApiCode: () -> Unit,
    onRefreshAliases: () -> Unit,
    onPrefixChange: (String) -> Unit,
    onSuffixSelected: (Int) -> Unit,
    onCreateAlias: () -> Unit,
    onCopyAlias: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        ) {
            TextButton(onClick = onBack) {
                Text(text = "Volver")
            }
            Spacer(modifier = Modifier.width(width = 8.dp))
            Text(
                text = "Alias",
                style = BitwardenTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = BitwardenTheme.colorScheme.text.primary,
            )
        }

        // Selector de Servicio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AliasService.entries.forEach { service ->
                val selected = state.service == service
                if (selected) {
                    Button(
                        onClick = { onServiceSelected(service) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = service.displayName)
                    }
                } else {
                    OutlinedButton(
                        onClick = { onServiceSelected(service) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = service.displayName)
                    }
                }
            }
        }

        if (!state.hasApiCode) {
            val description = when (state.service) {
                AliasService.SIMPLE_LOGIN ->
                    "Para contar y crear alias hace falta la clave de API de SimpleLogin. " +
                        "Se saca en app.simplelogin.io, en Ajustes, y se pega aquí una sola vez. " +
                        "Se guarda cifrada en este móvil."

                AliasService.DUCK_DUCKGO ->
                    "Para generar alias privados con DuckDuckGo se necesita la clave de API (Bearer Token). " +
                        "Se obtiene en la configuración de DuckDuckGo Email Protection y se pega aquí una sola vez. " +
                        "Se guarda cifrada en este móvil."
            }
            Text(
                text = description,
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = BitwardenTheme.colorScheme.text.secondary,
            )
            Spacer(modifier = Modifier.height(height = 12.dp))
            OutlinedTextField(
                value = state.apiCodeField,
                onValueChange = onApiCodeChange,
                label = { Text(text = "Clave de API (${state.service.displayName})") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(height = 12.dp))
            Button(
                onClick = onSaveApiCode,
                enabled = state.apiCodeField.isNotBlank() && !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Guardar clave")
            }
        } else {
            val subtitle = when (state.service) {
                AliasService.SIMPLE_LOGIN -> state.counter?.let { "Alias usados: $it" } ?: "SimpleLogin"
                AliasService.DUCK_DUCKGO -> "DuckDuckGo Email Protection"
            }
            Text(
                text = subtitle,
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = BitwardenTheme.colorScheme.text.secondary,
            )
            Spacer(modifier = Modifier.height(height = 12.dp))

            if (state.service == AliasService.SIMPLE_LOGIN) {
                state.quota?.let { quota ->
                    val usageText = quota.limit?.let {
                        "Ocupados: ${quota.used}/$it · Libres: ${quota.available}"
                    } ?: "Alias en uso: ${quota.used}"
                    Text(
                        text = usageText,
                        style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BitwardenTheme.colorScheme.text.secondary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Tus alias",
                        style = BitwardenTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = BitwardenTheme.colorScheme.text.primary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onRefreshAliases,
                        enabled = !state.isRefreshingAliases,
                    ) {
                        Text(text = "Actualizar")
                    }
                }
                state.aliasListError?.let { message ->
                    Text(
                        text = message,
                        style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BitwardenTheme.colorScheme.status.error,
                    )
                }
                if (state.isRefreshingAliases) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(size = 20.dp))
                    }
                } else if (state.aliases.isEmpty() && state.aliasListError == null) {
                    Text(
                        text = "No tienes alias en esta cuenta de SimpleLogin.",
                        style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BitwardenTheme.colorScheme.text.secondary,
                    )
                }
                state.aliases.forEach { alias ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = BitwardenTheme.colorScheme.background.secondary,
                                shape = RoundedCornerShape(size = 10.dp),
                            )
                            .padding(all = 12.dp),
                    ) {
                        val title = alias.name?.takeIf { it.isNotBlank() && it != alias.email }
                        if (title != null) {
                            Text(
                                text = title,
                                style = BitwardenTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = BitwardenTheme.colorScheme.text.primary,
                            )
                            Spacer(modifier = Modifier.height(height = 2.dp))
                        }
                        Text(
                            text = alias.email,
                            style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = BitwardenTheme.colorScheme.text.primary,
                        )
                        Text(
                            text = if (alias.enabled) "Ocupado" else "Ocupado · desactivado",
                            style = BitwardenTheme.typography.bodySmall,
                            color = BitwardenTheme.colorScheme.text.secondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(height = 8.dp))
                }
                Spacer(modifier = Modifier.height(height = 8.dp))
            }

            Spacer(modifier = Modifier.height(height = 12.dp))

            val created = state.createdAlias
            if (created != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = BitwardenTheme.colorScheme.background.secondary,
                            shape = RoundedCornerShape(size = 12.dp),
                        )
                        .padding(all = 16.dp),
                ) {
                    Text(
                        text = "Alias creado",
                        style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = BitwardenTheme.colorScheme.text.secondary,
                    )
                    Spacer(modifier = Modifier.height(height = 4.dp))
                    Text(
                        text = created,
                        style = BitwardenTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = BitwardenTheme.colorScheme.text.primary,
                    )
                    Spacer(modifier = Modifier.height(height = 12.dp))
                    Button(
                        onClick = { onCopyAlias(created) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Copiar alias")
                    }
                }
            } else {
                if (state.service == AliasService.SIMPLE_LOGIN) {
                    OutlinedTextField(
                        value = state.prefix,
                        onValueChange = onPrefixChange,
                        label = { Text(text = "Nombre del alias") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.suffixes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(height = 8.dp))
                        Text(
                            text = "Dominio",
                            style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = BitwardenTheme.colorScheme.text.secondary,
                        )
                        state.suffixes.forEachIndexed { index, suffix ->
                            val selected = index == state.selectedSuffixIndex
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSuffixSelected(index) }
                                    .padding(vertical = 8.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(size = 20.dp)
                                        .background(
                                            color = if (selected) {
                                                BitwardenTheme.colorScheme.icon.primary
                                            } else {
                                                BitwardenTheme.colorScheme.background.secondary
                                            },
                                            shape = CircleShape,
                                        ),
                                ) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(size = 8.dp)
                                                .background(
                                                    color = BitwardenTheme.colorScheme.background.primary,
                                                    shape = CircleShape,
                                                ),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(width = 12.dp))
                                Text(
                                    text = suffix.label,
                                    style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = BitwardenTheme.colorScheme.text.primary,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(height = 12.dp))
                    Button(
                        onClick = onCreateAlias,
                        enabled = !state.isLoading && state.canCreate && state.prefix.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Crear alias")
                    }
                    if (!state.canCreate) {
                        Spacer(modifier = Modifier.height(height = 8.dp))
                        Text(
                            text = "Tu cuenta ya no puede crear más alias.",
                            style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = BitwardenTheme.colorScheme.text.secondary,
                        )
                    }
                } else {
                    // DuckDuckGo: no requiere prefijo ni dominio
                    Button(
                        onClick = onCreateAlias,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Crear alias")
                    }
                }
            }
        }

        if (state.isLoading) {
            Spacer(modifier = Modifier.height(height = 12.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(size = 20.dp))
            }
        }

        state.successMessage?.let { message ->
            Spacer(modifier = Modifier.height(height = 12.dp))
            Text(
                text = message,
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = BitwardenTheme.colorScheme.text.secondary,
            )
        }

        state.error?.let { message ->
            Spacer(modifier = Modifier.height(height = 12.dp))
            Text(
                text = message,
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = BitwardenTheme.colorScheme.status.error,
            )
        }
    }
}

/**
 * Copia el alias al portapapeles.
 */
@Composable
fun rememberAliasCopier(): (String) -> Unit {
    val context = LocalContext.current
    return { alias ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Alias", alias))
    }
}
