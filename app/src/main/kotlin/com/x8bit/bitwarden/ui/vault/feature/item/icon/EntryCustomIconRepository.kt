// app/src/main/kotlin/com/x8bit/bitwarden/ui/vault/feature/item/icon/EntryCustomIconRepository.kt
package com.x8bit.bitwarden.ui.vault.feature.item.icon

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

sealed interface EntryIconSelection {
    data class CustomFile(val path: String) : EntryIconSelection
    data class BuiltIn(val key: String) : EntryIconSelection
}

@Singleton
class EntryCustomIconRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: EntryCustomIconStore,
) {
    private val prefs by lazy {
        context.getSharedPreferences("clave_entry_icons", Context.MODE_PRIVATE)
    }

    private val selectionsFlow = MutableStateFlow<Map<String, EntryIconSelection>>(emptyMap())
    val selections: StateFlow<Map<String, EntryIconSelection>> = selectionsFlow.asStateFlow()

    init {
        selectionsFlow.value = loadAllFromPrefs()
    }

    fun selectionFor(cipherId: String): EntryIconSelection? = selectionsFlow.value[cipherId]

    fun setFromGallery(cipherId: String, uri: Uri): Result<EntryIconSelection.CustomFile> =
        store.saveFromGallery(cipherId, uri).map { savedPath ->
            val selection = EntryIconSelection.CustomFile(savedPath)
            prefs.edit().putString(cipherId, "file:$savedPath").apply()
            selectionsFlow.update { it + (cipherId to selection) }
            selection
        }

    fun setBuiltIn(cipherId: String, key: String) {
        store.deleteForCipher(cipherId)
        val selection = EntryIconSelection.BuiltIn(key)
        prefs.edit().putString(cipherId, "builtin:$key").apply()
        selectionsFlow.update { it + (cipherId to selection) }
    }

    fun clearForCipher(cipherId: String) {
        store.deleteForCipher(cipherId)
        prefs.edit().remove(cipherId).apply()
        selectionsFlow.update { it - cipherId }
    }

    fun pruneOrphans(activeCipherIds: Set<String>) {
        store.pruneOrphans(activeCipherIds)
        val staleIds = prefs.all.keys.filter { it !in activeCipherIds }
        if (staleIds.isNotEmpty()) {
            val editor = prefs.edit()
            staleIds.forEach(editor::remove)
            editor.apply()
            selectionsFlow.update { current -> current.filterKeys { it in activeCipherIds } }
        }
    }

    private fun loadAllFromPrefs(): Map<String, EntryIconSelection> =
        prefs.all.mapNotNull { (cipherId, raw) ->
            val value = raw as? String ?: return@mapNotNull null
            when {
                value.startsWith("file:") -> {
                    val path = value.removePrefix("file:")
                    if (File(path).exists()) cipherId to EntryIconSelection.CustomFile(path) else null
                }
                value.startsWith("builtin:") -> {
                    val key = value.removePrefix("builtin:")
                    cipherId to EntryIconSelection.BuiltIn(key)
                }
                else -> null
            }
        }.toMap()
}

