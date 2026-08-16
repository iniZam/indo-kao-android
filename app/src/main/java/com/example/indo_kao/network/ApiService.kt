package com.example.indo_kao.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/translate")
    suspend fun translateText(
        @Body request: TranslationRequest
    ): Response<TranslationResponse>
}

data class TranslationRequest(
    val teks: String,
    val bahasa_tujuan: String
)

data class TranslationResponse(
    val teks_asli: String,
    val teks_terjemahan: String,
    val status: String
)
