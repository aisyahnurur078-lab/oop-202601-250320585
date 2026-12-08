# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Minggu ini saya mengimplementasikan exception handling untuk domain peminjaman aset. Saya mengubah konstruktor tiga exception (`StatusTidakSahException`, `PeminjamanBentrokException`, `KuotaHabisException`) supaya pesannya informatif dan tidak lagi berisi "TODO". Setelah itu saya mengisi `Peminjaman.ubahStatus()` dengan logika perpindahan status yang mengacu ke aturan bisnis, lalu mengisi `JadwalPeminjaman.ajukan()` agar memeriksa bentrok dan kuota laptop sebelum menyimpan peminjaman baru.

## Keputusan desain

**DIAJUKAN tidak dihitung dalam kuota laptop.** Kuota hanya dihitung dari peminjaman berstatus DISETUJUI atau DIPINJAM. Alasannya sederhana: pengajuan belum tentu disetujui, jadi menghitungnya ke kuota akan memblokir peminjam dari mengajukan sama sekali padahal laptopnya belum tentu dipegang.

**DITOLAK dan DIBATALKAN tidak menempati jadwal.** Pemeriksaan bentrok di `JadwalPeminjaman.bentrok()` memeriksa semua entri dalam daftar tanpa menyaring status. Namun saya memutuskan bahwa peminjaman yang ditolak/dibatalkan tetap ada di daftar (tidak dihapus otomatis), sehingga secara teknis masih bisa bentrok. Ini pilihan konservatif — entri bisa dihapus manual lewat `hapus()` jika diperlukan. Saya catat ini sebagai konsekuensi desain yang perlu diperhatikan ke depannya.

## Kendala

Sempat salah mengakses field `Peminjam` dengan `getId()` padahal `Peminjam` adalah Java record sehingga accessor-nya adalah `id()` tanpa prefix `get`. Langsung diperbaiki setelah memeriksa definisi kelasnya.

## Penggunaan AI

- Alat yang dipakai: Kiro
- Bagian yang dibantu AI: semua file yang dikerjakan minggu ini (tiga exception class, `Peminjaman.ubahStatus()`, `JadwalPeminjaman.ajukan()`)
- Prompt utama:
  1. "Kerjakan minggu-09 sesuaikan pengerjaan pada file docs/minggu-09.md"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menggunakan `getId()` pada record `Peminjam`, langsung diperbaiki ke `id()` setelah melihat definisi kelas.
- Satu hal yang saya pahami lebih baik sekarang: Java `record` menghasilkan accessor tanpa prefix `get`, berbeda dengan class biasa. Kalau tidak cermat membaca kode yang sudah ada, bug kecil seperti ini mudah terlewat.
