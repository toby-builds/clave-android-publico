// app/src/main/kotlin/com/x8bit/bitwarden/ui/vault/feature/item/icon/EntryIconPickerSheet.kt
package com.x8bit.bitwarden.ui.vault.feature.item.icon

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.ClaveDimens
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class BuiltInIconOption(
    val key: String,
    val drawableRes: Int,
    val label: String,
)

object ClaveBuiltInIcons {
    /**
     * Clave: catalogo amplio de iconos, al estilo de Proton Pass: sitios, tarjetas, notas,
     * identificacion, claves, dispositivos, dinero y objetos.
     */
    val defaults: ImmutableList<BuiltInIconOption> = persistentListOf(
        BuiltInIconOption("globe", BitwardenDrawable.ic_globe, "Web"),
        BuiltInIconOption("login", BitwardenDrawable.ic_login_item, "Inicio"),
        BuiltInIconOption("card", BitwardenDrawable.ic_payment_card, "Tarjeta"),
        BuiltInIconOption("note", BitwardenDrawable.ic_note, "Nota"),
        BuiltInIconOption("ssh", BitwardenDrawable.ic_ssh_key, "SSH"),
        BuiltInIconOption("shield", BitwardenDrawable.ic_shield, "Clave"),
        BuiltInIconOption("key", BitwardenDrawable.ic_key, "Llave"),
        BuiltInIconOption("id", BitwardenDrawable.ic_id_card, "Identidad"),
        BuiltInIconOption("passport", BitwardenDrawable.ic_passport, "Pasaporte"),
        BuiltInIconOption("bank", BitwardenDrawable.ic_organization, "Banco"),
        BuiltInIconOption("vault", BitwardenDrawable.ic_vault, "Bóveda"),
        BuiltInIconOption("folder", BitwardenDrawable.ic_folder, "Carpeta"),
        BuiltInIconOption("shared", BitwardenDrawable.ic_shared_folder, "Compartida"),
        BuiltInIconOption("collection", BitwardenDrawable.ic_collections, "Colección"),
        BuiltInIconOption("file", BitwardenDrawable.ic_file, "Archivo"),
        BuiltInIconOption("text", BitwardenDrawable.ic_file_text, "Texto"),
        BuiltInIconOption("mail", BitwardenDrawable.ic_send, "Correo"),
        BuiltInIconOption("mobile", BitwardenDrawable.ic_mobile_small, "Móvil"),
        BuiltInIconOption("desktop", BitwardenDrawable.ic_desktop, "Escritorio"),
        BuiltInIconOption("android", BitwardenDrawable.ic_android, "Android"),
        BuiltInIconOption("ios", BitwardenDrawable.ic_ios, "iPhone"),
        BuiltInIconOption("camera", BitwardenDrawable.ic_camera_small, "Cámara"),
        BuiltInIconOption("star", BitwardenDrawable.ic_star, "Estrella"),
        BuiltInIconOption("favorite", BitwardenDrawable.ic_favorite_full, "Favorito"),
        BuiltInIconOption("paint", BitwardenDrawable.ic_paintbrush, "Diseño"),
        BuiltInIconOption("puzzle", BitwardenDrawable.ic_puzzle, "Extensión"),
        BuiltInIconOption("cog", BitwardenDrawable.ic_cog, "Ajustes"),
        BuiltInIconOption("generator", BitwardenDrawable.ic_generator, "Generador"),
        BuiltInIconOption("codes", BitwardenDrawable.ic_verification_codes, "Códigos"),
        BuiltInIconOption("enterprise", BitwardenDrawable.ic_enterprise_small, "Empresa"),
        BuiltInIconOption("archive", BitwardenDrawable.ic_archive, "Archivo"),
        BuiltInIconOption("paperclip", BitwardenDrawable.ic_paperclip, "Adjunto"),
        BuiltInIconOption("bulb", BitwardenDrawable.ic_light_bulb, "Idea"),
        BuiltInIconOption("clock", BitwardenDrawable.ic_clock, "Reloj"),
        BuiltInIconOption("download", BitwardenDrawable.ic_download, "Descarga"),
        BuiltInIconOption("lock", BitwardenDrawable.ic_locked, "Candado"),
        BuiltInIconOption("unlock", BitwardenDrawable.ic_unlocked, "Abierto"),
        BuiltInIconOption("person", BitwardenDrawable.ic_nav_person, "Persona"),
        BuiltInIconOption("grid", BitwardenDrawable.ic_nav_grid, "Cuadrícula"),
        BuiltInIconOption("passkey", BitwardenDrawable.ic_bw_passkey, "Passkey"),
    )

    fun drawableForKey(key: String): Int? =
        defaults.firstOrNull { it.key == key }?.drawableRes
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryIconPickerSheet(
    builtInIcons: ImmutableList<BuiltInIconOption> = ClaveBuiltInIcons.defaults,
    hasCustomOrOverrideIcon: Boolean,
    onDismiss: () -> Unit,
    onGalleryImageSelected: (Uri) -> Unit,
    onBuiltInIconSelected: (BuiltInIconOption) -> Unit,
    onClearIcon: () -> Unit,
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onGalleryImageSelected(uri)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Icono de la entrada",
                style = MaterialTheme.typography.titleLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = ClaveDimens.buttonMinHeight),
                ) {
                    Text("Galería")
                }

                if (hasCustomOrOverrideIcon) {
                    OutlinedButton(
                        onClick = onClearIcon,
                        modifier = Modifier.heightIn(min = ClaveDimens.buttonMinHeight),
                    ) {
                        Text("Limpiar")
                    }
                }
            }

            Text(
                text = "Iconos de la app",
                style = MaterialTheme.typography.titleMedium,
            )

            // Clave: rejilla con todo el catalogo, no una fila suelta.
            LazyVerticalGrid(
                columns = GridCells.Fixed(count = 4),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
            ) {
                items(builtInIcons, key = { it.key }) { option ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onBuiltInIconSelected(option) }
                            .padding(8.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = option.drawableRes),
                            contentDescription = option.label,
                            modifier = Modifier.size(ClaveDimens.listIconSize),
                        )
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Cerrar")
            }
        }
    }
}

