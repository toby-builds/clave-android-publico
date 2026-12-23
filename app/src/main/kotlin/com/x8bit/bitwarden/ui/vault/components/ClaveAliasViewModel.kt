package com.x8bit.bitwarden.ui.vault.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.x8bit.bitwarden.data.clave.alias.SimpleLoginClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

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
 * Clave: contador y creacion de alias de SimpleLogin dentro de la app.
 */
@HiltViewModel
class ClaveAliasViewModel @Inject constructor(
    private val simpleLoginClient: SimpleLoginClient,
) : ViewModel() {

    private val _state: MutableStateFlow<ClaveAliasState> = MutableStateFlow(
        ClaveAliasState(hasApiCode = simpleLoginClient.hasApiCode),
    )

    /**
     * El estado de la hoja.
     */
    val state: StateFlow<ClaveAliasState> = _state.asStateFlow()

    /**
     * Vuelve a pedir el contador de alias.
     */
    fun refreshCounter() {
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
     * Pide las opciones para crear un alias.
     */
    fun loadOptions() {
        if (!simpleLoginClient.hasApiCode) return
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
     * Comprueba la clave escrita y, si vale, la guarda.
     */
    fun saveApiCode() {
        val code = _state.value.apiCodeField.trim()
        if (code.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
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
     * Crea el alias con el prefijo y el sufijo elegidos.
     */
    fun createAlias() {
        val current = _state.value
        val suffix = current.suffixes.getOrNull(current.selectedSuffixIndex) ?: return
        val prefix = current.prefix.trim()
        if (prefix.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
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
    }

    /**
     * Borra el alias recien creado de la pantalla.
     */
    fun clearCreatedAlias() {
        _state.update { it.copy(createdAlias = null) }
    }
}
