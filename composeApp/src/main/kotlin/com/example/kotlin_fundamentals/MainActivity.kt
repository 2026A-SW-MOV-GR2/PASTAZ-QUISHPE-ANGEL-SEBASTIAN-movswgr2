package com.example.kotlin_fundamentals

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kotlin_fundamentals.security.AndroidSecurityStorage
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {

    private var sharedText by mutableStateOf<String?>(null)
    private var sharedImage by mutableStateOf<ByteArray?>(null)

    private var pendingPhotoResult: ((ByteArray?) -> Unit)? = null

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            pendingPhotoResult?.invoke(stream.toByteArray())
        } else {
            pendingPhotoResult?.invoke(null)
        }
        pendingPhotoResult = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val securityStorage = AndroidSecurityStorage(this)

        handleIntent(intent)
        
        setContent {
            val nativeIntents = object : NativePlatformIntents {
                override fun openDialer(phoneNumber: String) {
                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$phoneNumber")
                    }
                    startActivity(dialIntent)
                }

                override fun takePhoto(onResult: (ByteArray?) -> Unit) {
                    pendingPhotoResult = onResult
                    takePhotoLauncher.launch(null)
                }
            }
            
            App(
                securityStorage = securityStorage,
                internalPath = applicationContext.filesDir.absolutePath,
                nativeIntents = nativeIntents,
                incomingText = sharedText,
                incomingImage = sharedImage
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val type = intent.type ?: return
            when {
                type.startsWith("text/") -> {
                    sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    sharedImage = null
                }
                type.startsWith("image/") -> {
                    val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                    if (uri != null) {
                        contentResolver.openInputStream(uri)?.use { inputStream ->
                            sharedImage = inputStream.readBytes()
                        }
                    } else {
                        sharedImage = null
                    }
                    sharedText = null
                }
            }
        }
    }
}
