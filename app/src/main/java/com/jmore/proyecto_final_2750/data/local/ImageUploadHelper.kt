package com.jmore.proyecto_final_2750.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageUploadHelper {

    suspend fun uriABase64Comprimido(
        context: Context,
        uri: Uri,
        maxLadoPx: Int = 1024,
        calidadJpeg: Int = 75
    ): String? = withContext(Dispatchers.IO) {
        try {
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return@withContext null

            val escala = minOf(
                1f,
                maxLadoPx.toFloat() / maxOf(original.width, original.height).toFloat()
            )
            val anchoFinal = (original.width * escala).toInt().coerceAtLeast(1)
            val altoFinal = (original.height * escala).toInt().coerceAtLeast(1)

            val redimensionado = if (escala < 1f) {
                Bitmap.createScaledBitmap(original, anchoFinal, altoFinal, true)
            } else {
                original
            }

            val baos = ByteArrayOutputStream()
            redimensionado.compress(Bitmap.CompressFormat.JPEG, calidadJpeg, baos)
            val bytes = baos.toByteArray()

            if (redimensionado != original) redimensionado.recycle()
            original.recycle()

            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }
}