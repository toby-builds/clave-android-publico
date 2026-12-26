package com.x8bit.bitwarden.ui.vault.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x8bit.bitwarden.data.clave.alias.DuckDuckGoClient
import com.x8bit.bitwarden.data.clave.alias.SimpleLoginAlias
import com.x8bit.bitwarden.data.clave.alias.SimpleLoginAliasQuota
import com.x8bit.bitwarden.data.clave.alias.SimpleLoginApiException
import com.x8bit.bitwarden.data.clave.alias.SimpleLoginClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Servicio de alias disponible en Clave.
 */
enum class AliasService(val displayName: String) {
    SIMPLE_LOGIN("SimpleLogin"),
    DUCK_DUCKGO("DuckDuckGo"),
}

/**
 * Un sufijo que se puede elegir al crear un alias.
 */
data class ClaveAliasSuffix(
    val label: String,
    val signedSuffix: String,
)

/**
 * Estado de la hoja de alias.
 */
data class ClaveAliasState(
    val service: AliasService = AliasService.SIMPLE_LOGIN,
    val hasApiCode: Boolean = false,
    val counter: String? = null,
    val aliases: List<SimpleLoginAlias> = emptyList(),
    val quota: SimpleLoginAliasQuota? = null,
    val isRefreshingAliases: Boolean = false,
    val aliasListError: String? = null,
    val successMessage: String? = null,
    val apiCodeField: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val prefix: String = "",
    val suffixes: List<ClaveAliasSuffix> = emptyList(),
    val selectedSuffixIndex: Int = 0,
    val canCreate: Boolean = true,
    val createdAlias: String? = null,
)

/**
 * Clave: contador y creación de alias de SimpleLogin y DuckDuckGo dentro de la app.
 */
@HiltViewModel
class ClaveAliasViewModel @Inject constructor(
    private val simpleLoginClient: SimpleLoginClient,
    private val duckDuckGoClient: DuckDuckGoClient,
) : ViewModel() {

    private val _state: MutableStateFlow<ClaveAliasState> = MutableStateFlow(
        ClaveAliasState(
            service = AliasService.SIMPLE_LOGIN,
            hasApiCode = simpleLoginClient.hasApiCode,
        ),
    )

    /**
     * El estado de la hoja.
     */
    val state: StateFlow<ClaveAliasState> = _state.asStateFlow()

    /**
     * Cambia el servicio activo (SimpleLogin / DuckDuckGo).
     */
    fun selectService(service: AliasService) {
        if (_state.value.service == service) return
        val hasKey = when (service) {
            AliasService.SIMPLE_LOGIN -> simpleLoginClient.hasApiCode
            AliasService.DUCK_DUCKGO -> duckDuckGoClient.hasApiCode
        }
        _state.update {
            it.copy(
                service = service,
                hasApiCode = hasKey,
                counter = null,
                aliases = emptyList(),
                quota = null,
                isRefreshingAliases = false,
                aliasListError = null,
                successMessage = null,
                apiCodeField = "",
                error = null,
                createdAlias = null,
            )
        }
        if (service == AliasService.SIMPLE_LOGIN) {
            refreshCounter()
            refreshAliases()
            loadOptions()
        }
    }

    /**
     * Vuelve a pedir el contador de alias (solo SimpleLogin).
     */
    fun refreshCounter() {
        if (_state.value.service != AliasService.SIMPLE_LOGIN) {
            _state.update { it.copy(counter = null) }
            return
        }
        if (!simpleLoginClient.hasApiCode) {
            _state.update { it.copy(hasApiCode = false, counter = null) }
            return
        }
        viewModelScope.launch {
            simpleLoginClient
                .getAliasQuota()
                .onSuccess { quota ->
                    _state.update {
                        it.copy(
                            hasApiCode = true,
                            counter = quota.counterText,
                            quota = quota,
                            error = null,
                        )
                    }
                }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            counter = null,
                            quota = null,
                            hasApiCode = it.hasApiCode && !failure.isInvalidSimpleLoginKey(),
                            error = failure.simpleLoginKeyValidationMessage(),
                        )
                    }
                }
        }
    }

    /**
     * Carga todas las paginas de alias existentes desde SimpleLogin.
     */
    fun refreshAliases() {
        if (_state.value.service != AliasService.SIMPLE_LOGIN) return
        if (!simpleLoginClient.hasApiCode) {
            _state.update { it.copy(hasApiCode = false, aliases = emptyList(), isRefreshingAliases = false) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isRefreshingAliases = true, aliasListError = null) }
            simpleLoginClient
                .getAliases()
                .onSuccess { aliases ->
                    _state.update {
                        it.copy(
                            hasApiCode = true,
                            aliases = aliases,
                            isRefreshingAliases = false,
                            aliasListError = null,
                        )
                    }
                }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            hasApiCode = it.hasApiCode && !failure.isInvalidSimpleLoginKey(),
                            isRefreshingAliases = false,
                            aliasListError = failure.simpleLoginKeyValidationMessage(),
                        )
                    }
                }
        }
    }

    /**
     * Pide las opciones para crear un alias (solo SimpleLogin).
     */
    fun loadOptions() {
        if (_state.value.service != AliasService.SIMPLE_LOGIN || !simpleLoginClient.hasApiCode) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            simpleLoginClient
                .getAliasOptions()
                .onSuccess { options ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            prefix = it.prefix.ifBlank { options.prefixSuggestion },
                            suffixes = options.suffixes.map { suffix ->
                                ClaveAliasSuffix(
                                    label = suffix.suffix,
                                    signedSuffix = suffix.signedSuffix,
                                )
                            },
                            canCreate = options.canCreate,
                        )
                    }
                }
                .onFailure { failure ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasApiCode = it.hasApiCode && !failure.isInvalidSimpleLoginKey(),
                            error = failure.simpleLoginKeyValidationMessage(),
                        )
                    }
                }
        }
    }

    /**
     * Guarda el texto que se escribe en el campo de la clave.
     */
    fun updateApiCodeField(value: String) {
        _state.update { it.copy(apiCodeField = value, error = null, successMessage = null) }
    }

    /**
     * Comprueba la clave escrita para el servicio actual y, si vale, la guarda.
     */
    fun saveApiCode() {
        val code = _state.value.apiCodeField.trim()
        if (code.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, successMessage = null) }
            when (_state.value.service) {
                AliasService.SIMPLE_LOGIN -> {
                    simpleLoginClient
                        .getUserInfo(apiCode = code)
                        .onSuccess {
                            simpleLoginClient.saveApiCode(code)
                            _state.update {
                                it.copy(
                                    hasApiCode = true,
                                    isLoading = false,
                                    apiCodeField = "",
                                    error = null,
                                    successMessage = "Clave válida y guardada de forma cifrada en este dispositivo.",
                                )
                            }
                            refreshCounter()
                            refreshAliases()
                            loadOptions()
                        }
                        .onFailure { failure ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = failure.simpleLoginKeyValidationMessage(),
                                )
                            }
                        }
                }
                AliasService.DUCK_DUCKGO -> {
                    duckDuckGoClient
                        .createAlias(providedApiCode = code)
                        .onSuccess { email ->
                            duckDuckGoClient.saveApiCode(code)
                            _state.update {
                                it.copy(
                                    hasApiCode = true,
                                    isLoading = false,
                                    apiCodeField = "",
                                    createdAlias = email,
                                )
                            }
                        }
                        .onFailure { error ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Esa clave no vale: ${error.message ?: "sin detalle"}",
                                )
                            }
                        }
                }
            }
        }
    }

    /**
     * Cambia el prefijo del alias.
     */
    fun updatePrefix(value: String) {
        _state.update { it.copy(prefix = value) }
    }

    /**
     * Elige un sufijo.
     */
    fun selectSuffix(index: Int) {
        _state.update { it.copy(selectedSuffixIndex = index) }
    }

    /**
     * Crea un alias en el servicio seleccionado.
     */
    fun createAlias() {
        val current = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (current.service) {
                AliasService.SIMPLE_LOGIN -> {
                    val suffix = current.suffixes.getOrNull(current.selectedSuffixIndex) ?: return@launch
                    val prefix = current.prefix.trim()
                    if (prefix.isEmpty()) {
                        _state.update { it.copy(isLoading = false) }
                        return@launch
                    }
                    simpleLoginClient
                        .createAlias(prefix = prefix, signedSuffix = suffix.signedSuffix)
                        .onSuccess { email ->
                            _state.update { it.copy(isLoading = false, createdAlias = email) }
                            refreshCounter()
                            refreshAliases()
                        }
                        .onFailure { error ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = error.message ?: "No se pudo crear el alias",
                                )
                            }
                        }
                }
                AliasService.DUCK_DUCKGO -> {
                    duckDuckGoClient
                        .createAlias()
                        .onSuccess { email ->
                            _state.update { it.copy(isLoading = false, createdAlias = email) }
                        }
                        .onFailure { error ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = error.message ?: "No se pudo crear el alias en DuckDuckGo",
                                )
                            }
                        }
                }
            }
        }
    }

    /**
     * Borra el alias recien creado de la pantalla.
     */
    fun clearCreatedAlias() {
        _state.update { it.copy(createdAlias = null) }
    }
}

private fun Throwable.isInvalidSimpleLoginKey(): Boolean =
    this is SimpleLoginApiException && statusCode in setOf(401, 403)

private fun Throwable.simpleLoginKeyValidationMessage(): String = when {
    this is SimpleLoginApiException && statusCode in setOf(401, 403) ->
        "SimpleLogin rechazó la clave. Compruébala y vuelve a guardarla."
    this is SimpleLoginApiException ->
        "SimpleLogin respondió con un error. Intenta actualizar de nuevo."
    this is java.io.IOException ->
        "No se pudo conectar con SimpleLogin. Revisa internet e intenta de nuevo."
    else ->
        "No se pudo validar la clave con SimpleLogin. Intenta de nuevo."
}
