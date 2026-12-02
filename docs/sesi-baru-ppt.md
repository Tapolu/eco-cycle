# Handoff Sesi Baru — Eco-Cycle dan PPT

Baca file ini bersama `AGENTS.md` (pada checkout ini bernama `agents.md`), `skills.md`, `memo.md`, `identitas-project.md`, dan `progress-track.md` sebelum mulai. Inilah konteks ringkas dan prompt siap salin untuk sesi baru.

## Prompt awal dari user

> Cek plugin Figma dan akses project bernama Untitled. Bangun aplikasi Android Eco-Cycle di root project berdasarkan UI Figma. Dokumentasikan identitas project, progress, empat agent (Desainer, Coder, QC, Dokumenter), skills/scope, dan memo perilaku. Orkestrator mengatur urutan Desainer → Coder → QC → Dokumenter; agent boleh koordinasi. Update catatan setiap task selesai. Gunakan laporan yang ringkas, santai, dan mudah dipahami. Jangan jalankan emulator otomatis; user akan menjalankannya sendiri.

Arahan berikutnya: project sudah bernama **Eco-Cycle**, repo publik dan dokumentasi harus dijaga sinkron. Sekarang user ingin membuat PPT pada sesi baru dan semua agent perlu memahami konteks proyek serta prompt awal.

## Identitas dan lokasi

- Nama aplikasi: Eco-Cycle.
- Root lokal: `/Users/user/Documents/aplikasi-sampah`.
- Repo publik: https://github.com/Tapolu/eco-cycle
- Stack: Android, Kotlin, Jetpack Compose, Room.
- Referensi Figma: file **Untitled**, Page 1: https://www.figma.com/design/Btv5Lx8ZXkgCc1UpcoXqVO/Untitled
- Dokumen audit layar: `docs/figma-screen-inventory.md`.
- Status source terkini: commit `5bb005a`, branch `main`, sudah dipush ke `origin/main`.

## Kondisi fitur

- Lima area utama: Beranda, Jadwal, Data, Laporan, Profil.
- Catatan dan jadwal punya CRUD lokal; profil/target bisa diedit.
- Akun memakai email dan kata sandi lokal. Kata sandi disimpan sebagai hash bersalt.
- Data akun, profil, catatan, dan jadwal dapat dipindah manual dengan file backup terenkripsi `.ecocycle`.
- Perangkat baru harus memulihkan file backup memakai email dan kata sandi yang sama. Email/kata sandi saja tidak membuat akun tersedia di perangkat baru.
- Tidak ada server, reset password jarak jauh, atau sinkronisasi otomatis. Perubahan setelah backup tidak otomatis muncul di perangkat lain.
- `./gradlew assembleDebug` lokal berhasil; GitHub Actions untuk commit `5bb005a` juga berhasil. UI belum diverifikasi manual di perangkat; jangan buka emulator otomatis.
- Sebagian data layar masih contoh/prototipe; jangan klaim siap produksi.

## Struktur agent

Orkestrator mengatur scope, handoff, dan keputusan akhir. Urutan kerja: **Desainer → Coder → QC → Dokumenter**. Semua agent baca `skills.md`, `memo.md`, `progress-track.md`, dan file ini sebelum mulai. Agent boleh koordinasi langsung lalu laporkan ke Orkestrator.

- **Desainer:** cek Figma, alur, komponen, dan rancangan; tidak mengubah kode aplikasi.
- **Coder:** implementasi Android dan dependency; tidak mengubah arah desain tanpa koordinasi.
- **QC:** build, uji alur/tampilan, dan laporkan bug; tidak menjalankan emulator otomatis.
- **Dokumenter:** riset dan catat keputusan, handoff, serta log.

## Prompt siap salin untuk sesi PPT

```text
Kita mau membuat PPT tentang project Eco-Cycle. Mulai dengan membaca instruksi AGENTS.md yang saya berikan (tersimpan di `agents.md` pada repo), lalu skills.md, memo.md, identitas-project.md, progress-track.md, dan docs/sesi-baru-ppt.md dari root project. Gunakan semua konteks di sana sebagai sumber kebenaran; jangan mengarang fitur atau menyebut aplikasi siap produksi.

Orkestrator pimpin agent Desainer → Coder → QC → Dokumenter. Agent boleh koordinasi. Gunakan skill Presentations yang tersedia untuk membuat deck. Sampaikan singkat kalau ada keputusan penting, lalu kerjakan PPT setelah konteks dan tujuan deck jelas. Kalau topik, audiens, jumlah slide, atau gaya belum disebut, tanyakan hanya informasi yang benar-benar dibutuhkan. Jangan mengubah source aplikasi atau menjalankan emulator untuk tugas PPT. Setelah selesai, catat task di progress-track.md sesuai aturan log project.

Gaya komunikasi ke saya: Bahasa Indonesia santai, friendly, ringkas, langsung ke inti, dan minim istilah teknis.
```

## Catatan sesi baru

Prompt di atas membawa konteks Eco-Cycle dan memberi tahu agent bahwa user ingin membuat PPT. Detail isi deck (tujuan presentasi, audiens, jumlah slide, bahan khusus) belum ditentukan; sesi baru boleh menanyakannya setelah membaca dokumen.
