package com.langlabs.jbrfamily.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

enum class ImageQuality(val maxDimension: Int, val jpegQuality: Int) {
    DATA_SAVER(960, 65),
    BALANCED(1440, 80),
    HIGH(2048, 92)
}

class MediaRepository(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    suspend fun compressImage(
        context: Context,
        sourceUri: Uri,
        quality: ImageQuality = ImageQuality.BALANCED
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: error("Gagal membuka gambar")
            val original = input.use { BitmapFactory.decodeStream(it) }
                ?: error("Format gambar tidak didukung")

            val ratio = minOf(
                quality.maxDimension.toFloat() / original.width.coerceAtLeast(1),
                quality.maxDimension.toFloat() / original.height.coerceAtLeast(1),
                1f
            )
            val targetW = (original.width * ratio).toInt().coerceAtLeast(1)
            val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(original, targetW, targetH, true)

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality.jpegQuality, out)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            out.toByteArray()
        }
    }

    suspend fun uploadGroupPhoto(
        groupId: String,
        uid: String,
        bytes: ByteArray,
        viewOnce: Boolean = false
    ): Result<Pair<String, String>> = runCatching {
        val fileId = "${UUID.randomUUID()}.jpg"
        val path = if (viewOnce) {
            "groups/$groupId/view_once/$uid/$fileId"
        } else {
            "groups/$groupId/media/$uid/$fileId"
        }
        val ref = storage.reference.child(path)
        ref.putBytes(bytes).await()
        val url = if (viewOnce) "" else ref.downloadUrl.await().toString()
        path to url
    }

    suspend fun uploadVoiceNote(
        groupId: String,
        uid: String,
        file: File
    ): Result<String> = runCatching {
        require(file.exists() && file.length() > 0L) { "File voice note kosong" }
        require(file.length() < 5L * 1024L * 1024L) { "Ukuran voice note melebihi 5 MB" }
        val path = "groups/$groupId/voice/$uid/${UUID.randomUUID()}.m4a"
        val ref = storage.reference.child(path)
        ref.putFile(Uri.fromFile(file)).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun saveImageToGallery(
        context: Context,
        bytes: ByteArray,
        displayName: String = "JBR_${System.currentTimeMillis()}.jpg"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/JBR Family")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: error("Gagal membuat entri galeri")

            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                ?: error("Gagal menulis file gambar")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        }
    }
}
