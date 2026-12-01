# Cara Akses dan Cara Kerja Project

## Buka project

1. Jalankan Android Studio.
2. Pilih **Open**.
3. Pilih folder `/Users/user/Documents/aplikasi-sampah`.
4. Tunggu proses sync selesai.
5. Pilih emulator atau perangkat Android, lalu tekan **Run**.

Catatan: project Android/Gradle belum dibuat. Setelah modul Android dibuat, folder ini tetap menjadi root utama.

## Toolchain lokal

- Android Studio: terpasang di `/Applications/Android Studio.app`.
- Android SDK: `/Users/user/Library/Android/sdk`.
- ADB: `/Users/user/Library/Android/sdk/platform-tools/adb`.
- Java terdeteksi: JDK 26. Untuk build Android, versi JDK yang cocok dengan Android Gradle Plugin akan diputuskan saat project Android dibuat.

## Menjalankan helper

Script di `automation/` dipakai untuk mengecek toolchain. Jalankan dari root project setelah file script tersedia.

## Urutan kerja agent

Orkestrator mengatur urutan: Desainer → Coder → QC → Dokumenter.

- Desainer mengaudit Figma dan membuat handoff.
- Coder menyiapkan project, dependency, dan kode.
- QC menjalankan build/test dan mengecek tampilan.
- Dokumenter merangkum hasil dan memperbarui log.
