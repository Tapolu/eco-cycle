# Cara Akses dan Cara Kerja Project

## Buka dan build

1. Buka Android Studio → **Open** → pilih folder project Eco-Cycle.
2. Tunggu Gradle sync selesai.
3. Untuk membuat APK tanpa menjalankan emulator, jalankan `./gradlew assembleDebug`.
4. APK ada di `app/build/outputs/apk/debug/app-debug.apk`.

Untuk memasang dan membuka aplikasi, pilih perangkat di Android Studio lalu tekan **Run ▶**. Atau gunakan `./gradlew installDebug` jika memang ingin memasang ke perangkat yang aktif.

## Akun lokal

Daftar dengan email dan kata sandi minimal 8 karakter. Akun/data tersimpan di perangkat. Untuk pindah perangkat, buat backup lewat Profil dan pulihkan file `.ecocycle` dari layar masuk. Baca [panduan akun lokal](akun-lokal.md).

## Bagikan aplikasi

Unduh APK terbaru dari [GitHub Releases](https://github.com/Tapolu/eco-cycle/releases) atau artifact **Actions → Android build → `eco-cycle-debug-apk`**, lalu pasang di Android. Untuk berbagi data akun, kirim juga file backup terenkripsi melalui jalur berbagi yang aman.

## Toolchain

Gunakan Android Studio yang kompatibel dengan AGP project, Android SDK 36, dan JBR bawaan Android Studio. Tidak perlu konfigurasi Supabase atau layanan server.
