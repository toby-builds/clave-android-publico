package com.x8bit.bitwarden.data.vault.manager

import com.bitwarden.vault.CardView
import com.bitwarden.vault.CipherRepromptType
import com.bitwarden.vault.CipherType
import com.bitwarden.vault.CipherView
import com.bitwarden.vault.FieldType
import com.bitwarden.vault.FieldView
import com.bitwarden.vault.FolderView
import com.bitwarden.vault.IdentityView
import com.bitwarden.vault.LoginUriView
import com.bitwarden.vault.LoginView
import com.bitwarden.vault.SecureNoteType
import com.bitwarden.vault.SecureNoteView
import com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonExport
import com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonField
import com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonImportResult
import com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonItem
import com.x8bit.bitwarden.data.vault.repository.model.CreateCipherResult
import com.x8bit.bitwarden.data.vault.repository.model.CreateFolderResult
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.time.Clock

/**
 * Clave: implementacion del importador de archivos JSON de Bitwarden.
 *
 * Crea primero las carpetas para que cada elemento caiga en su boveda, y despues cada elemento
 * por el camino normal de la app (que cifra y sube). Al final sincroniza.
 */
class BitwardenJsonImportManagerImpl(
    private val cipherManager: CipherManager,
    private val folderManager: FolderManager,
    private val vaultSyncManager: VaultSyncManager,
    private val clock: Clock,
) : BitwardenJsonImportManager {

    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun importJson(payload: String): BitwardenJsonImportResult {
        val export: BitwardenJsonExport = runCatching {
            json.decodeFromString(deserializer = BitwardenJsonExport.serializer(), string = payload)
        }.getOrElse { error ->
            Timber.w(error, "No se pudo leer el archivo como JSON de Bitwarden")
            return BitwardenJsonImportResult.Error(error = error)
        }
        if (export.encrypted) {
            return BitwardenJsonImportResult.Error(
                error = IllegalStateException("El archivo viene cifrado con contrasena"),
            )
        }

        val folderIdMap: MutableMap<String, String> = mutableMapOf()
        export.folders.forEach { folder ->
            val originalId: String = folder.id ?: return@forEach
            when (
                val result = folderManager.createFolder(
                    folderView = FolderView(
                        id = null,
                        name = folder.name,
                        revisionDate = clock.instant(),
                    ),
                )
            ) {
                is CreateFolderResult.Success -> {
                    result.folderView.id?.let { newId -> folderIdMap[originalId] = newId }
                }

                is CreateFolderResult.Error -> {
                    Timber.w(result.error, "No se pudo crear la carpeta ${folder.name}")
                }
            }
        }

        var itemCount: Int = 0
        export.items.forEach { item ->
            val cipherView: CipherView = item.toCipherView(
                folderId = item.folderId?.let { folderIdMap[it] },
            )
            when (val result = cipherManager.createCipher(cipherView = cipherView)) {
                is CreateCipherResult.Success -> itemCount++
                is CreateCipherResult.Error -> {
                    Timber.w(result.error, "No se pudo crear el elemento ${item.name}")
                }
            }
        }

        if (itemCount == 0) return BitwardenJsonImportResult.NoItems

        vaultSyncManager.syncForResult(forced = true)
        return BitwardenJsonImportResult.Success(itemCount = itemCount)
    }

    private fun BitwardenJsonItem.toCipherView(folderId: String?): CipherView =
        CipherView(
            id = null,
            collectionIds = emptyList(),
            key = null,
            edit = true,
            viewPassword = true,
            localData = null,
            attachments = null,
            organizationUseTotp = false,
            passwordHistory = null,
            permissions = null,
            creationDate = clock.instant(),
            deletedDate = null,
            revisionDate = clock.instant(),
            archivedDate = null,
            attachmentDecryptionFailures = null,
            partial = false,
            type = toCipherType(),
            identity = identity?.toIdentityView(),
            secureNote = secureNote?.toSecureNoteView(),
            login = login?.toLoginView(),
            card = card?.toCardView(),
            sshKey = null,
            bankAccount = null,
            driversLicense = null,
            passport = null,
            name = name,
            notes = notes?.takeUnless { it.isBlank() },
            favorite = favorite,
            folderId = folderId,
            organizationId = null,
            reprompt = CipherRepromptType.NONE,
            fields = fields?.map { it.toFieldView() },
        )

    private fun BitwardenJsonItem.toCipherType(): CipherType =
        when (type) {
            2 -> CipherType.SECURE_NOTE
            3 -> CipherType.CARD
            4 -> CipherType.IDENTITY
            else -> CipherType.LOGIN
        }

    private fun BitwardenJsonField.toFieldView(): FieldView =
        FieldView(
            name = name,
            value = value,
            linkedId = null,
            type = when (type) {
                1 -> FieldType.HIDDEN
                2 -> FieldType.BOOLEAN
                3 -> FieldType.LINKED
                else -> FieldType.TEXT
            },
        )

    private fun com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonLogin.toLoginView(): LoginView =
        LoginView(
            username = username?.takeUnless { it.isBlank() },
            password = password?.takeUnless { it.isBlank() },
            passwordRevisionDate = null,
            uris = uris
                ?.mapNotNull { uri -> uri.uri?.takeUnless { it.isBlank() } }
                ?.map { uri -> LoginUriView(uri = uri, match = null, uriChecksum = null) },
            totp = totp?.takeUnless { it.isBlank() },
            autofillOnPageLoad = null,
            httpAuthenticationEnabled = null,
            fido2Credentials = null,
        )

    private fun com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonSecureNote.toSecureNoteView(): SecureNoteView =
        SecureNoteView(type = SecureNoteType.GENERIC)

    private fun com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonCard.toCardView(): CardView =
        CardView(
            cardholderName = cardholderName?.takeUnless { it.isBlank() },
            expMonth = expMonth?.takeUnless { it.isBlank() },
            expYear = expYear?.takeUnless { it.isBlank() },
            code = code?.takeUnless { it.isBlank() },
            brand = brand?.takeUnless { it.isBlank() },
            number = number?.takeUnless { it.isBlank() },
        )

    private fun com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonIdentity.toIdentityView(): IdentityView =
        IdentityView(
            title = title?.takeUnless { it.isBlank() },
            firstName = firstName?.takeUnless { it.isBlank() },
            middleName = middleName?.takeUnless { it.isBlank() },
            lastName = lastName?.takeUnless { it.isBlank() },
            address1 = address1?.takeUnless { it.isBlank() },
            address2 = address2?.takeUnless { it.isBlank() },
            address3 = address3?.takeUnless { it.isBlank() },
            city = city?.takeUnless { it.isBlank() },
            state = state?.takeUnless { it.isBlank() },
            postalCode = postalCode?.takeUnless { it.isBlank() },
            country = country?.takeUnless { it.isBlank() },
            company = company?.takeUnless { it.isBlank() },
            email = email?.takeUnless { it.isBlank() },
            phone = phone?.takeUnless { it.isBlank() },
            ssn = ssn?.takeUnless { it.isBlank() },
            username = username?.takeUnless { it.isBlank() },
            passportNumber = passportNumber?.takeUnless { it.isBlank() },
            licenseNumber = licenseNumber?.takeUnless { it.isBlank() },
        )
}
