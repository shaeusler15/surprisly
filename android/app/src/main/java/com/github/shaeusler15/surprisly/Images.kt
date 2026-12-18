package com.github.shaeusler15.surprisly

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import java.io.File
import kotlin.math.max

/**
 * Local image handling: picked photos are copied into internal storage,
 * rotated per EXIF and compressed to max 1600 px JPEG. That keeps the
 * app data, backups and HTML exports (base64-embedded) reasonably small.
 */
object Images {

    private const val MAX_DIMENSION_PX = 1600
    private const val JPEG_QUALITY = 85

    /**
     * Imports the image behind [uri] for [cardId] and returns the stored
     * file name (relative to filesDir/images). Throws with a readable
     * message when the image cannot be read or decoded.
     * Call from a background dispatcher.
     *
     * The content stream is read exactly once into a temp file: some
     * gallery/photo-picker providers (seen on Honor devices) do not
     * hand out the same stream multiple times.
     */
    fun importImage(context: Context, uri: Uri, cardId: String): String {
        val temp = File(context.cacheDir, "import-$cardId.tmp")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Das Bild konnte nicht geöffnet werden.")
            input.use { stream ->
                temp.outputStream().use { output -> stream.copyTo(output) }
            }
            if (temp.length() == 0L) {
                throw IllegalStateException("Das ausgewählte Bild ist leer.")
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(temp.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IllegalStateException(
                    "Das Bildformat wird nicht unterstützt " +
                        "(${bounds.outMimeType ?: "unbekannt"}).",
                )
            }

            var sampleSize = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sampleSize * 2) >= MAX_DIMENSION_PX) {
                sampleSize *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            var bitmap = BitmapFactory.decodeFile(temp.absolutePath, options)
                ?: throw IllegalStateException("Das Bild konnte nicht dekodiert werden.")

            bitmap = rotatePerExif(temp, bitmap)
            bitmap = scaleDown(bitmap)

            val fileName = "$cardId.jpg"
            val target = Storage.imageFile(context, fileName)
            val written = target.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            }
            if (!written || target.length() == 0L) {
                throw IllegalStateException("Das Bild konnte nicht gespeichert werden.")
            }
            return fileName
        } finally {
            temp.delete()
        }
    }

    fun loadBitmap(context: Context, fileName: String): Bitmap? {
        val file = Storage.imageFile(context, fileName)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    /** data: URI for embedding the image into the exported HTML file. */
    fun dataUri(context: Context, fileName: String): String? {
        val file: File = Storage.imageFile(context, fileName)
        if (!file.exists()) return null
        val encoded = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        return "data:image/jpeg;base64,$encoded"
    }

    /** Map of card id -> data URI for all image cards of a surprise. */
    fun dataUrisFor(context: Context, surprise: Surprise): Map<String, String> =
        surprise.cards.mapNotNull { card ->
            val fileName = card.imageUri ?: return@mapNotNull null
            dataUri(context, fileName)?.let { card.id to it }
        }.toMap()

    private fun rotatePerExif(file: File, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrNull() ?: return bitmap

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDown(bitmap: Bitmap): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= MAX_DIMENSION_PX) return bitmap
        val factor = MAX_DIMENSION_PX.toFloat() / longest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * factor).toInt().coerceAtLeast(1),
            (bitmap.height * factor).toInt().coerceAtLeast(1),
            true,
        )
    }
}
