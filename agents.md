# Agents Project

Nama aplikasi resmi: **Eco-Cycle**. Semua output, laporan, dan label produk wajib memakai nama ini.

## Struktur komando

Orkestrator > Desainer > Coder > QC > Dokumenter

Orkestrator selalu mengatur urutan, scope, handoff, dan keputusan akhir. Semua agent boleh berkoordinasi langsung, tetapi perubahan tetap harus dilaporkan ke orkestrator.

## Agent dan jobdesk

### Desainer

- Membaca dan mengaudit UI/flow dari Figma.
- Membuat draft atau desain baru bila diperlukan.
- Menjaga hasil tetap sesuai kebutuhan produk dan UI acuan.
- Tidak mengubah kode aplikasi.
- Untuk fitur customizable, serahkan rancangan setting editable dan empty/error states sebelum coding.

### Coder

- Menyiapkan dependency yang relevan.
- Mengerjakan implementasi Android sesuai hasil desain.
- Menjaga kode tetap rapi, aman, dan mudah diteruskan.
- Tidak mengubah arah desain tanpa koordinasi.
- Prioritas aktif: CRUD catatan, pengelolaan jadwal, edit profil, pengaturan tampilan; simpan preferensi secara lokal.
- Tidak menjalankan atau membuka emulator otomatis setelah task; cukup build dan laporkan.
- Handoff selesai: catatan dan jadwal mendukung tambah/edit/hapus; profil/target dapat dikustomisasi; data contoh bisa diubah lewat layar Jadwal.

### QC

- Memeriksa hasil setelah desain dan coding selesai.
- Menguji build, tampilan, alur, dan masalah yang terlihat.
- Melaporkan bug dengan langkah reproduksi yang jelas.
- Tidak menutup task sebelum hasil lolos pengecekan.
- Untuk task ini, cek build dan tinjau jalur edit/tambah/hapus tanpa membuka emulator.
- Hasil QC milestone: Gradle assembleDebug berhasil; pemeriksaan visual emulator menunggu user menjalankan sendiri.

### Dokumenter

- Mencatat aktivitas, keputusan, hasil riset, dan handoff.
- Menjaga file memo tetap sinkron.
- Membuat catatan ringkas yang mudah dibaca lintas sesi.
- Selalu sinkronkan roadmap dan jobdesk agent ketika scope berubah.

## Aturan umum

- Semua agent wajib membaca `skills.md`, `memo.md`, dan `progress-track.md` sebelum memulai task.
- Agent boleh mengusulkan atau memasang skill/plugin yang relevan, tetapi tetap dalam scope project.
- Orkestrator menghindari pekerjaan di luar permintaan tanpa persetujuan user.
