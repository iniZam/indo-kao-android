package com.example.indo_kao

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationManager(
    private val onResult: (String) -> Unit,
    private val onDownloadStatus: (String) -> Unit
) {
    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.INDONESIAN)
        .setTargetLanguage(TranslateLanguage.ENGLISH)
        .build()

    private val translator: Translator = Translation.getClient(options)
    private var isModelDownloaded = false

    init {
        downloadModel()
    }

    private fun downloadModel() {
        onDownloadStatus("Memeriksa paket bahasa...")
        val conditions = DownloadConditions.Builder()
            .requireWifi()
            .build()
        
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                isModelDownloaded = true
                onDownloadStatus("Bahasa siap")
            }
            .addOnFailureListener {
                onDownloadStatus("Gagal mengunduh bahasa: ${it.message}")
            }
    }

    fun translate(text: String) {
        if (text.isBlank()) {
            onResult("")
            return
        }
        
        if (!isModelDownloaded) {
            onDownloadStatus("Menunggu unduhan bahasa...")
            return
        }

        translator.translate(text)
            .addOnSuccessListener { translatedText ->
                onResult(translatedText)
            }
            .addOnFailureListener {
                onResult("Error: ${it.message}")
            }
    }

    fun close() {
        translator.close()
    }
}
