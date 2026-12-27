package com.ariseos.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object MealPhotoStorage {
    private const val DIR_NAME = "meal_photos"

    private fun photoDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /** Creates an empty JPEG file inside app-private storage and returns (absolutePath, contentUri). */
    fun createCaptureTarget(context: Context): Pair<String, Uri> {
        val file = File(photoDir(context), "meal_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file.absolutePath to uri
    }

    /** Copies an externally picked image URI into app-private meal_photos/ storage and returns its file path. */
    fun importFromUri(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dest = File(photoDir(context), "meal_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (dest.length() == 0L) {
                dest.delete()
                null
            } else {
                dest.absolutePath
            }
        }.getOrNull()
    }

    fun deleteIfOwned(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            val ownedRoot = photoDir(context).canonicalPath
            if (file.exists() && file.canonicalPath.startsWith(ownedRoot)) {
                file.delete()
            }
        }
    }

    fun decodeSampledBitmap(path: String?, maxDimensionPx: Int = 960): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var sample = 1
            while ((srcW / sample) > maxDimensionPx * 2 || (srcH / sample) > maxDimensionPx * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeFile(path, opts) ?: return null

            val maxSide = maxOf(decoded.width, decoded.height)
            if (maxSide > maxDimensionPx) {
                val scale = maxDimensionPx.toFloat() / maxSide.toFloat()
                val matrix = Matrix().apply { postScale(scale, scale) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            } else {
                decoded
            }
        }.getOrNull()
    }
}
