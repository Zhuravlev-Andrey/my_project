package com.example.myapplication.data.catalog

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import com.example.myapplication.domain.catalog.MachinePhotoProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class AndroidMachinePhotoProcessor : MachinePhotoProcessor {
    override suspend fun process(raw: ByteArray): Result<ByteArray> =
        withContext(Dispatchers.Default) {
            runCatching { processInternal(raw) }
                .recoverCatching { error ->
                    val message = error.message?.takeIf { it.isNotBlank() }
                        ?: "Не удалось обработать изображение"
                    throw IllegalArgumentException(message)
                }
        }

    private fun processInternal(raw: ByteArray): ByteArray {
        require(raw.isNotEmpty()) { "Изображение пустое" }
        require(raw.size <= MAX_INPUT_BYTES) { "Изображение больше 20 МБ" }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Не удалось распознать изображение"
        }

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(raw, 0, raw.size, options)
            ?: throw IllegalArgumentException("Не удалось распознать изображение")

        val orientation = readOrientation(raw)
        val oriented = applyOrientation(decoded, orientation)
        val scaled = scaleToMaxSide(oriented, MAX_OUTPUT_SIDE)
        if (scaled !== oriented) {
            oriented.recycle()
        }

        val output = ByteArrayOutputStream()
        if (!scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
            scaled.recycle()
            throw IllegalArgumentException("Не удалось сохранить изображение")
        }
        scaled.recycle()
        val result = output.toByteArray()
        require(result.size <= MAX_OUTPUT_BYTES) { "Изображение слишком большое после сжатия" }
        return result
    }

    private fun calculateInSampleSize(width: Int, height: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= MAX_OUTPUT_SIDE) {
            sample *= 2
        }
        return sample
    }

    private fun readOrientation(raw: ByteArray): Int = runCatching {
        ExifInterface(ByteArrayInputStream(raw))
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return bitmap
        }
        val transformed = Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true,
        )
        if (transformed !== bitmap) bitmap.recycle()
        return transformed
    }

    private fun scaleToMaxSide(bitmap: Bitmap, maxSide: Int): Bitmap {
        val longSide = maxOf(bitmap.width, bitmap.height)
        if (longSide <= maxSide) return bitmap
        val scale = maxSide.toDouble() / longSide.toDouble()
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private companion object {
        const val MAX_INPUT_BYTES = 20 * 1024 * 1024
        const val MAX_OUTPUT_BYTES = 2 * 1024 * 1024
        const val MAX_OUTPUT_SIDE = 1280
        const val JPEG_QUALITY = 80
    }
}