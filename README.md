# Eco-Cycle

Eco-Cycle adalah aplikasi Android untuk membantu petugas mencatat pengumpulan sampah dan mengelola jadwal. Project ini dibuat dengan Kotlin, Jetpack Compose, dan Room.

> Status: aplikasi uji coba open-source. Akun dan data disimpan lokal di perangkat. Pindah perangkat memakai backup terenkripsi; belum ada sinkronisasi otomatis.

## Coba aplikasinya

1. Unduh APK terbaru dari [Eco-Cycle Releases](https://github.com/Tapolu/eco-cycle/releases) atau artifact **Actions → Android build → `eco-cycle-debug-apk`**.
2. Pasang APK di perangkat Android.
3. Daftar akun lokal. Untuk perangkat baru, pulihkan akun dari file backup.

Langkah lengkap ada di [panduan akses](docs/cara-akses.md) dan [panduan akun lokal](docs/akun-lokal.md).

## Fitur saat ini

- Dashboard dan navigasi Beranda, Jadwal, Data, Laporan, Profil.
- Daftar dan masuk akun lokal dengan kata sandi yang disimpan sebagai verifier hash.
- Catatan sampah, jadwal, profil, dan target disimpan lokal.
- Ekspor/impor backup terenkripsi untuk memindahkan data antarperangkat.

Sebagian data tampilan masih berupa contoh. Backup adalah pemindahan manual, bukan sinkronisasi.

## Build

```bash
./gradlew assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Dokumen

- [Panduan akses dan tes](docs/cara-akses.md)
- [Akun lokal dan pindah perangkat](docs/akun-lokal.md)
- [Dependency](docs/dependency.md)
- [Roadmap](docs/roadmap.md)
- [Panduan kontribusi](CONTRIBUTING.md)
- [Catatan keamanan](SECURITY.md)

## Lisensi

MIT. Lihat [LICENSE](LICENSE).
