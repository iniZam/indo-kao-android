# Walkthrough - Voice Translator dengan API, Pilihan Bahasa, & TTS

Saya telah memperbarui aplikasi sesuai dengan permintaan Anda. Sekarang aplikasi mendukung pemilihan bahasa target khusus (PAGU, MODOLE, TOWILIKO), simulasi pengiriman ke API, dan fitur pembaca suara (Text-to-Speech).

## Perubahan Utama

1.  **Pemilihan Bahasa (Dropdown)**: Menambahkan menu dropdown di bagian atas untuk memilih bahasa tujuan: **PAGU**, **MODOLE**, atau **TOWILIKO**.
2.  **UI Kotak Input Baru**: Sesuai permintaan, kotak input teks kini berdampingan dengan tombol rekam mikrofon agar lebih ringkas.
3.  **Simulasi API (Dummy)**:
    -   Saat tombol stop ditekan, aplikasi akan memproses input (simulasi API call dengan delay 2 detik).
    -   Selama proses, akan muncul indikator loading (CircularProgressIndicator).
    -   Hasil terjemahan dummy akan menampilkan bahasa yang dipilih dan teks aslinya.
4.  **Text-to-Speech (TTS)**: Menambahkan tombol ikon speaker (Volume Up) di sebelah hasil terjemahan. Jika diklik, sistem akan membacakan teks hasil terjemahan tersebut.
5.  **Infrastruktur Networking**: Menyiapkan file [ApiService.kt](file:///D:/kerjaan joki skripsi/indo-kao/app/src/main/java/com/example/indo_kao/network/ApiService.kt) dengan struktur Retrofit agar siap dihubungkan ke server asli di masa mendatang.

## Hasil Verifikasi

-   **Build**: Berhasil (`assembleDebug`).
-   **UI**: Diverifikasi melalui Compose Preview (lihat screenshot di bawah).
-   **Alur**:
    1. Pilih bahasa.
    2. Klik tombol mikrofon (sebelah kanan kotak input) untuk mulai merekam.
    3. Klik tombol stop untuk memproses.
    4. Lihat hasil terjemahan muncul setelah 2 detik.
    5. Klik ikon speaker untuk mendengarkan suara.

---

Aplikasi sekarang jauh lebih interaktif dan siap untuk tahap integrasi backend yang sesungguhnya!
