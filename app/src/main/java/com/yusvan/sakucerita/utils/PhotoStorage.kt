
package com.yusvan.sakucerita.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object PhotoStorage {

    fun saveImage(context: Context, uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri)
        val extension = when (mimeType) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            else -> ".jpg"
        }

        val directory = File(context.filesDir, "memo_photos")

        if (!directory.exists()) {directory.mkdirs()}

        val imageFile = File(directory,"${UUID.randomUUID()}$extension")

        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) {
                "Tidak dapat membaca foto yang dipilih"
            }

            imageFile.outputStream().use 
            { 
                output -> input.copyTo(output)
            }
        }
        return imageFile.absolutePath
    }

    fun deleteImage(path: String?) {
        if (path.isNullOrBlank()) return
        val imageFile = File(path)
        if (imageFile.exists() && imageFile.isFile) {imageFile.delete()}
    }
}
