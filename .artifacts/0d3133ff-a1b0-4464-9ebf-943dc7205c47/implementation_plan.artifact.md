# Implementasi Fitur Penerjemahan Suara via API & Text-to-Speech

Rencana ini bertujuan untuk memodifikasi alur aplikasi agar mendukung pemilihan bahasa target (PAGU, MODOLE, TOWILIKO), mengirim data rekaman dan teks ke API eksternal, serta menambahkan fitur pembaca suara (Text-to-Speech) untuk hasil terjemahan.

## User Review Required

> [!IMPORTANT]
> Saya membutuhkan informasi berikut untuk menghubungkan aplikasi ke server:
> 1. **URL API Endpoint**: Alamat server yang akan menerima data.
> 2. **Struktur Respons API**: Bagaimana format JSON yang dikembalikan oleh server (contoh: `{"translated_text": "..."}`).
> 3. **Autentikasi**: Apakah API memerlukan API Key atau Token?

## Proposed Changes

### [Dependencies]

#### [MODIFY] [libs.versions.toml](file:///D:/kerjaan joki skripsi/indo-kao/gradle/libs.versions.toml)
- Menambahkan library **Retrofit**, **OkHttp**, dan **Gson** untuk komunikasi API.

#### [MODIFY] [build.gradle.kts](file:///D:/kerjaan joki skripsi/indo-kao/app/build.gradle.kts)
- Mengimplementasikan dependensi networking yang baru ditambahkan.

### [Logic]

#### [NEW] [ApiService.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/network/ApiService.kt)
- Mendefinisikan interface Retrofit untuk pengiriman data (Multipart: Audio File + Text + Target Language).

#### [NEW] [TtsManager.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/TtsManager.kt)
- Helper untuk mengelola `android.speech.tts.TextToSpeech` guna membacakan hasil terjemahan.

#### [MODIFY] [MainActivity.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/MainActivity.kt)
- Memperbarui UI:
    - Menambahkan **Dropdown Menu** untuk memilih Bahasa Tujuan (PAGU, MODOLE, TOWILIKO).
    - Menambahkan tombol **Play (Speaker)** di samping hasil terjemahan.
    - Menambahkan indikator loading saat menunggu respons API.
- Menghubungkan alur:
    1. Rekam Suara + Extract Text (Lokal).
    2. Kirim File Audio + Text + Bahasa ke API.
    3. Tampilkan hasil dari API.
    4. Klik tombol Speaker untuk membacakan hasil via TTS.

## Verification Plan

### Manual Verification
1. Pilih bahasa "PAGU".
2. Tekan tombol rekam dan ucapkan sesuatu.
3. Tunggu hingga proses pengiriman ke API selesai.
4. Pastikan teks hasil terjemahan muncul di layar.
5. Klik tombol speaker dan pastikan suara (TTS) membacakan teks tersebut.
