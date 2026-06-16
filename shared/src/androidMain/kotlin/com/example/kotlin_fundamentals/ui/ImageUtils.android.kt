package com.example.kotlin_fundamentals.ui

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

actual fun byteArrayToImageBitmap(byteArray: ByteArray): ImageBitmap? {
    return try {
        // Android usa su BitmapFactory nativo
        BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
