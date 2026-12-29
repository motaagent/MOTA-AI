package com.motaagent.mota

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Base64
import java.io.ByteArrayOutputStream

/** A photo or file the user chose to send to the AI. */
data class Attachment(val name: String, val mime: String, val base64: String)

object Attachments {
    private const val MAX_BYTES = 4 * 1024 * 1024

    /** Returns null when the file type is unsupported, too big or unreadable. */
    fun read(context: Context, uri: Uri): Attachment? = runCatching {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "file"
        val mime = resolver.getType(uri).orEmpty()
        when {
            mime.startsWith("image/") -> {
                // Shrinking keeps memory and mobile data low.
                val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                    val largest = maxOf(info.size.width, info.size.height)
                    if (largest > 1280) decoder.setTargetSampleSize((largest + 1279) / 1280)
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                Attachment(name, "image/jpeg", encode(out.toByteArray()))
            }
            mime == "application/pdf" || mime.startsWith("text/") -> {
                val bytes = resolver.openInputStream(uri)!!.use { input ->
                    val out = ByteArrayOutputStream()
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        out.write(buffer, 0, count)
                        check(out.size() <= MAX_BYTES)
                    }
                    out.toByteArray()
                }
                Attachment(name, if (mime == "application/pdf") mime else "text/plain", encode(bytes))
            }
            else -> null
        }
    }.getOrNull()

    /** The newest photo in the gallery; needs the photo permission. */
    fun latestPhoto(context: Context): Uri? = runCatching {
        val images = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        context.contentResolver.query(
            images, arrayOf(MediaStore.Images.Media._ID), null, null,
            MediaStore.Images.Media.DATE_ADDED + " DESC"
        )?.use { if (it.moveToFirst()) ContentUris.withAppendedId(images, it.getLong(0)) else null }
    }.getOrNull()

    /** A screen picture, shrunk for the AI. */
    fun fromBitmap(picture: Bitmap): Attachment {
        val scale = minOf(1f, 1280f / maxOf(picture.width, picture.height))
        val small = Bitmap.createScaledBitmap(picture, (picture.width * scale).toInt(), (picture.height * scale).toInt(), true)
        val out = ByteArrayOutputStream()
        small.compress(Bitmap.CompressFormat.JPEG, 75, out)
        return Attachment("screen.jpg", "image/jpeg", encode(out.toByteArray()))
    }

    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
}
