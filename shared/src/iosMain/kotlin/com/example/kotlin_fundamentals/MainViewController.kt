package com.example.kotlin_fundamentals

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kotlin_fundamentals.security.IosSecurityStorage

fun MainViewController() = ComposeUIViewController { 
    val dummyIntents = object : NativePlatformIntents {
        override fun openDialer(phoneNumber: String) {
            println("iOS openDialer intentado: $phoneNumber")
        }
        override fun takePhoto(onResult: (ByteArray?) -> Unit) {
            println("iOS takePhoto intentado")
            onResult(null)
        }
    }
    
    App(
        securityStorage = IosSecurityStorage(),
        nativeIntents = dummyIntents
    ) 
}
