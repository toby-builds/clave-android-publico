package com.x8bit.bitwarden.ui.vault.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bitwarden.ui.platform.components.bottomsheet.BitwardenModalBottomSheet
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.theme.BitwardenTheme
import com.x8bit.bitwarden.ui.vault.components.model.CreateVaultItemType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Clave: hoja del "+", medida sobre las capturas que mando Toby.
 *
 * Orden: Inicio de sesion, Nota, Alias, Contrasena, Tarjeta de credito, Identidad y "Mas".
 * "Alias" y "Contrasena" abren el generador de la app (el alias en su modo de alias); esta
 * app no consulta la cuota de SimpleLogin, asi que el alias va sin contador. Dentro de "Mas"
 * van los tipos que en su hoja no salen sueltos: Clave SSH, cuenta bancaria, pasaporte,
 * licencia y boveda.
 *
 * Cada fila: circulo de 56 dp con el icono de 24 dp, titulo de 18 sp y descripcion de 14 sp.
 */
/**
 * Clave: lo que se puede elegir en la hoja: un elemento o el generador.
 */
sealed interface ClaveCreateChoice {

    /**
     * Un tipo de elemento.
     */
    data class Item(val type: CreateVaultItemType) : ClaveCreateChoice

    /**
     * Abrir el generador de contrasenas.
     */
    data object GeneratorPassword : ClaveCreateChoice

    /**
     * Abrir el generador en su modo de alias.
     */
    data object GeneratorAlias : ClaveCreateChoice
}

private data class ClaveCreateOption(
    val choice: ClaveCreateChoice,
    val title: String,
    val description: String,
    val iconRes: Int,
    // Clave: colores medidos de la captura de Proton Pass (circulo y icono por tipo).
    val circleColor: Long,
    val iconTint: Long,
)

private val CLAVE_MAIN_OPTIONS: List<ClaveCreateOption> = listOf(
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.LOGIN),
        title = "Inicio de sesión",
        description = "Agregue detalles de inicio de sesión para una aplicación o sitio web",
        iconRes = BitwardenDrawable.ic_login_item,
        circleColor = 0xFF2F284A,
        iconTint = 0xFFB396F0,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.GeneratorAlias,
        title = "Alias",
        description = "Obtenga un alias de correo para usar en aplicaciones nuevas",
        iconRes = BitwardenDrawable.ic_generator,
        circleColor = 0xFF26333C,
        iconTint = 0xFF5EC8C0,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.SECURE_NOTE),
        title = "Nota",
        description = "Anote un PIN, un código o una nota para usted",
        iconRes = BitwardenDrawable.ic_note,
        circleColor = 0xFF3E3536,
        iconTint = 0xFFC6A87A,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.GeneratorPassword,
        title = "Contraseña",
        description = "Genere una contraseña segura",
        iconRes = BitwardenDrawable.ic_key,
        circleColor = 0xFF3E2E39,
        iconTint = 0xFFE08A9B,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.CARD),
        title = "Tarjeta de crédito",
        description = "Almacene de forma segura su información de pago",
        iconRes = BitwardenDrawable.ic_payment_card,
        circleColor = 0xFF354844,
        iconTint = 0xFFB6DFC1,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.IDENTITY),
        title = "Identidad",
        description = "Rellene sus datos personales.",
        iconRes = BitwardenDrawable.ic_id_card,
        circleColor = 0xFF282948,
        iconTint = 0xFF8C93E8,
    ),
)

private val CLAVE_MORE_OPTIONS: List<ClaveCreateOption> = listOf(
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.SSH_KEY),
        title = "Clave SSH",
        description = "Guarde la clave pública y la privada de un servidor",
        iconRes = BitwardenDrawable.ic_key,
        circleColor = 0xFF3F3E50,
        iconTint = 0xFF9A9AB0,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.BANK_ACCOUNT),
        title = "Cuenta bancaria",
        description = "Banco, cuenta y datos del titular",
        iconRes = BitwardenDrawable.ic_organization,
        circleColor = 0xFF354844,
        iconTint = 0xFFB6DFC1,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.PASSPORT),
        title = "Pasaporte",
        description = "Número, país y fechas del pasaporte",
        iconRes = BitwardenDrawable.ic_passport,
        circleColor = 0xFF282948,
        iconTint = 0xFF8C93E8,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.LICENSE),
        title = "Licencia",
        description = "Número y datos del carnet",
        iconRes = BitwardenDrawable.ic_id_card,
        circleColor = 0xFF282948,
        iconTint = 0xFF8C93E8,
    ),
    ClaveCreateOption(
        choice = ClaveCreateChoice.Item(CreateVaultItemType.FOLDER),
        title = "Bóveda",
        description = "Una carpeta nueva para agrupar elementos",
        iconRes = BitwardenDrawable.ic_folder,
        circleColor = 0xFF3F3E50,
        iconTint = 0xFF9A9AB0,
    ),
)

/**
 * Hoja del "+" con los tipos de elemento.
 *
 * @param onOptionSelected Se llama con el tipo elegido.
 * @param onDismissRequest Se llama al cerrar.
 * @param excludedOptions Tipos que no deben salir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaveCreateItemSheet(
    onOptionSelected: (choice: ClaveCreateChoice) -> Unit,
    onDismissRequest: () -> Unit,
    excludedOptions: ImmutableList<CreateVaultItemType> = persistentListOf(
        CreateVaultItemType.SSH_KEY,
    ),
) {
    var showMore by rememberSaveable { mutableStateOf(value = false) }
    var showAlias by rememberSaveable { mutableStateOf(value = false) }
    val aliasViewModel: ClaveAliasViewModel = hiltViewModel()
    val aliasState by aliasViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = Unit) { aliasViewModel.refreshCounter() }
    LaunchedEffect(key1 = showAlias) {
        if (showAlias) {
            aliasViewModel.refreshCounter()
            aliasViewModel.refreshAliases()
            aliasViewModel.loadOptions()
        }
    }
    val options: List<ClaveCreateOption> = (
        if (showMore) CLAVE_MORE_OPTIONS else CLAVE_MAIN_OPTIONS
        ).filterNot { option ->
        val item = option.choice as? ClaveCreateChoice.Item
        item != null && excludedOptions.contains(item.type)
    }
    val aliasCopier: (String) -> Unit = rememberAliasCopier()

    BitwardenModalBottomSheet(
        sheetTitle = when {
            showAlias -> "Alias"
            showMore -> "Más"
            else -> "Nuevo elemento"
        },
        onDismiss = onDismissRequest,
    ) { animatedOnDismiss ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(state = rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        ) {
            if (showAlias) {
                ClaveAliasPanel(
                    state = aliasState,
                    onBack = {
                        aliasViewModel.clearCreatedAlias()
                        showAlias = false
                    },
                    onServiceSelected = aliasViewModel::selectService,
                    onApiCodeChange = aliasViewModel::updateApiCodeField,
                    onSaveApiCode = aliasViewModel::saveApiCode,
                    onRefreshAliases = aliasViewModel::refreshAliases,
                    onPrefixChange = aliasViewModel::updatePrefix,
                    onSuffixSelected = aliasViewModel::selectSuffix,
                    onCreateAlias = aliasViewModel::createAlias,
                    onCopyAlias = aliasCopier,
                )
                return@Column
            }
            options.forEachIndexed { index, option ->
                ClaveCreateOptionRow(
                    option = option,
                    title = if (option.choice == ClaveCreateChoice.GeneratorAlias) {
                        aliasState.counter?.let { "Alias ($it)" } ?: option.title
                    } else {
                        option.title
                    },
                    onClick = {
                        if (option.choice == ClaveCreateChoice.GeneratorAlias) {
                            showAlias = true
                        } else {
                            animatedOnDismiss()
                            onOptionSelected(option.choice)
                        }
                    },
                )
                // Clave: separador entre filas, como en Proton (BottomSheetItemList.withDividers).
                if (index < options.lastIndex) {
                    HorizontalDivider(
                        color = BitwardenTheme.colorScheme.stroke.divider,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
            if (!showMore) {
                ClaveCreateOptionRow(
                    title = "Más",
                    option = ClaveCreateOption(
                        choice = ClaveCreateChoice.Item(CreateVaultItemType.FOLDER),
                        title = "Más",
                        description = "Guarde los datos de Wi-Fi, contraseña, SSH o personalícelo",
                        iconRes = BitwardenDrawable.ic_cog,
                        circleColor = 0xFF3F3E50,
                        iconTint = 0xFF9A9AB0,
                    ),
                    onClick = { showMore = true },
                )
            }
        }
    }
}

@Composable
private fun ClaveCreateOptionRow(
    option: ClaveCreateOption,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp)
            .testTag(tag = "ClaveCreateOption_$title"),
    ) {
        // Medidas de Proton Pass (CreateItemBottomSheetContents.kt y BottomSheetItemRow.kt):
        // circulo de 40 dp, icono de 32 dp, separacion de 16 dp, titulo defaultNorm y
        // descripcion defaultSmallNorm, con 16 dp arriba y abajo en cada fila.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size = 40.dp)
                .background(
                    color = Color(color = option.circleColor),
                    shape = CircleShape,
                ),
        ) {
            Icon(
                painter = rememberVectorPainter(id = option.iconRes),
                contentDescription = null,
                tint = Color(color = option.iconTint),
                modifier = Modifier
                    .padding(all = 4.dp)
                    .size(size = 32.dp),
            )
        }
        Spacer(modifier = Modifier.width(width = 16.dp))
        Column(modifier = Modifier.weight(weight = 1f)) {
            Text(
                text = title,
                style = BitwardenTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = BitwardenTheme.colorScheme.text.primary,
            )
            Spacer(modifier = Modifier.height(height = 2.dp))
            Text(
                text = option.description,
                style = BitwardenTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = BitwardenTheme.colorScheme.text.secondary,
            )
        }
    }
}
