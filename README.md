# Eco-Cycle

Eco-Cycle adalah aplikasi Android untuk membantu petugas mencatat pengumpulan sampah dan mengelola jadwal. Project ini dibuat dengan Kotlin dan Jetpack Compose.

> Status: prototipe open-source. Source terbaru memakai login Supabase dan penyimpanan lokal Room. Koneksi Supabase harus dikonfigurasi sebelum login bisa dipakai; catatan dan jadwal belum disinkronkan ke server.

## Coba aplikasinya

1. Unduh APK uji coba dari [Eco-Cycle Releases](https://github.com/Tapolu/eco-cycle/releases).
2. Pindahkan APK ke perangkat Android.
3. Buka APK dan ikuti prompt Android untuk memasang aplikasi dari sumber yang diunduh.
4. APK rilis `v0.1.0` adalah prototype awal dengan login demo. Untuk mencoba login online versi source terbaru, ikuti [panduan setup login](docs/login-online.md), lalu build APK sendiri.

Untuk build dari source, ikuti [docs/cara-akses.md](docs/cara-akses.md).

APK yang sama juga tersedia sebagai artifact workflow **Actions → Android build → `eco-cycle-debug-apk`**.

## Fitur saat ini

- Dashboard dan navigasi Beranda, Jadwal, Data, Laporan, Profil.
- Tambah/edit/hapus catatan sampah dan jadwal; data disimpan di perangkat.
- Edit profil dan target mingguan.
- Laporan ringkas dari catatan lokal.

Jadwal dan beberapa angka masih berupa contoh. Login source memakai Supabase setelah project dikonfigurasi; sinkronisasi antarperangkat belum tersedia.

## Build

```bash
./gradlew assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Dokumen

- [Panduan akses dan tes](docs/cara-akses.md)
- [Setup login online](docs/login-online.md)
- [Dependency](docs/dependency.md)
- [Roadmap](docs/roadmap.md)
- [Panduan kontribusi](CONTRIBUTING.md)
- [Lisensi](LICENSE)
- [Catatan keamanan](SECURITY.md)

## Kontribusi

Bug report, ide fitur, dan pull request dipersilakan. Baca `CONTRIBUTING.md` dulu.

## Lisensi

MIT. Lihat [LICENSE](LICENSE).
