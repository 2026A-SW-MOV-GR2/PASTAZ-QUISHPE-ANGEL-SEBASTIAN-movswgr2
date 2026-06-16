package com.example.kotlin_fundamentals

interface NativePlatformIntents {
    fun openDialer(phoneNumber: String)
    fun takePhoto(onResult: (ByteArray?) -> Unit)
}
