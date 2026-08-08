# Implementasi Fitur Voice Translation (Indonesia -> Inggris)

Tujuannya adalah menambahkan fitur terjemahan otomatis. Aplikasi akan menerima input suara, mengubahnya menjadi teks, menuliskannya ke kotak input, lalu menerjemahkannya ke Bahasa Inggris.

## User Review Required

> [!IMPORTANT]
> Fitur ini menggunakan **Google ML Kit Translation**.
> - Saat pertama kali dijalankan, aplikasi akan mengunduh model bahasa (Indo & Inggris) secara otomatis (membutuhkan koneksi internet sekitar ~30MB).
> - Setelah model terunduh, penerjemahan dapat dilakukan secara **offline**.

## Proposed Changes

### [Dependencies]

#### [MODIFY] [libs.versions.toml](file:///D:/kerjaan joki skripsi/indo-kao/gradle/libs.versions.toml)
- Menambahkan library `com.google.mlkit:translate`.

#### [MODIFY] [build.gradle.kts](file:///D:/kerjaan joki skripsi/indo-kao/app/build.gradle.kts)
- Mengimplementasikan library translation.

### [Logic]

#### [NEW] [TranslationManager.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/TranslationManager.kt)
- Membuat helper untuk mengelola proses terjemahan dari Bahasa Indonesia ke Bahasa Inggris menggunakan ML Kit.
- Menangani pengecekan dan pengunduhan model bahasa.

#### [MODIFY] [MainActivity.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/MainActivity.kt)
- Memperbarui UI:
    - Menambahkan `OutlinedTextField` untuk menampung teks hasil suara.
    - Meletakkan tombol rekam di samping/dalam kotak input.
    - Menambahkan area tampilan untuk "Translated Text" (Bahasa Inggris).
- Menghubungkan alur:
    1. Input Suara -> Teks (di kotak input).
    2. Teks (di kotak input) -> Terjemahan Otomatis.

## Verification Plan

### Manual Verification
1. Buka aplikasi.
2. Tunggu indikator pengunduhan model bahasa selesai (jika baru pertama kali).
3. Klik tombol mikrofon di samping kotak input.
4. Ucapkan kalimat dalam Bahasa Indonesia.
5. Pastikan teks muncul di kotak input dan terjemahan bahasa Inggris muncul di bawahnya secara otomatis.
6. Coba ketik secara manual di kotak input dan pastikan terjemahan juga terupdate.
