package com.aquastub.ntscrt

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NtscrtApp() }
    }
}

@Composable
private fun NtscrtApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var source by remember { mutableStateOf<Bitmap?>(null) }
    var sourceName by remember { mutableStateOf("No image selected") }
    var selectedStage by remember { mutableStateOf("NTSC") }
    var intensity by remember { mutableFloatStateOf(0.55f) }
    var loading by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            loading = true
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }
                source = decoded
                sourceName = uri.lastPathSegment?.substringAfterLast('/') ?: "Imported image"
                loading = false
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFB5C8FF),
        background = Color(0xFF0B0D12),
        surface = Color(0xFF171A22),
        surfaceVariant = Color(0xFF242936)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("NTSCRT", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                        Text("Analog video laboratory", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("0.1.0", color = MaterialTheme.colorScheme.primary)
                }
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF11151D))
                ) {
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(Color(0xFF080A0F)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (source != null) {
                            Image(source!!.asImageBitmap(), "Imported source image", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("▧", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.displayLarge)
                                Text(if (loading) "Loading image…" else "Your preview appears here")
                                Text("Import an image to begin", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { picker.launch(arrayOf("image/*")) }, modifier = Modifier.weight(1f)) { Text("Import image") }
                    OutlinedButton(onClick = { source = null; sourceName = "No image selected" }, enabled = source != null) { Text("Clear") }
                }
                Text(sourceName, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Text("PROCESSING STAGES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Digital", "NTSC", "VCR", "Glitch", "CRT").forEach { stage ->
                        val active = selectedStage == stage
                        OutlinedButton(
                            onClick = { selectedStage = stage },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 1.dp, vertical = 10.dp)
                        ) { Text(stage, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("$selectedStage controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Intensity", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(value = intensity, onValueChange = { intensity = it })
                        Text("${(intensity * 100).toInt()}%", color = MaterialTheme.colorScheme.primary)
                        Text(
                            "The Android interface is being brought up first. The native NTSCRT rendering engine is not connected yet, so these controls do not alter the preview.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF20212A))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ENGINE STATUS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        Text("Android UI foundation ready")
                        Text("Rust / GPU processing integration pending", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
