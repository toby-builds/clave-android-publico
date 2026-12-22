package com.x8bit.bitwarden.ui.vault.components

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Clave: puente para que el "+" de la barra de abajo abra la hoja de tipos en la pantalla de la
 * boveda, aunque el boton viva fuera de esa pantalla.
 */
object ClaveAddItemRelay {
    private val mutableEvents = MutableSharedFlow<Unit>(replay = 1, extraBufferCapacity = 1)

    /**
     * Eventos que piden abrir la hoja de tipos.
     */
    val events: SharedFlow<Unit> = mutableEvents.asSharedFlow()

    /**
     * Pide abrir la hoja de tipos.
     */
    fun requestAddItem() {
        mutableEvents.tryEmit(Unit)
    }

    /**
     * Borra el evento ya atendido para que no se repita al volver a la pantalla.
     */
    fun consume() {
        mutableEvents.resetReplayCache()
    }
}
