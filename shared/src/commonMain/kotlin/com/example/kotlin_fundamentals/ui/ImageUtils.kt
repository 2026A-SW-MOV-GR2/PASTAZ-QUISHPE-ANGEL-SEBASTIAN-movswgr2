package com.example.kotlin_fundamentals.ui

import androidx.compose.ui.graphics.ImageBitmap

// Le decimos a KMP: "Confía en mí, cada plataforma te dará esta función"
expect fun byteArrayToImageBitmap(byteArray: ByteArray): ImageBitmap?
