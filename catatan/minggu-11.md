# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan

Minggu ini saya mengerjakan dua kelas DAO yang sebelumnya hanya berisi `UnsupportedOperationException`: `JdbcAsetDAO` dan `JdbcPeminjamanDAO`. Keduanya menghubungkan domain model ke database PostgreSQL menggunakan JDBC murni — tanpa ORM, tanpa library tambahan. Saya menulis semua operasi CRUD untuk aset (simpan, cari, semua, perbarui, hapus) dan tiga operasi untuk peminjaman (simpan, cari, perbarui status). Setiap query memakai `PreparedStatement` dengan try-with-resources, dan semua `SQLException` dibungkus menjadi `DataAksesException` agar lapisan di atasnya tidak perlu tahu soal detail JDBC.

## Keputusan desain

Skema tabel sudah disediakan dosen dengan pendekatan single-table inheritance: semua jenis aset (RUANG, LAPTOP, ALAT_LAB) disimpan di satu tabel `aset` dengan kolom `jenis` sebagai pembeda, dan kolom-kolom opsional (`kapasitas`, `spesifikasi`, dll.) diisi sesuai jenis masing-masing. Saya mempertahankan skema ini karena sudah mencukupi untuk tiga jenis aset yang ada dan tidak memerlukan JOIN saat membaca.

Untuk membangun kembali objek dari baris database, saya memanggil `AsetFactory.buat()` yang sudah ada dari minggu 10 — ini menjaga konsistensi logika pembuatan objek di satu tempat. Status dan kondisi diset setelah pembuatan lewat setter yang ada.

Untuk `JdbcPeminjamanDAO`, saya memilih menggunakan JOIN antara tabel `peminjaman` dan `peminjam` dalam satu query daripada query terpisah, supaya lebih efisien. Data aset dimuat lewat `asetDao.cariByKode()` sesuai kontrak yang sudah ditetapkan. Peminjam baru diupsert dengan `ON CONFLICT (id) DO NOTHING` sebelum menyimpan peminjaman, sehingga tidak perlu memeriksa keberadaannya secara manual.

Saya juga membuat private record `AsetKolom` di dalam `JdbcAsetDAO` untuk mengekstrak nilai kolom spesifik per jenis aset saat menyimpan, supaya metode `simpan` tetap bersih dan tidak dipenuhi `instanceof`.

## Kendala

Sempat bingung di bagian mana seharusnya peminjam disimpan ke tabel `peminjam` — apakah dibuatkan DAO tersendiri, atau cukup ditangani di dalam `JdbcPeminjamanDAO`. Saya memilih menanganinya langsung di `simpanPeminjamJikaBelumAda()` karena peminjam dalam konteks ini adalah value object pelengkap peminjaman, bukan entitas yang perlu dikelola secara independen. Ini juga menjaga agar `PeminjamanDAO` tetap satu-satunya titik masuk untuk operasi peminjaman.

## Penggunaan AI

- Alat yang dipakai: Kiro
- Bagian yang dibantu AI: `JdbcAsetDAO.java`, `JdbcPeminjamanDAO.java`, `catatan/minggu-11.md`
- Prompt utama:
  1. "Kerjakan minggu-11 sesuaikan pengerjaan pada file docs/minggu-11.md untuk hasil pengerjaan pada file catatan/minggu-11.md untuk jawabannya dihumanize dan kerjakan untuk codenya juga"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Struktur keseluruhan yang dihasilkan AI sudah sesuai dengan aturan yang ditetapkan. Saya tidak menolak saran apapun karena penggunaan `PreparedStatement`, try-with-resources, dan `AsetFactory` sudah langsung sesuai dengan aturan wajib di docs.
- Satu hal yang saya pahami lebih baik sekarang: Pola DAO memang memisahkan akses data secara nyata — semua SQL terkurung di dalam kelas DAO, dan kode di luar sama sekali tidak perlu tahu apakah datanya berasal dari database, file, atau memori. Ini membuat penggantian implementasi (misal dari JDBC ke ORM) tidak menyentuh logika bisnis sama sekali.
