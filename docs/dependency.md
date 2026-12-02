# Dependency dan Toolchain

## Yang dipakai

- Android Gradle Plugin: 9.4.1
- Gradle Wrapper: 9.9.3
- Kotlin Compose plugin: 2.4.21
- Compose BOM: 2025.12.00
- Compile/target SDK: 36; minimum Android: 26
- AndroidX Core KTX: 1.17.0
- Activity Compose: 1.12.0
- Room: 2.8.5 untuk akun dan data lokal
- KSP: 2.3.14 untuk kode Room
- Material 3 dan Compose mengikuti BOM

## Build

```bash
./gradlew assembleDebug
```

APK ada di `app/build/outputs/apk/debug/app-debug.apk`. Gunakan JBR dan Android SDK dari Android Studio. Tidak ada konfigurasi server yang diperlukan.
