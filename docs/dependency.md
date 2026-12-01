# Dependency dan Toolchain

## Yang dipakai

- Nama aplikasi: `Eco-Cycle` (nama teknis package lama dipertahankan agar instalasi/data lokal yang ada tidak terputus).

- Android Gradle Plugin: `9.4.1` (sesuai batas Android Studio yang terpasang)
- Gradle Wrapper: `9.9.3`
- Kotlin: dukungan bawaan AGP 9 + Compose plugin `2.4.21`
- Compose BOM: `2025.12.00` (dipatok agar kompatibel dengan compile SDK 36)
- Compile/target SDK: `36`
- Minimum Android: `26`
- AndroidX Core KTX: `1.17.0`
- Activity Compose: `1.12.0`
- Room: `2.8.5` untuk data catatan dan jadwal di perangkat
- KSP: `2.3.14` untuk membuat kode Room saat build
- Material 3 dan library Compose lain: mengikuti BOM
- JUnit, AndroidX Test, dan Espresso: untuk pengecekan dasar

## Kenapa begini

Project memakai Compose supaya implementasi UI dari Figma lebih cepat dan gampang dirawat. Versi library dikunci supaya build tidak berubah sendiri.

## Perintah utama

```bash
./gradlew assembleDebug
./gradlew test
./gradlew connectedDebugAndroidTest
```

APK debug ada di `app/build/outputs/apk/debug/app-debug.apk` setelah build berhasil.

## Catatan

`local.properties` menunjuk ke SDK lokal dan menyimpan konfigurasi Supabase lokal; jangan di-commit. Lihat [setup login online](login-online.md).
