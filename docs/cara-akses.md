# Cara Akses dan Cara Kerja Project

## Buka project

1. Jalankan Android Studio.
2. Pilih **Open**.
3. Pilih folder `/Users/user/Documents/aplikasi-sampah`.
4. Tunggu proses sync selesai.
5. Pilih emulator atau perangkat Android, lalu tekan **Run**.

Project Android dasar sudah tersedia di folder ini dan bisa langsung di-sync.

## Toolchain lokal

- Android Studio: terpasang di `/Applications/Android Studio.app`.
- Android SDK: `/Users/user/Library/Android/sdk`.
- ADB: `/Users/user/Library/Android/sdk/platform-tools/adb`.
- Java build: JBR bawaan Android Studio di `/Applications/Android Studio.app/Contents/jbr/Contents/Home`.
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
