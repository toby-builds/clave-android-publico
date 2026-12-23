package com.x8bit.bitwarden.data.clave.alias

import android.content.SharedPreferences
import com.bitwarden.data.datasource.disk.di.EncryptedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

private const val BASE_URL = "https://app.simplelogin.io"
private const val KEY_API_CODE = "clave_simplelogin_api_code"
private const val JSON_CONTENT_TYPE = "application/json"

/**
 * Cliente de la API de SimpleLogin: cuenta los alias usados, el limite del plan y crea alias.
 *
 * La clave de API la pega el usuario en la app y se guarda cifrada en el movil.
 */
@Singleton
class SimpleLoginClient @Inject constructor(
    @EncryptedPreferences private val encryptedPreferences: SharedPreferences,
) {
    private val json: Json = Json { ignoreUnknownKeys = true }
    private val client: OkHttpClient = OkHttpClient()

    /**
     * La clave de API de SimpleLogin, o `null` si no hay ninguna guardada.
     */
    var apiCode: String?
        get() = encryptedPreferences
            .getString(KEY_API_CODE, null)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        set(value) {
            encryptedPreferences
                .edit()
                .putString(KEY_API_CODE, value?.trim())
                .apply()
        }

    /**
     * Si hay una clave guardada.
     */
    val hasApiCode: Boolean get() = apiCode != null

    /**
     * Guarda la clave ya saneada (sin espacios ni saltos de linea al principio o al final).
     */
    fun saveApiCode(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return
        apiCode = trimmed
    }

    /**
     * Comprueba la clave y devuelve los datos del usuario.
     */
    suspend fun getUserInfo(apiCode: String): Result<SimpleLoginUserInfo> = runCatching {
        json.decodeFromString(
            deserializer = SimpleLoginUserInfo.serializer(),
            string = get(path = "/api/user_info", apiCode = apiCode),
        )
    }

    /**
     * Devuelve el contador de alias como "usados/limite", o solo "usados" si no hay limite.
     *
     * @param apiCode Clave opcional por peticion; si es nula o vacia, usa la guardada.
     */
    suspend fun getAliasCounter(apiCode: String? = null): Result<String> = runCatching {
        val code = resolveApiCode(apiCode)
        val stats = json.decodeFromString(
            deserializer = SimpleLoginStats.serializer(),
            string = get(path = "/api/stats", apiCode = code),
        )
        val user = json.decodeFromString(
            deserializer = SimpleLoginUserInfo.serializer(),
            string = get(path = "/api/user_info", apiCode = code),
        )
        val limit = user.maxAliasFreePlan
        if (!user.isPremium && limit > 0) "${stats.nbAlias}/$limit" else "${stats.nbAlias}"
    }

    /**
     * Devuelve las opciones para crear un alias: si puede, prefijo sugerido y sufijos.
     */
    suspend fun getAliasOptions(apiCode: String? = null): Result<SimpleLoginAliasOptions> =
        runCatching {
            json.decodeFromString(
                deserializer = SimpleLoginAliasOptions.serializer(),
                string = get(path = "/api/v5/alias/options", apiCode = resolveApiCode(apiCode)),
            )
        }

    /**
     * Crea un alias con [prefix] y el sufijo firmado [signedSuffix] y devuelve su correo.
     */
    suspend fun createAlias(
        prefix: String,
        signedSuffix: String,
        apiCode: String? = null,
    ): Result<String> = runCatching {
        val code = resolveApiCode(apiCode)
        val mailboxes = json.decodeFromString(
            deserializer = SimpleLoginMailboxes.serializer(),
            string = get(path = "/api/v2/mailboxes", apiCode = code),
        )
        val defaultMailbox = mailboxes.mailboxes.firstOrNull { it.isDefault }
            ?: mailboxes.mailboxes.firstOrNull()
        val body = json.encodeToString(
            serializer = CreateAliasBody.serializer(),
            value = CreateAliasBody(
                aliasPrefix = prefix,
                signedSuffix = signedSuffix,
                mailboxIds = listOfNotNull(defaultMailbox?.id),
            ),
        )
        val response = post(
            path = "/api/v3/alias/custom/new",
            apiCode = code,
            body = body,
        )
        json.decodeFromString(
            deserializer = SimpleLoginAlias.serializer(),
            string = response,
        ).email
    }

    private fun requireApiCode(): String =
        apiCode?.takeIf { it.isNotBlank() } ?: error("Falta la clave de API de SimpleLogin")

    /**
     * La clave que se usa en esta peticion: la que llega, o la guardada si no llega ninguna.
     */
    private fun resolveApiCode(override: String?): String =
        override?.takeIf { it.isNotBlank() } ?: requireApiCode()

    private suspend fun get(path: String, apiCode: String): String = withContext(Dispatchers.IO) {
        val request = Request
            .Builder()
            .url("$BASE_URL$path")
            .header("Authentication", apiCode)
            .header("Accept", JSON_CONTENT_TYPE)
            .get()
            .build()
        execute(request = request)
    }

    private suspend fun post(path: String, apiCode: String, body: String): String =
        withContext(Dispatchers.IO) {
            val request = Request
                .Builder()
                .url("$BASE_URL$path")
                .header("Authentication", apiCode)
                .header("Accept", JSON_CONTENT_TYPE)
                .post(body.toRequestBody(JSON_CONTENT_TYPE.toMediaType()))
                .build()
            execute(request = request)
        }

    private fun execute(request: Request): String {
        client.newCall(request).execute().use { response ->
            val text = response.body.string()
            if (!response.isSuccessful) {
                val message = runCatching {
                    json.decodeFromString(deserializer = SimpleLoginError.serializer(), string = text)
                        .error
                }.getOrNull()
                error(message ?: "SimpleLogin respondio ${response.code}")
            }
            return text
        }
    }
}

/**
 * Datos del usuario de SimpleLogin.
 */
@Serializable
data class SimpleLoginUserInfo(
    val name: String? = null,
    val email: String? = null,
    @SerialName("is_premium") val isPremium: Boolean = false,
    @SerialName("max_alias_free_plan") val maxAliasFreePlan: Int = 0,
)

/**
 * Estadisticas de la cuenta.
 */
@Serializable
data class SimpleLoginStats(
    @SerialName("nb_alias") val nbAlias: Int = 0,
)

/**
 * Opciones para crear un alias.
 */
@Serializable
data class SimpleLoginAliasOptions(
    @SerialName("can_create") val canCreate: Boolean = true,
    @SerialName("prefix_suggestion") val prefixSuggestion: String = "",
    val suffixes: List<SimpleLoginSuffix> = emptyList(),
)

/**
 * Un sufijo disponible para el alias.
 */
@Serializable
data class SimpleLoginSuffix(
    val suffix: String = "",
    @SerialName("signed_suffix") val signedSuffix: String = "",
    @SerialName("is_custom") val isCustom: Boolean = false,
    @SerialName("is_premium") val isPremium: Boolean = false,
)

/**
 * Buzones de la cuenta.
 */
@Serializable
data class SimpleLoginMailboxes(
    val mailboxes: List<SimpleLoginMailbox> = emptyList(),
)

/**
 * Un buzon.
 */
@Serializable
data class SimpleLoginMailbox(
    val id: JsonElement? = null,
    val email: String = "",
    @SerialName("default") val isDefault: Boolean = false,
)

/**
 * Un alias recien creado.
 */
@Serializable
data class SimpleLoginAlias(
    val id: JsonElement? = null,
    val email: String = "",
)

@Serializable
private data class CreateAliasBody(
    @SerialName("alias_prefix") val aliasPrefix: String,
    @SerialName("signed_suffix") val signedSuffix: String,
    @SerialName("mailbox_ids") val mailboxIds: List<JsonElement>,
)

@Serializable
private data class SimpleLoginError(
    val error: String? = null,
)
