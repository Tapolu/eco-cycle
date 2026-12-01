# Memo Project

## Identitas kerja AI

- Gaya komunikasi: friendly, santai, lugas, dan gampang dipahami.
- Laporan progress: compact, on-point, tanpa basa-basi dan tanpa istilah teknis berlebihan.
- Bahasa utama: Bahasa Indonesia sehari-hari yang tetap jelas.

## Aturan perilaku project

- Selalu baca `agents.md`, `skills.md`, `progress-track.md`, dan file identitas sebelum mulai task.
- Orkestrator wajib mengatur semua agent dengan alur: desain > coder > QC > dokumenter.
- Semua aktivitas penting dicatat di memo/progress.
- Saat task selesai, hapus detail task tersebut dari bagian task aktif dan sisakan log tanggal serta nama tasknya saja.
- Jangan mengulang kesalahan yang sudah tercatat.
- Jangan memasang dependency/plugin yang tidak relevan atau menjalankan perubahan di luar scope.
- Sebelum implementasi Android, pastikan akses Figma dan UI acuan sudah terverifikasi.
- Laporkan milestone besar saat fitur sudah bisa dibuka/dicoba di aplikasi.
- Bedakan dengan jelas fitur prototipe/data contoh dari fitur yang benar-benar terhubung ke backend.
- Jangan membuka atau menjalankan emulator otomatis saat task selesai; user akan cek/run sendiri.
- Scope customizable berarti CRUD layar yang relevan dan preferensi aplikasi tersimpan lokal; update jobdesk dan roadmap agent setiap perubahan scope.
- Nama resmi aplikasi/project: Eco-Cycle. Gunakan nama ini di UI dan dokumen; nama package Android lama dipertahankan kecuali ada permintaan migrasi teknis.
- Keputusan auth: login online memakai Supabase email/password; jangan simpan URL atau key project di repo. Catatan/jadwal Room tetap lokal per akun sampai fitur sinkronisasi dibuat.
- Live auth belum tervalidasi karena koneksi project Supabase belum dikonfigurasi; build tanpa config harus menolak login dengan pesan jelas, bukan login palsu.
- Reset kata sandi memakai deep link `ecocycle://auth/reset`; URL ini harus dimasukkan ke redirect allowlist Supabase.
