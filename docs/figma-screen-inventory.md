# Inventaris Layar Figma — Eco-Cycle

Dokumen handoff untuk implementasi Android. Acuan: file Figma **Untitled**, halaman **Page 1**, diperiksa pada 1 Desember 2026. Semua layar memakai artboard ponsel 393 × 852 px; ukuran ini adalah ukuran desain, bukan ukuran piksel Android.

- Catatan: file Figma masih menampilkan identitas desain lama “Bebas Sampah”; nama produk aktif di aplikasi dan repo adalah **Eco-Cycle**.
- [Buka file Figma](https://www.figma.com/design/Btv5Lx8ZXkgCc1UpcoXqVO/Untitled)
- Frame memakai ID/node Figma supaya coder bisa menemukan layar dengan cepat.
- Isi angka, nama petugas, lokasi, tanggal, dan grafik adalah **data contoh** di desain. Jangan menganggapnya sudah terhubung ke server.

## Urutan implementasi yang disarankan

Urutan ini mengikuti alur pemakaian dan membantu bagian yang dipakai berulang dikerjakan lebih dulu.

| Urutan | Layar/kelompok | Node Figma | Fokus implementasi |
|---|---|---|---|
| 1 | Sistem desain dan komponen dasar | `3:16` | Warna, teks, jarak, tombol, field, kartu, ikon, chip status, navigasi bawah. Jadikan patokan semua layar. |
| 2 | Splash dan Login | `3:20`, `3:21` | Identitas aplikasi dan pintu masuk petugas. Splash boleh statis bila belum ada alur autentikasi. |
| 3 | Dashboard | `3:22` | Ringkasan target, statistik, akses cepat, grafik, dan navigasi utama. Ini layar pertama setelah login. |
| 4 | Data Sampah | `3:23` | Daftar catatan pengumpulan, chip filter kategori/status, dan ringkasan. |
| 5 | Tambah Data | `3:24` | Form pencatatan berat, kategori, lokasi, tanggal/waktu, catatan, dan penyimpanan. |
| 6 | Jadwal | `3:25` | Daftar jadwal dan pemilihan tanggal; detail lokasi dibuka dari kartu jadwal. |
| 7 | Riwayat | `3:26` | Pencarian, filter status, rentang tanggal, daftar item, dan detail pengumpulan. |
| 8 | Laporan | `3:27` | Pemilih periode, angka rekap, grafik, target, serta tombol ekspor PDF/Excel. |
| 9 | Profil | `3:28` | Identitas dan wilayah petugas, informasi kontak, pengaturan, bantuan, dan keluar. |
| 10 | State dan dialog lintas layar | daftar di bagian berikut | Loading, kosong, sukses, error, konfirmasi, kalender, filter, detail, dan ekspor. |
| 11 | Variasi setelah penjemputan | ID di bagian berikut | Perbarui data contoh pada Dashboard, Data Sampah, Tambah Data, Jadwal, Riwayat, Laporan, dan Profil. Ini bukan layar navigasi baru. |

**Navigasi utama:** navigasi bawah yang terlihat di Dashboard memuat lima tab: Dashboard, Data Sampah, Jadwal, Laporan, dan Profil. Riwayat dibuka lewat akses cepat di Dashboard atau tautan “Lihat semua” pada aktivitas, bukan tab bawah pada acuan ini. `Tambah Data` terbuka dari akses cepat Dashboard dan aksi terkait; desain menamai instance navigasinya `Navigation / Data Sampah`, jadi jangan membuat tab utama baru untuk form.

## Daftar semua layar dan variasi

### Identitas dan autentikasi

| Layar | Node | Isi dan catatan |
|---|---|---|
| Design System | `3:16` | Palet, font, ukuran teks, jarak, radius, ikon, tombol, dan prinsip status. Lihat panduan visual di bawah. |
| Splash | `3:20` | Logo daur ulang, nama “Bebas Sampah”, tagline “Kelola Sampah, Jaga Lingkungan.”, teks untuk petugas, dan versi aplikasi. |
| Login | `3:21` | Brand, sapaan, field email/username dan kata sandi, tautan lupa kata sandi, tombol Masuk, keterangan akses petugas, bantuan. State lupa kata sandi tidak disediakan sebagai frame tersendiri. |

### Layar utama

| Layar | Node | Isi utama |
|---|---|---|
| Dashboard | `3:22` | Sapaan dan wilayah kerja; target mingguan dengan progres; total sampah, selesai, pending; akses cepat; grafik pengumpulan mingguan; komposisi sampah; bagian aktivitas/jadwal di bawah area gulir. |
| Data Sampah | `3:23` | Judul dan ringkasan, filter kategori, daftar catatan dengan ID/status, jenis dan berat, lokasi, waktu/petugas, serta akses detail. |
| Tambah Data | `3:24` | Form catatan pengumpulan. Pertahankan urutan dan pengelompokan field sesuai frame; tombol simpan berada pada area aksi bawah. Cek ukuran field dan label langsung di Figma saat implementasi. |
| Jadwal | `3:25` | Kalender/periode, daftar tiga lokasi penjemputan dan waktunya, status, serta akses ke detail jadwal. Isi vertikal lebih panjang dari viewport (995 px) dan perlu digulir. |
| Riwayat | `3:26` | Pencarian, filter status, rentang tanggal, daftar transaksi dan detail per catatan. |
| Laporan | `3:27` | Pemilih periode, total sampah terkelola, jumlah penjemputan, capaian target, tren harian, target vs realisasi, serta aksi ekspor PDF dan Excel yang tetap di bawah. |
| Profil | `3:28` | Kartu petugas dan status aktif, ID, wilayah, kontak, pengaturan akun/notifikasi/bantuan, versi aplikasi, dan tombol keluar tetap di bawah. |

### Overlay, detail, dan state

Frame berikut berada di halaman desain yang sama, bukan tab navigasi mandiri. Tampilkan sebagai dialog/lembar sesuai ukuran dan konteks di frame Figma.

| State / overlay | Node | Perlakuan |
|---|---|---|
| Filter data | `3:853` | Filter kategori pada Data Sampah. |
| Kalender penjemputan | `3:1087` | Pemilih tanggal pada Jadwal. Ada salinan sesudah penjemputan `3:2267`. |
| Detail jadwal TPS Melati | `3:1194` | Rincian titik dan waktu jadwal. |
| Detail jadwal Bank Sampah RW 05 | `3:1215`, varian `3:2964` | Rincian jadwal; varian `3:2964` menampilkan status dan catatan detail. |
| Detail jadwal Perumahan Graha Raya | `3:1236`, varian `3:2973` | Rincian jadwal; varian akhir sedikit lebih pendek, ikuti konten masing-masing. |
| Cari riwayat | `3:1010` | Input pencarian riwayat. |
| Filter status | `3:1015` | Pilihan status untuk Riwayat; salinan setelah penjemputan `3:2489`. |
| Rentang riwayat | `3:1022` | Pemilihan tanggal untuk Riwayat. |
| Ekspor laporan | `3:1318` | Opsi/konfirmasi ekspor. Tombol tetap PDF dan Excel juga ada di layar Laporan. |
| Loading | `3:1378` | State proses; jaga konteks layar dan cegah aksi ganda selama proses. |
| Kosong | `3:1389` | Belum ada data; berikan aksi yang relevan untuk melanjutkan. Varian residu setelah penjemputan `3:2821`. |
| Sukses simpan | `3:1400` | Tampilkan ringkasan data yang tersimpan dan aksi kembali ke Dashboard. Varian sesudah penjemputan `3:2812`. |
| Error | `3:1409` | Jelaskan kegagalan dan sediakan tindakan lanjut sesuai konteks. |
| Konfirmasi jadwal | `3:1420` | Konfirmasi sebelum aksi terkait jadwal. |
| Konfirmasi keluar | `3:1431` | Konfirmasi sebelum keluar akun. |
| Ekspor siap | `3:1442` | Hasil/konfirmasi ekspor laporan. |
| Detail pengumpulan | `3:1452` | ID, tanggal, lokasi, petugas, status, dan catatan. |
| Filter periode | `3:1470` | Pilih rentang laporan. |
| Penjemputan selesai | `3:1705` | Konfirmasi/hasil penyelesaian penjemputan. |
| Detail Plastik · 22 kg | `3:1715` | Detail catatan kategori Plastik. |
| Detail Kertas · 18 kg | `3:1724` | Detail catatan kategori Kertas. |
| Detail jadwal setelah penjemputan | `3:2964`, `3:2973` | Variasi detail jadwal yang memuat status selesai dan catatan. |

### Layar utama setelah aksi penjemputan

Ini tampilan isi terbaru, bukan alur/tab terpisah. Gunakan untuk memastikan daftar, ringkasan, dan laporan berubah setelah satu data tersimpan.

| Layar | Node |
|---|---|
| Dashboard · setelah penjemputan | `3:1804` |
| Data Sampah · setelah penjemputan | `3:1989` |
| Tambah Data · setelah penjemputan | `3:2152` |
| Jadwal · setelah penjemputan | `3:2252` |
| Riwayat · setelah penjemputan | `3:2470` |
| Laporan · setelah penjemputan | `3:2596` |
| Profil · setelah penjemputan | `3:2713` |

## Panduan visual untuk Coder

### Token dasar

| Token | Nilai | Cara pakai |
|---|---|---|
| Forest | `#176B45` | Hijau utama untuk aksi/CTA dan penekanan utama. |
| Green | `#2E8B57` | Hijau sekunder, progres, dan aksen. |
| Sage | `#E8F3EC` | Latar lembut untuk chip, area pilihan, atau penekanan hijau yang ringan. |
| Canvas | `#F7F9F7` | Latar halaman. |
| White | `#FFFFFF` | Permukaan kartu, field, dan dialog. |
| Ink | `#172C22` | Teks utama dan ikon gelap. |
| Font | Inter | Gunakan konsisten pada seluruh layar. |
| Skala teks | 24 judul / 18 subjudul / 14 isi / 12 label (px desain) | Pertahankan jenjang; jangan mengecilkan teks label/status yang penting. |
| Grid | Kelipatan 4 px | Spasi dan ukuran kecil mengikuti kelipatan 4 bila tidak ada nilai khusus di frame. |
| Margin halaman | 24 px | Konten utama ponsel mulai 24 px dari sisi; lebar konten contoh 345 px pada artboard 393 px. |
| Radius | 12–20 px | Kartu/komponen membulat; ikuti bentuk spesifik komponen di Figma. |
| Ikon | Outline, 24 px | Samakan gaya stroke dan gunakan ikon dari komponen Figma bila tersedia. |
| Tombol | Tinggi 50 px | CTA lebar penuh atau berdampingan sesuai frame. Target sentuh minimal 44 px. |

Ukuran adalah nilai pada kanvas Figma. Petakan ke dp/sp Android secara wajar dan tetap jaga proporsi serta keterbacaan; jangan menganggap 1 px Figma otomatis berarti 1 px layar fisik.

### Pola layout dan komponen

- Struktur layar ponsel: status bar sistem 40 px, app bar sekitar 76 px, area konten yang bisa digulir, area aksi bawah bila ada, navigasi bawah sekitar 76 px, lalu area gesture sistem 24 px. Biarkan sistem Android menangani inset/status bar, jangan menggambar status bar palsu di aplikasi.
- Untuk halaman utama, gunakan padding horizontal 24 px. Kartu dashboard/laporan pada contoh berlebar 345 px; isi dalam kartu umumnya punya padding 16 px.
- Jarak antarkelompok dibuat lega dan rapi; gunakan grid 4 px. Jangan merapatkan bagian form, kartu, atau daftar demi menampung seluruh konten dalam satu layar.
- Permukaan utama berupa kartu putih di atas Canvas terang, dengan sudut membulat. Bayangan/border harus halus dan tidak mengalahkan isi. Ikuti Figma bila detail visual komponen memberi nilai yang lebih spesifik.
- Form memakai label di atas field. Field dan tombol punya tinggi sekitar 50 px; sediakan jarak yang cukup agar mudah dipakai saat bertugas.
- Navigasi bawah konsisten pada semua tab. Tandai tab aktif dengan hijau/teks yang jelas dan tetap beri label, jangan mengandalkan warna saja.
- Status selalu disertai teks. Gunakan warna sebagai bantuan, bukan satu-satunya cara membedakan selesai, pending, atau error. Chip status harus punya kontras yang terbaca.
- Grafik harus menyertakan angka/periode dan label kategori/hari seperti di desain; jangan menyampaikan nilai hanya lewat warna atau tinggi batang.
- Pertahankan bahasa Indonesia pada label, aksi, tanggal, dan pesan status. Format contoh angka memakai pemisah ribuan Indonesia dan satuan kg.

### Detail yang perlu dijaga

- Dashboard menonjolkan progres target 75%, angka total/selesai/pending, lalu akses cepat. Jangan membuat grafik mengambil fokus lebih kuat daripada tugas utama.
- Data Sampah dan Riwayat punya kepadatan informasi tinggi. Jaga urutan yang terlihat di kartu: ID/status, kategori/berat, lokasi, waktu/petugas, lalu akses detail.
- Tombol aksi bawah pada Laporan dan Profil terlihat menetap saat konten digulir; pertahankan sebagai area bawah terpisah agar mudah dijangkau.
- Halaman Jadwal lebih tinggi daripada viewport; kontennya harus bisa digulir tanpa menutupi navigasi bawah.
- Untuk sukses simpan, teks Figma menyatakan data tersimpan di perangkat dan masuk rekap setelah sinkronisasi. Bila implementasi masih lokal, pertahankan penjelasan itu dan jangan menyebut data telah terkirim ke server.

## Batas acuan dan catatan handoff

- Figma menyediakan layar utama, contoh detail, dan state yang tercantum di atas. Tidak semua edge case punya desain: misalnya validasi tiap field, lupa kata sandi lengkap, izin ditolak, koneksi putus, serta pilihan ulang saat ekspor belum dijabarkan menjadi frame khusus. Coder perlu menjaga pola visual yang sama dan minta keputusan produk bila perilakunya belum jelas.
- Beberapa overlay muncul sebagai frame mandiri dan beberapa diulang untuk skenario “setelah penjemputan”. Jangan membuat duplikat komponen hanya karena node-nya berbeda; jadikan konten/statusnya bisa berubah.
- Prioritas audit ini adalah struktur layar dan label node. Untuk detail visual komponen kecil, buka node terkait di file Figma sebelum mengunci implementasi.

## Audit detail Splash dan Login

Audit visual merujuk screenshot frame Figma `3:20` dan `3:21`, ukuran 393 × 852 px.

### Splash (`3:20`)

- Latar memenuhi area aplikasi dengan hijau Forest; status bar memakai ikon putih. Area gesture Android tetap terlihat di bawah.
- Logo berada di tengah: tile putih membulat 104 × 104 px dengan ikon daur ulang hijau 62 × 62 px.
- Di bawah logo: “Bebas Sampah” putih tebal, lalu tagline “Kelola Sampah, Jaga Lingkungan.” dalam teks putih yang lebih kecil dan lembut. Keduanya rata tengah.
- Bagian bawah memuat “UNTUK PETUGAS, UNTUK LINGKUNGAN” kapital kecil dan “Versi 1.0.0”, keduanya rata tengah dan berjarak dari area gesture.
- Tidak ada tombol, formulir, navigasi tab, atau aksi pengguna di splash. Jangan menambahkan elemen interaktif ke frame ini.

### Login (`3:21`)

- Latar Canvas terang; isi rata kiri dengan margin 24 px. Status bar gelap di atas, area gesture sistem di bawah; tidak ada navigasi tab aplikasi.
- Header brand berisi ikon daur ulang 32 × 32 px dan nama “Bebas Sampah” hijau tebal, sejajar horizontal.
- Sambutan memakai judul Ink besar dua baris (“Selamat datang / kembali.”), disusul keterangan dua baris dengan warna teks sekunder.
- Form berisi label di atas field: Email / username lalu Kata sandi. Masing-masing field selebar 345 px dan tinggi 50 px, permukaan putih, sudut membulat, garis tepi tipis warna lembut. Contoh layar terisi `andi.pratama` dan sandi tersamarkan; ini hanya contoh visual, bukan akun nyata.
- Urutan aksi: tautan “Lupa kata sandi?” rata kiri di bawah field sandi, lalu tombol utama Forest “Masuk” selebar 345 px dan tinggi 50 px.
- Setelah form ada ikon kunci dan teks “Akses khusus petugas terdaftar”. Bantuan “Kendala masuk? Hubungi koordinator” berada dekat bagian bawah, rata tengah.
- Tidak ada daftar akun baru, tombol login sosial, atau tombol kembali di dalam halaman. Alur lupa sandi dan hasil error belum memiliki frame khusus; pertahankan gaya form dan tampilkan pesan yang jelas saat perilaku itu dibuat.

## Review visual Dashboard Android

### Acuan Figma (`3:22`)

- App bar 76 px sesudah status bar 40 px: sapaan “Selamat pagi, Andi”, lokasi/tanggal dengan ikon pin, dan tombol notifikasi di sisi kanan.
- Kartu target Forest selebar 345 px, dengan progres lingkaran 75%, target 750 / 1.000 kg, sisa 250 kg, dan periode.
- Tiga kartu ringkasan berdampingan: Total sampah 750 kg, Selesai 24, Pending 3. Pending dibedakan dengan aksen hangat dan tetap memiliki label teks.
- Akses cepat tiga tombol: Tambah data, Riwayat, Lihat jadwal.
- Kartu grafik mingguan menunjukkan nilai di atas batang dan singkatan hari di bawahnya. Kartu komposisi menunjukkan bar proporsi serta legenda teks untuk Organik, Plastik, Kertas, Logam, dan Kaca.
- Setelah bagian komposisi terdapat Aktivitas terakhir dengan dua contoh item. Pada bagian bawah konten ada teks “Terakhir disinkronkan 09.30 WIB”. Konten bergulir; navigasi bawah tetap terlihat.
- Navigasi bawah acuan berisi lima item: Dashboard, Data Sampah, Jadwal, Laporan, Profil. Riwayat bukan item tab bawah.

### Kondisi implementasi yang diperiksa

Branch `agent/coder` saat audit masih menampilkan scaffold di `app/src/main/java/id/bebassampah/app/MainActivity.kt`: teks “Bebas Sampah” dan “Fondasi aplikasi siap dikembangkan dari UI Figma.” di dalam Surface dengan padding 24 dp. Belum ada komponen atau layar Dashboard di source tersebut. Karena itu belum ada Dashboard implementasi yang bisa dibandingkan lewat screenshot.

### Gap yang sudah bisa dipastikan

| Area | Acuan Figma | Kondisi source saat audit | Gap / arahan untuk Coder |
|---|---|---|---|
| Isi layar | Dashboard operasional dengan target, ringkasan, akses cepat, grafik, komposisi, aktivitas, dan waktu sinkronisasi | Hanya dua teks placeholder | Seluruh susunan Dashboard belum dibuat; implementasikan isi sesuai urutan di atas. |
| Header | Sapaan, wilayah/tanggal, pin, notifikasi | Tidak ada header | Tambahkan app bar setelah inset status bar, dengan notifikasi sebagai target sentuh yang cukup. |
| Kartu target | Kartu hijau, ring progres, angka target dan sisa | Tidak ada | Terapkan hierarki visual target sebagai blok utama pertama. |
| Ringkasan | Tiga kartu satu baris dengan angka besar dan label | Tidak ada | Buat tiga kolom dengan jarak merata; pertahankan label untuk makna angka. |
| Akses cepat | Tiga aksi ringkas dan mudah disentuh | Tidak ada | Sediakan aksi Tambah data, Riwayat, dan Lihat jadwal sebelum grafik. |
| Grafik dan komposisi | Grafik batang mingguan plus komposisi dengan legenda | Tidak ada | Buat nilai dan label terbaca, jangan mengandalkan warna saja. |
| Aktivitas dan sinkronisasi | Dua aktivitas contoh dan keterangan sinkronisasi di akhir konten | Tidak ada | Tambahkan setelah grafik/komposisi dan biarkan konten bergulir. |
| Navigasi | Bar bawah lima tab, menempel di bawah konten | Tidak ada | Tambahkan tab Dashboard, Data Sampah, Jadwal, Laporan, Profil; Riwayat tetap dapat dicapai dari akses cepat/aktivitas. |
| Visual dasar | Canvas terang, kartu putih/hijau, font Inter, margin 24 px, radius 12–20 px | Surface MaterialTheme default; tema warna dan komponen Figma belum dibuat | Terapkan token Figma sebelum menyusun kartu agar hasil tidak memakai warna/typografi default yang berbeda. |

**Batas review:** ini review source yang tersedia di branch Coder, bukan hasil inspeksi aplikasi berjalan. Karena layarnya belum ada, gap di atas menunjukkan elemen yang hilang, bukan penilaian detail seperti ukuran radius aktual atau posisi komponen hasil render. Setelah Dashboard dibuat, perlu cek screenshot/emulator untuk membandingkan spacing, ukuran teks, scroll, dan navigasi dengan Figma.
