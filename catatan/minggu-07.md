# Catatan Minggu 07: Koleksi

## Yang saya kerjakan

Minggu ini saya mengimplementasikan empat metode di `JadwalPeminjaman.java`: `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus`. Intinya adalah mengelola koleksi objek `Peminjaman` di memori dengan cara yang tepat — mendeteksi tumpang tindih waktu per aset, mengurutkan berdasarkan waktu mulai pakai `Comparator`, mengelompokkan per kode aset pakai `Collectors.groupingBy`, dan menghapus entri berdasarkan id. Selain itu saya juga mengisi `BatasBentrokTest.java` dengan 8 tes sendiri untuk mendokumentasikan keputusan batas waktu yang saya ambil.

## Keputusan desain

**Batas waktu (selesai == mulai) dianggap tidak bentrok.** Saya memakai model rentang setengah terbuka `[mulai, selesai)`, jadi dua peminjaman yang berdampingan tepat — misalnya 09:00–11:00 dan 11:00–13:00 — boleh jalan berurutan di aset yang sama. Alasannya praktis: kalau selesai==mulai dihitung bentrok, tidak ada cara menjadwalkan dua sesi berturut-turut tanpa jeda. Rumus yang saya pakai:

```
bentrok = baru.mulai.isBefore(ada.selesai) && baru.selesai.isAfter(ada.mulai)
```

Kondisi ini false kalau baru.selesai == ada.mulai atau baru.mulai == ada.selesai, persis yang saya inginkan.

**Struktur data: satu `ArrayList` saja.** Saya tidak menambah `Map` atau `Set` sebagai field tambahan karena semua operasi yang diminta bisa diselesaikan lewat stream dari satu list. `perAset()` menghasilkan `Map` on the fly lewat `groupingBy`, dan `semuaUrutMulai()` mengembalikan list baru yang sudah diurutkan. Menambah `Map<String, List<Peminjaman>>` sebagai field permanen bisa mempercepat `perAset()`, tapi harus dijaga konsistensinya setiap kali `tambah` atau `hapus` dipanggil — terlalu kompleks untuk keuntungan yang kecil di skala data ini.

**`hapus` pakai `removeIf`.** Ini lebih ringkas dari loop manual dan mengembalikan `boolean` secara bawaan — persis kontrak yang dibutuhkan.

## Kendala

Bagian yang paling perlu dipikirkan adalah rumus deteksi bentrok. Awalnya saya coba `mulai < selesai && selesai > mulai` yang sebenarnya salah susun. Setelah menggambar dua interval di kertas, rumusnya jadi jelas: dua interval tumpang tindih jika dan hanya jika start satu sebelum end yang lain, dan sebaliknya. Memastikan tes `asetBerbedaTidakBentrokMeskiWaktuSama` lulus juga mengingatkan saya untuk selalu cek kode aset dulu sebelum membandingkan waktu.

## Penggunaan AI

- Alat yang dipakai: Kiro (Claude)
- Bagian yang dibantu AI: implementasi keempat metode di `JadwalPeminjaman.java` dan isi `BatasBentrokTest.java`
- Prompt utama:
  1. "Kerjakan minggu-07 sesuaikan pengerjaan pada file docs/minggu-07.md untuk hasil pengerjaan pada file catatan/minggu-07.md untuk jawabannya dihumanize dan kerjakan untuk codenya juga"
  2. (konteks yang dipakai AI) AI membaca `Minggu07JadwalTest.java`, `Peminjaman.java`, `TestSupport.java`, dan kode jadwal sebelum mengimplementasikan
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mempertahankan satu `ArrayList` sebagai struktur data internal daripada menambah `Map` sekunder yang disarankan sebagai optimasi — overhead sinkronsiasi tidak sebanding untuk data skala kecil ini.
- Satu hal yang saya pahami lebih baik sekarang: Rumus deteksi tumpang tindih interval `[a, b)` vs `[c, d)`: tumpang tindih jika `a < d && c < b`. Kalau pakai model setengah terbuka, batas menyentuh otomatis tidak bentrok tanpa perlu kondisi khusus tambahan.
