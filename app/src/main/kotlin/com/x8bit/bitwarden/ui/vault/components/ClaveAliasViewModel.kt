package com.x8bit.bitwarden.ui.vault.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x8bit.bitwarden.data.clave.alias.DuckDuckGoClient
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
                apiCodeField = "",
                error = null,
                createdAlias = null,
            )
        }
        if (service == AliasService.SIMPLE_LOGIN) {
            refreshCounter()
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
                .getAliasCounter()
                .onSuccess { counter ->
                    _state.update { it.copy(hasApiCode = true, counter = counter) }
                }
                .onFailure {
                    _state.update { it.copy(hasApiCode = true, counter = null) }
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
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, error = error.message)
                    }
                }
        }
    }

    /**
     * Guarda el texto que se escribe en el campo de la clave.
     */
    fun updateApiCodeField(value: String) {
        _state.update { it.copy(apiCodeField = value) }
    }

    /**
     * Comprueba la clave escrita para el servicio actual y, si vale, la guarda.
     */
    fun saveApiCode() {
        val code = _state.value.apiCodeField.trim()
        if (code.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (_state.value.service) {
                AliasService.SIMPLE_LOGIN -> {
                    simpleLoginClient
                        .getUserInfo(apiCode = code)
                        .onSuccess {
                            simpleLoginClient.saveApiCode(code)
                            _state.update {
                                it.copy(hasApiCode = true, isLoading = false, apiCodeField = "")
                            }
                            refreshCounter()
                            loadOptions()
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
