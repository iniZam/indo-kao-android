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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.indo_kao.network.ApiService
import com.example.indo_kao.network.TranslationRequest
import com.example.indo_kao.ui.theme.IndokaoTheme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val recorder by lazy { AudioRecorder(applicationContext) }
    private var speechToTextManager: SpeechToTextManager? = null
    private var ttsManager: TtsManager? = null
    private var audioFile: File? = null

    // Fungsi untuk membuat ApiService secara dinamis berdasarkan IP
    private fun getApiService(ip: String): ApiService {
        return Retrofit.Builder()
            .baseUrl("http://$ip:8000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var transcribedText by remember { mutableStateOf("") }
            var translatedText by remember { mutableStateOf("") }
            var selectedLanguage by remember { mutableStateOf("pagu") }
            var serverIp by remember { mutableStateOf("192.168.10.192") }
            var isProcessing by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            // Initialize Managers
            speechToTextManager = remember {
                SpeechToTextManager(
                    context = applicationContext,
                    onResult = { text ->
                        transcribedText = text
                    },
                    onError = { /* Handle error */ }
                )
            }

            ttsManager = remember { TtsManager(applicationContext) }

            IndokaoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TranslatorScreen(
                        modifier = Modifier.padding(innerPadding),
                        transcribedText = transcribedText,
                        translatedText = translatedText,
                        selectedLanguage = selectedLanguage,
                        isProcessing = isProcessing,
                        serverIp = serverIp,
                        onIpChange = { serverIp = it },
                        onLanguageChange = { selectedLanguage = it },
                        onTextChange = { transcribedText = it },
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
                            
                            if (transcribedText.isNotEmpty()) {
                                isProcessing = true
                                scope.launch {
                                    try {
                                        val request = TranslationRequest(
                                            teks = transcribedText,
                                            bahasa_tujuan = selectedLanguage.lowercase()
                                        )

                                        val response = getApiService(serverIp).translateText(request)
                                        if (response.isSuccessful) {
                                            translatedText = response.body()?.teks_terjemahan ?: "Error: Kosong"
                                        } else {
                                            translatedText = "Error: ${response.code()}"
                                        }
                                    } catch (e: Exception) {
                                        translatedText = "Error: ${e.message}"
                                    } finally {
                                        isProcessing = false
                                    }
                                }
                            }
                        },
                        onPlayTts = {
                            ttsManager?.speak(translatedText, Locale.getDefault())
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechToTextManager?.release()
        ttsManager?.release()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    modifier: Modifier = Modifier,
    transcribedText: String,
    translatedText: String,
    selectedLanguage: String,
    isProcessing: Boolean,
    serverIp: String,
    onIpChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayTts: () -> Unit
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var tempIp by remember { mutableStateOf(serverIp) }
    val languages = listOf("pagu", "modole", "towiliko")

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

        Spacer(modifier = Modifier.height(16.dp))

        // IP Configuration
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = tempIp,
                onValueChange = { tempIp = it },
                modifier = Modifier.weight(1f),
                label = { Text("Server IP Address") },
                textStyle = MaterialTheme.typography.bodySmall,
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { 
                onIpChange(tempIp)
                Toast.makeText(context, "IP Updated: $tempIp", Toast.LENGTH_SHORT).show()
            }) {
                Text("Set")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Language Selection Dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedLanguage.uppercase(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Pilih Bahasa Tujuan") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                languages.forEach { language ->
                    DropdownMenuItem(
                        text = { Text(language.uppercase()) },
                        onClick = {
                            onLanguageChange(language)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Area
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = transcribedText,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                label = { Text("Bahasa Indonesia") },
                placeholder = { Text("Ucapkan sesuatu...") }
            )
            
            Spacer(modifier = Modifier.width(8.dp))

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
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = "Record",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Output Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedLanguage.uppercase()} (Hasil Terjemahan)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                
                if (translatedText.isNotEmpty() && !isProcessing) {
                    IconButton(onClick = onPlayTts) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read aloud",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = if (translatedText.isEmpty()) "Hasil terjemahan akan muncul di sini..." else translatedText,
                    fontSize = 18.sp,
                    color = if (translatedText.isEmpty()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                if (translatedText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onPlayTts,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Dengarkan")
                    }
                }
            }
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
            selectedLanguage = "pagu",
            isProcessing = false,
            serverIp = "192.168.1.1",
            onIpChange = {},
            onLanguageChange = {},
            onTextChange = {},
            onStartRecording = {},
            onStopRecording = {},
            onPlayTts = {}
        )
    }
}
