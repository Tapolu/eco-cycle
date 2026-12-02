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
- Keputusan auth terbaru: akun lokal tanpa Supabase. Email dan kata sandi diverifikasi di perangkat; kata sandi tidak disimpan sebagai teks biasa.
- Transfer perangkat memakai file backup terenkripsi yang dibuat dengan kata sandi akun. Akun baru di perangkat lain perlu memulihkan backup; email/password saja tidak mengirim atau menyinkronkan data.
- Tidak ada reset kata sandi jarak jauh dan tidak ada sinkronisasi otomatis. Perubahan data setelah backup hanya ada di perangkat tersebut.
- Tidak menjalankan emulator otomatis setelah task; build dan laporkan supaya user yang cek/run manual.
- Untuk sesi baru, baca `docs/sesi-baru-ppt.md`; user berniat membuat PPT tentang Eco-Cycle, detail audiens/tujuan/slide belum diberikan. Prompt siap salin tersedia di bagian akhir file itu.
