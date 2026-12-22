package com.x8bit.bitwarden.ui.vault.feature.item.icon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda y limpia iconos personalizados por entrada en almacenamiento interno privado.
 * Ruta: <filesDir>/entry_icons/<cipherId>.jpg (no se borra con "vaciar caché" del sistema).
 */
@Singleton
class EntryCustomIconStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val iconsDir: File by lazy {
        File(context.filesDir, "entry_icons").apply { mkdirs() }
    }

    fun fileForCipher(cipherId: String): File = File(iconsDir, "$cipherId.jpg")

    fun saveFromGallery(cipherId: String, sourceUri: Uri): Result<String> = runCatching {
        val target = fileForCipher(cipherId)
        val temp = File(iconsDir, "$cipherId.tmp")

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            val bitmap = BitmapFactory.decodeStream(input)
                ?: error("No se pudo decodificar la imagen seleccionada")
            FileOutputStream(temp).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                out.flush()
            }
            bitmap.recycle()
        } ?: error("No se pudo abrir el URI de galería")

        if (target.exists() && !target.delete()) {
            error("No se pudo reemplazar el icono anterior")
        }
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        target.absolutePath
    }

    fun deleteForCipher(cipherId: String): Boolean {
        val target = fileForCipher(cipherId)
        return if (target.exists()) target.delete() else true
    }

    fun pruneOrphans(activeCipherIds: Set<String>) {
        iconsDir.listFiles()?.forEach { file ->
            val id = file.nameWithoutExtension
            if (file.extension == "jpg" && id !in activeCipherIds) {
                file.delete()
            }
        }
    }
}

