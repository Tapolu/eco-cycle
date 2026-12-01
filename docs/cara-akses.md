# Cara Akses dan Cara Kerja Project

## Buka project

1. Jalankan Android Studio.
2. Pilih **Open**.
3. Pilih folder hasil checkout project Eco-Cycle.
4. Tunggu proses sync selesai.
5. Pilih emulator **Medium_Phone** di menu perangkat. Kalau belum terlihat, buka **Tools → Device Manager**, lalu tekan tombol ▶ di samping Medium_Phone.
6. Tunggu sampai layar Android selesai menyala dan membuka home screen.
7. Tekan **Run ▶** di Android Studio. Android Studio akan build, memasang, dan membuka aplikasi.

Project Android ada di folder ini dan bisa langsung di-sync. Build saja (`assembleDebug`) hanya membuat APK, belum memasangnya ke emulator.

## Cara cepat dari Terminal

Buka Terminal di root project, lalu jalankan:

```bash
./gradlew installDebug
```

Perintah ini build dan memasang aplikasi ke emulator/perangkat yang sedang aktif. Untuk langsung membuka aplikasinya:

```bash
adb shell monkey -p id.bebassampah.app 1
```

Kalau `adb` belum dikenali, pakai alamat lengkap:

```bash
<lokasi-android-sdk>/platform-tools/adb shell monkey -p id.bebassampah.app 1
```

APK hasil build bisa dipasang manual dari `app/build/outputs/apk/debug/app-debug.apk`. Nama aplikasi di emulator adalah **Eco-Cycle**. Login saat ini masih prototype: tombol masuk belum memeriksa akun.

## Bagikan ke pengguna lain

Untuk APK yang dibuat otomatis oleh GitHub: buka tab **Actions** pada repo Eco-Cycle, pilih workflow **Android build** yang sukses, lalu unduh artifact `eco-cycle-debug-apk`. Kirim file APK itu ke pengguna Android. Mereka membuka APK dan menyetujui pemasangan dari sumber tersebut. Cara ini ditujukan untuk uji coba; Android bisa menampilkan peringatan karena APK belum didistribusikan lewat Play Store.

Untuk build sendiri, pengguna bisa clone repo publik lalu menjalankan `./gradlew assembleDebug`. APK hasil build ada di `app/build/outputs/apk/debug/app-debug.apk`.

## Kalau emulator tidak muncul

1. Android Studio → **Tools → Device Manager**.
2. Jika **Medium_Phone** ada, tekan ▶ dan tunggu boot selesai.
3. Jika tidak ada, pilih **Create Device**, pilih perangkat **Medium Phone**, pilih system image yang tersedia, lalu **Finish**.
4. Pilih emulator tersebut di dropdown perangkat Android Studio dan tekan **Run ▶**.
5. Jika masih kosong, tutup lalu buka lagi Device Manager dan cek `adb devices` dari Terminal.

Pilih emulator yang tersedia di Android Studio Device Manager; nama emulator bisa berbeda di tiap komputer.

## Toolchain lokal

- Android Studio: gunakan versi yang kompatibel dengan Android Gradle Plugin project.
- Android SDK dan ADB: gunakan SDK yang dipasang lewat Android Studio; ADB ada di folder `platform-tools`.
- Java build: gunakan JBR bawaan Android Studio.
- Detail versi ada di [dependency.md](dependency.md).

## Menjalankan helper

Script di `automation/` dipakai untuk mengecek toolchain. Jalankan dari root project:

```bash
./automation/check-android.sh
```

## Urutan kerja agent

Orkestrator mengatur urutan: Desainer → Coder → QC → Dokumenter.

- Desainer mengaudit Figma dan membuat handoff.
- Coder menyiapkan project, dependency, dan kode.
- QC menjalankan build/test dan mengecek tampilan.
- Dokumenter merangkum hasil dan memperbarui log.
