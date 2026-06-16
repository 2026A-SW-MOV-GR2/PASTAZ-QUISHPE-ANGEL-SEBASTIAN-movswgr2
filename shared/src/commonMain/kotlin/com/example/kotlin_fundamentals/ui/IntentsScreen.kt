package com.example.kotlin_fundamentals.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.example.kotlin_fundamentals.NativePlatformIntents

@Composable
fun IntentsScreen(
    nativeIntents: NativePlatformIntents,
    incomingText: String?,
    incomingImage: ByteArray?
) {
    var phoneNumber by remember { mutableStateOf("") }
    var takenPhotoBytes by remember { mutableStateOf<ByteArray?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Sección A: Acciones Salientes
        Text("Sección A: Acciones Salientes", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Número de teléfono") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { nativeIntents.openDialer(phoneNumber) }) {
                Text("Llamar")
            }
            Button(onClick = { 
                nativeIntents.takePhoto { bytes -> takenPhotoBytes = bytes } 
            }) {
                Text("Tomar Foto")
            }
        }
        
        takenPhotoBytes?.let { bytes ->
            Spacer(modifier = Modifier.height(8.dp))
            val bitmap: ImageBitmap? = byteArrayToImageBitmap(bytes)
            bitmap?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Foto tomada",
                    modifier = Modifier.size(150.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        // Sección B: Acciones Entrantes
        Text("Sección B: Acciones Entrantes", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Estado: Esperando datos...")
        Spacer(modifier = Modifier.height(8.dp))
        
        if (incomingText != null) {
            Text("Texto entrante: $incomingText")
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        if (incomingImage != null) {
            val incomingBitmap: ImageBitmap? = byteArrayToImageBitmap(incomingImage)
            
            incomingBitmap?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Imagen entrante",
                    modifier = Modifier.size(150.dp)
                )
            }
        }
    }
}
