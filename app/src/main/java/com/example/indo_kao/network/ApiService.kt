package com.example.indo_kao.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @Multipart
    @POST("translate") // Ganti dengan endpoint asli nanti
    suspend fun translateVoice(
        @Part audio: MultipartBody.Part,
        @Part("text") text: RequestBody,
        @Part("target_language") targetLanguage: RequestBody
    ): Response<TranslationResponse>
}

data class TranslationResponse(
    val translated_text: String
)
