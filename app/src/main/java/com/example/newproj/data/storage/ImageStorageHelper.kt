package com.example.newproj.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Copies user-selected images into app-private internal storage so file paths
 * persisted in SQLite remain valid across app restarts without gallery permission issues.
 */
class ImageStorageHelper(private val context: Context) {

    private val imagesDir: File
        get() = File(context.filesDir, "wish_images").apply {
            if (!exists()) mkdirs()
        }

    fun copyUriToInternalStorage(uri: Uri): String? {
        return runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)

            val maxDim = 960
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return null

            val outFile = File(imagesDir, "wish_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun deleteFileIfOwned(path: String) {
        if (path.isBlank()) return
        val file = File(path)
        if (file.exists() && file.parentFile?.absolutePath == imagesDir.absolutePath) {
            file.delete()
        }
    }
}
