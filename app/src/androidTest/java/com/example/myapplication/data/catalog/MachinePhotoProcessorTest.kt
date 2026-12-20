package com.example.myapplication.data.catalog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(AndroidJUnit4::class)
class MachinePhotoProcessorTest {
    private val processor = AndroidMachinePhotoProcessor()
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun rotatesByExifScalesTo1280AndDropsMetadata() = runBlocking {
        val original = createJpeg(width = 2000, height = 1000)
        val file = File(context.cacheDir, "photo-exif-test.jpg")
        try {
            file.writeBytes(original)
            ExifInterface(file.absolutePath).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                setAttribute(ExifInterface.TAG_GPS_LATITUDE, "55/1,45/1,0/1")
                setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "N")
                setAttribute(ExifInterface.TAG_GPS_LONGITUDE, "37/1,36/1,0/1")
                setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, "E")
                saveAttributes()
            }

            val result = processor.process(file.readBytes()).getOrThrow()

            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(result, 0, result.size, options)
            assertEquals(640, options.outWidth)
            assertEquals(1280, options.outHeight)
            val exif = ExifInterface(ByteArrayInputStream(result))
            assertNull(exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE))
            assertFalse(
                "Результат не должен содержать EXIF-метаданные",
                String(result, Charsets.ISO_8859_1).contains("Exif"),
            )
        } finally {
            file.delete()
        }
    }

    @Test
    fun scalesLargeImageAndKeepsAspectRatio() = runBlocking {
        val result = processor.process(createJpeg(width = 3000, height = 1500)).getOrThrow()

        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(result, 0, result.size, options)
        assertEquals(1280, options.outWidth)
        assertEquals(640, options.outHeight)
        assertTrue(result.size <= 2 * 1024 * 1024)
    }

    @Test
    fun rejectsBrokenImage() = runBlocking {
        val result = processor.process(byteArrayOf(1, 2, 3, 4))

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.isNotBlank() == true)
    }

    @Test
    fun rejectsEmptyAndTooLargeInput() = runBlocking {
        assertTrue(processor.process(ByteArray(0)).isFailure)
        assertTrue(processor.process(ByteArray(20 * 1024 * 1024 + 1)).isFailure)
    }

    private fun createJpeg(width: Int, height: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(40, 90, 140))
        val paint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(width * 0.1f, height * 0.1f, width * 0.6f, height * 0.6f, paint)
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
        bitmap.recycle()
        return output.toByteArray()
    }
}
