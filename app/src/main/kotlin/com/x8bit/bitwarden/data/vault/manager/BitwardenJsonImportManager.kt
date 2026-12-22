package com.x8bit.bitwarden.data.vault.manager

import com.x8bit.bitwarden.data.vault.manager.model.BitwardenJsonImportResult

/**
 * Clave: importa un archivo JSON de Bitwarden (sin cifrar) a la boveda, sin pasar por la web.
 */
interface BitwardenJsonImportManager {

    /**
     * Lee el contenido del archivo y crea las carpetas y los elementos que traiga.
     *
     * @param payload El contenido del archivo, tal cual.
     */
    suspend fun importJson(payload: String): BitwardenJsonImportResult
}
