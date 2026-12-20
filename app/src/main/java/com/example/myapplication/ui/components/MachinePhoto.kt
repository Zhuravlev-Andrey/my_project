package com.example.myapplication.ui.components

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun rememberMachinePhotoBitmap(jpeg: ByteArray?, maxSidePx: Int): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = jpeg,
        key2 = maxSidePx,
    ) {
        value = if (jpeg == null || maxSidePx <= 0) {
            null
        } else {
            withContext(Dispatchers.Default) { decodeJpeg(jpeg, maxSidePx) }
        }
    }
    return bitmap
}

private fun decodeJpeg(jpeg: ByteArray, maxSidePx: Int): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val longSide = maxOf(bounds.outWidth, bounds.outHeight)
    var sampleSize = 1
    while (longSide / (sampleSize * 2) >= maxSidePx) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, options)?.asImageBitmap()
}
