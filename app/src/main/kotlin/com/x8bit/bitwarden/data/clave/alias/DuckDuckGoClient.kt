package com.x8bit.bitwarden.data.clave.alias

import android.content.SharedPreferences
import com.bitwarden.data.datasource.disk.di.EncryptedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuckDuckGoClient @Inject constructor(
    @EncryptedPreferences private val encryptedPreferences: SharedPreferences,
) {
    companion object {
        private const val KEY_DUCKDUCKGO_API_CODE = "clave_duckduckgo_api_code"
        private const val DUCK_API_URL = "https://quack.duckduckgo.com/api/email/addresses"
    }

    var apiCode: String?
        get() = encryptedPreferences.getString(KEY_DUCKDUCKGO_API_CODE, null)?.trim()
        set(value) {
            encryptedPreferences.edit()
                .putString(KEY_DUCKDUCKGO_API_CODE, value?.trim())
                .apply()
        }

    val hasApiCode: Boolean
        get() = !apiCode.isNullOrBlank()

    fun saveApiCode(code: String) {
        apiCode = code
    }

    suspend fun createAlias(providedApiCode: String? = null): Result<String> =
        withContext(Dispatchers.IO) {
            val token = providedApiCode?.trim() ?: apiCode
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(Exception("No hay clave de API guardada para DuckDuckGo"))
            }

            try {
                val url = URL(DUCK_API_URL)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                    doOutput = true
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                connection.outputStream.use { it.write(ByteArray(0)) }

                val responseCode = connection.responseCode
                if (responseCode in 200..299) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(responseText)
                    val address = json.optString("address")
                    if (address.isNotEmpty()) {
                        Result.success("$address@duck.com")
                    } else {
                        Result.failure(Exception("Respuesta inesperada de DuckDuckGo"))
                    }
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() }
                    val message = if (!errorText.isNullOrBlank()) {
                        runCatching { JSONObject(errorText).optString("error") }.getOrNull()
                            ?: errorText
                    } else {
                        "DuckDuckGo respondió $responseCode"
                    }
                    Result.failure(Exception(message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
