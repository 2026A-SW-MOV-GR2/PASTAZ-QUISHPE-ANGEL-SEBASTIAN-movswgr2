package com.example.kotlin_fundamentals.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

actual fun byteArrayToImageBitmap(byteArray: ByteArray): ImageBitmap? {
    return try {
        // iOS sí utiliza Skia internamente en KMP
        Image.makeFromEncoded(byteArray).toComposeImageBitmap()
    } catch (e: Exception) {
        null
    }
}
