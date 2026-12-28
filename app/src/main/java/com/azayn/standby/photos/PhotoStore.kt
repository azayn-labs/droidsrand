package com.azayn.standby.photos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/** Shrunk copies in our own storage, so access never expires and originals are never touched. */
class PhotoStore(private val context: Context) {
    private val folder = File(context.filesDir, "photos")

    fun all(): List<File> = folder.listFiles { file -> file.extension == "jpg" }?.sortedBy { it.name }.orEmpty()

    /** Returns how many could be added. */
    suspend fun add(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        folder.mkdirs()
        uris.count { uri ->
            try {
                val bitmap = decode(ImageDecoder.createSource(context.contentResolver, uri))
                val part = File(folder, "${UUID.randomUUID()}.part")
                part.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
                part.renameTo(File(folder, part.nameWithoutExtension + ".jpg"))
            } catch (_: IOException) {
                false
            }
        }
    }

    suspend fun load(file: File): Bitmap? = withContext(Dispatchers.IO) {
        try {
            decode(ImageDecoder.createSource(file))
        } catch (_: IOException) {
            null
        }
    }

    fun clear() {
        folder.deleteRecursively()
    }

    private fun decode(source: ImageDecoder.Source): Bitmap =
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longSide = maxOf(info.size.width, info.size.height)
            if (longSide > LONG_SIDE) {
                val scale = LONG_SIDE.toFloat() / longSide
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1),
                )
            }
        }

    private companion object {
        const val LONG_SIDE = 2520
    }
}
