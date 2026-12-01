# Login Online Eco-Cycle

Login memakai Supabase Auth email/password. Supabase project harus dibuat dan dikonfigurasi oleh pemilik project; alamat project dan publishable key tidak tersedia di repository ini.

## Siapkan koneksi untuk build lokal

1. Buat project di [Supabase](https://supabase.com/dashboard).
2. Di Dashboard Supabase, buka **Connect** dan salin **Project URL** serta **Publishable key**.
3. Di bagian **Authentication → Providers → Email**, aktifkan email/password. Atur konfirmasi email sesuai kebutuhan tester.
4. Di **Authentication → URL Configuration**, tambahkan `ecocycle://auth/reset` ke daftar redirect URL.
5. Salin [local.properties.example](../local.properties.example) menjadi `local.properties` di folder utama project.
6. Isi `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY` dengan nilai project tadi.
7. Build aplikasi dengan `./gradlew assembleDebug`.
8. Buka aplikasi, pilih **Daftar**, lalu buat akun dengan email dan kata sandi. Jika konfirmasi email aktif, buka email konfirmasi sebelum masuk.

Jika template email reset memakai alamat situs tetap, ubah link-nya supaya memakai `{{ .RedirectTo }}`. Dengan begitu, tautan reset kembali ke aplikasi.

Jangan pernah memakai atau membagikan `service_role` key. Publishable key memang digunakan oleh aplikasi Android; repository ini tidak menyimpan nilai project milik siapa pun. `local.properties` sudah diabaikan Git.

Untuk APK dari GitHub Actions, pemilik repository dapat mengatur **Settings → Secrets and variables → Actions** dengan secret `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY`. Jika secret belum ada, build tetap berhasil, tetapi login online akan memberi pesan bahwa koneksi belum dikonfigurasi.

## Data dan sesi

- Catatan dan jadwal tersimpan di Room pada perangkat, dipisah berdasarkan ID akun.
- Perubahan data belum dikirim ke Supabase dan belum tersinkron antarperangkat.
- Sesi login disimpan terenkripsi memakai Android Keystore dan diperbarui lewat refresh token.
- Data contoh lama dipindahkan ke akun pertama yang login setelah pembaruan.
- Project Supabase diperlukan agar daftar, masuk, pemulihan sesi, dan keluar dapat dipakai. Build tanpa konfigurasi tidak menerima login palsu.
- Link pemulihan membuka layar ganti kata sandi di aplikasi melalui `ecocycle://auth/reset`.

## Batasan yang masih perlu dibereskan

- Koneksi Supabase belum bisa dicoba dari sini karena URL project dan publishable key belum disediakan.
- Penyimpanan lokal berarti data bisa hilang saat aplikasi dihapus atau perangkat rusak. Ekspor dan backup belum tersedia.
