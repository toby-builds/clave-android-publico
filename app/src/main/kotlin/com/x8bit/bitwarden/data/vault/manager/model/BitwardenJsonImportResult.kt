package com.x8bit.bitwarden.data.vault.manager.model

/**
 * Clave: resultado de importar un archivo JSON de Bitwarden.
 */
sealed class BitwardenJsonImportResult {

    /**
     * Se importaron elementos.
     *
     * @property itemCount Cuantos elementos se crearon.
     */
    data class Success(val itemCount: Int) : BitwardenJsonImportResult()

    /**
     * No habia nada que importar en el archivo.
     */
    data object NoItems : BitwardenJsonImportResult()

    /**
     * Algo fallo leyendo o guardando.
     *
     * @property error El error.
     */
    data class Error(val error: Throwable?) : BitwardenJsonImportResult()
}
