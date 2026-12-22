package com.x8bit.bitwarden.data.vault.manager.model

import kotlinx.serialization.Serializable

/**
 * Clave: modelos del archivo JSON de Bitwarden (exportacion sin cifrar), que es el formato
 * que exporta el portal y el que Toby tiene.
 */
@Serializable
data class BitwardenJsonExport(
    val encrypted: Boolean = false,
    val folders: List<BitwardenJsonFolder> = emptyList(),
    val items: List<BitwardenJsonItem> = emptyList(),
)

/**
 * Una carpeta (boveda) del archivo.
 */
@Serializable
data class BitwardenJsonFolder(
    val id: String? = null,
    val name: String = "",
)

/**
 * Un elemento del archivo. El tipo es el de Bitwarden: 1 inicio de sesion, 2 nota,
 * 3 tarjeta, 4 identidad.
 */
@Serializable
data class BitwardenJsonItem(
    val id: String? = null,
    val folderId: String? = null,
    val type: Int = 1,
    val name: String = "",
    val notes: String? = null,
    val favorite: Boolean = false,
    val fields: List<BitwardenJsonField>? = null,
    val login: BitwardenJsonLogin? = null,
    val secureNote: BitwardenJsonSecureNote? = null,
    val card: BitwardenJsonCard? = null,
    val identity: BitwardenJsonIdentity? = null,
)

/**
 * Un campo propio del elemento.
 */
@Serializable
data class BitwardenJsonField(
    val name: String? = null,
    val value: String? = null,
    val type: Int = 0,
)

/**
 * La parte de inicio de sesion.
 */
@Serializable
data class BitwardenJsonLogin(
    val username: String? = null,
    val password: String? = null,
    val totp: String? = null,
    val uris: List<BitwardenJsonUri>? = null,
)

/**
 * Una direccion del inicio de sesion.
 */
@Serializable
data class BitwardenJsonUri(
    val uri: String? = null,
)

/**
 * La parte de nota segura.
 */
@Serializable
data class BitwardenJsonSecureNote(
    val type: Int? = null,
)

/**
 * La parte de tarjeta.
 */
@Serializable
data class BitwardenJsonCard(
    val cardholderName: String? = null,
    val brand: String? = null,
    val number: String? = null,
    val expMonth: String? = null,
    val expYear: String? = null,
    val code: String? = null,
)

/**
 * La parte de identidad.
 */
@Suppress("LongParameterList")
@Serializable
data class BitwardenJsonIdentity(
    val title: String? = null,
    val firstName: String? = null,
    val middleName: String? = null,
    val lastName: String? = null,
    val address1: String? = null,
    val address2: String? = null,
    val address3: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val company: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val ssn: String? = null,
    val username: String? = null,
    val passportNumber: String? = null,
    val licenseNumber: String? = null,
)
