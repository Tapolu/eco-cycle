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
- Jaga implementasi akun lokal dan backup terenkripsi yang sudah ada. Prioritas baru mengikuti `progress-track.md`; sesi selanjutnya diarahkan ke pembuatan PPT Eco-Cycle, bukan perubahan aplikasi Android.
- Tidak menjalankan atau membuka emulator otomatis setelah task; cukup build dan laporkan.
- Handoff selesai: catatan dan jadwal mendukung tambah/edit/hapus; profil/target dapat dikustomisasi; data contoh bisa diubah lewat layar Jadwal.

### QC

- Memeriksa hasil setelah desain dan coding selesai.
- Menguji build, tampilan, alur, dan masalah yang terlihat.
- Melaporkan bug dengan langkah reproduksi yang jelas.
- Tidak menutup task sebelum hasil lolos pengecekan.
- Build debug dan GitHub Actions untuk akun lokal sudah berhasil; uji UI/perangkat manual masih menunggu user. Jangan buka emulator otomatis.
- Hasil QC milestone: Gradle assembleDebug berhasil; pemeriksaan visual emulator menunggu user menjalankan sendiri.

### Dokumenter

- Mencatat aktivitas, keputusan, hasil riset, dan handoff.
- Menjaga file memo tetap sinkron.
- Membuat catatan ringkas yang mudah dibaca lintas sesi.
- Selalu sinkronkan roadmap dan jobdesk agent ketika scope berubah.
- Riset backend/auth perlu mencatat pilihan dan kebutuhan akun/layanan sebelum coding; jangan mengirim data pengguna sungguhan ke layanan eksternal.
- Dokumenter menjaga langkah backup/pemulihan dan batas data lokal vs sinkronisasi tetap jelas.

## Aturan umum

- Semua agent wajib membaca `skills.md`, `memo.md`, dan `progress-track.md` sebelum memulai task.
- Agent boleh mengusulkan atau memasang skill/plugin yang relevan, tetapi tetap dalam scope project.
- Orkestrator menghindari pekerjaan di luar permintaan tanpa persetujuan user.

## Gaya kerja dan konteks sesi

- Gunakan Bahasa Indonesia yang friendly, santai, lugas, dan mudah dipahami orang awam. Laporan harus ringkas dan langsung ke inti.
- Sebelum task, baca `skills.md`, `memo.md`, `identitas-project.md`, `progress-track.md`, dan `docs/sesi-baru-ppt.md` selain file ini.
- Nama produk Eco-Cycle; referensi Figma ada di file `Untitled`.
- Akun/data aplikasi tersimpan lokal. Transfer manual perlu backup terenkripsi; belum ada sinkronisasi otomatis atau reset password jarak jauh.
- Jangan klaim aplikasi siap produksi. Sebagian data masih contoh, dan UI belum diuji manual di perangkat.
- Jangan membuka atau menjalankan emulator otomatis; user akan menjalankannya sendiri.
- Orkestrator memimpin urutan Desainer → Coder → QC → Dokumenter. Agent boleh koordinasi dan melaporkan hasil ke Orkestrator.
- Untuk task PPT, Desainer menyusun alur cerita/visual; Coder merakit deck dengan skill Presentations; QC cek fakta, keterbacaan, dan konsistensi; Dokumenter mencatat sumber dan log.
