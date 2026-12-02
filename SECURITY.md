# Security

Eco-Cycle adalah aplikasi uji coba. Akun diverifikasi lokal; kata sandi disimpan sebagai hash dengan salt. File backup memakai enkripsi AES-GCM dengan kunci turunan dari kata sandi akun. Data aplikasi tidak dikirim ke server.

Belum ada pemulihan kata sandi atau sinkronisasi otomatis. Simpan file backup dan kata sandi dengan aman. Jangan gunakan aplikasi ini untuk data sensitif atau operasional penting sebelum ada audit keamanan menyeluruh.

Jangan unggah detail celah keamanan ke issue publik; hubungi maintainer melalui kanal privat GitHub.

Jangan commit kata sandi, token, kunci penandatangan, data pribadi, atau file `local.properties`.
