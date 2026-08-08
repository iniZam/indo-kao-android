package com.example.indo_kao

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.indo_kao.ui.theme.IndokaoTheme
import java.io.File

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.width

class MainActivity : ComponentActivity() {

    private val recorder by lazy { AudioRecorder(applicationContext) }
    private var speechToTextManager: SpeechToTextManager? = null
    private var translationManager: TranslationManager? = null
    private var audioFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var transcribedText by remember { mutableStateOf("") }
            var translatedText by remember { mutableStateOf("") }
            var downloadStatus by remember { mutableStateOf("") }

            // Initialize Managers
            speechToTextManager = remember {
                SpeechToTextManager(
                    context = applicationContext,
                    onResult = { text ->
                        transcribedText = text
                        translationManager?.translate(text)
                    },
                    onError = { /* Handle error */ }
                )
            }

            translationManager = remember {
                TranslationManager(
                    onResult = { translatedText = it },
                    onDownloadStatus = { downloadStatus = it }
                )
            }

            IndokaoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TranslatorScreen(
                        modifier = Modifier.padding(innerPadding),
                        transcribedText = transcribedText,
                        translatedText = translatedText,
                        downloadStatus = downloadStatus,
                        onTextChange = {
                            transcribedText = it
                            translationManager?.translate(it)
                        },
                        onStartRecording = {
                            val file = File(cacheDir, "recording.mp4")
                            recorder.start(file)
                            audioFile = file
                            transcribedText = ""
                            translatedText = ""
                            speechToTextManager?.start()
                        },
                        onStopRecording = {
                            recorder.stop()
                            speechToTextManager?.stop()
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechToTextManager?.release()
        translationManager?.close()
    }
}

@Composable
fun TranslatorScreen(
    modifier: Modifier = Modifier,
    transcribedText: String,
    translatedText: String,
    downloadStatus: String,
    onTextChange: (String) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                isRecording = true
                onStartRecording()
            } else {
                Toast.makeText(context, "Izin mikrofon ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Voice Translator",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Language status
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (downloadStatus != "Bahasa siap" && downloadStatus.isNotEmpty()) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = downloadStatus, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Area
        OutlinedTextField(
            value = transcribedText,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Bahasa Indonesia") },
            placeholder = { Text("Ucapkan atau ketik sesuatu...") },
            trailingIcon = {
                Button(
                    onClick = {
                        if (isRecording) {
                            isRecording = false
                            onStopRecording()
                        } else {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                isRecording = true
                                onStartRecording()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.padding(end = 8.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Record",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Output Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = "English (Translation)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (translatedText.isEmpty()) "Translation will appear here..." else translatedText,
                fontSize = 18.sp,
                color = if (translatedText.isEmpty()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TranslatorPreview() {
    IndokaoTheme {
        TranslatorScreen(
            transcribedText = "Halo, selamat pagi",
            translatedText = "Hello, good morning",
            downloadStatus = "Bahasa siap",
            onTextChange = {},
            onStartRecording = {},
            onStopRecording = {}
        )
    }
}