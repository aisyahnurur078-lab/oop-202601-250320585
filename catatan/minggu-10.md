# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Minggu ini saya mengimplementasikan dua design pattern utama. Pertama, saya mengisi `AsetFactory.buat()` yang sebelumnya hanya melempar `UnsupportedOperationException`. Factory ini sekarang mem-parse varargs atribut sesuai jenis aset — mengonversi kapasitas ke integer untuk `RUANG`, mengambil dua string untuk `LAPTOP`, dan memvalidasi nama enum `TingkatRisiko` untuk `ALAT_LAB`. Semua masukan tidak valid menghasilkan `IllegalArgumentException` dengan pesan yang deskriptif. Kedua, saya memastikan `LayananDenda` sudah menerima `AturanDenda` lewat konstruktor (pola Strategy) dan menolak null. Selain itu, saya menulis sembilan tes tambahan di folder `mahasiswa/` yang berfokus pada perilaku denda dan invariant antar strategi.

## Keputusan desain

Untuk `AsetFactory`, saya memilih `switch` expression dengan tiga metode private helper (`buatRuang`, `buatLaptop`, `buatAlatLab`) supaya setiap jenis aset punya validasinya sendiri yang terisolasi. Pengecekan jumlah atribut dilakukan di awal tiap helper sebelum parsing, sehingga pesan error bisa menyebutkan berapa atribut yang diterima dan berapa yang diharapkan.

Untuk tes di folder mahasiswa, saya memilih sembilan kasus yang menguji invariant penting: denda 0 hari selalu 0, `DendaProgresif` tidak pernah lebih murah dari `DendaFlat`, denda progresif tidak turun saat hari bertambah (monoton naik), multiplier antar jenis aset konsisten (1×/2×/4×), penolakan hari negatif, dan urutan besaran denda sesuai tingkat risiko jenis aset. Alasan memilih tes-tes ini adalah karena semuanya berkaitan dengan aturan bisnis eksplisit di `docs/aturan-bisnis.md` dan keputusan desain yang sudah saya catat di `docs/asumsi.md`. Kalau salah satu dari ini gagal, ada yang salah secara logika bisnis — bukan hanya error teknis.

## Kendala

Sempat bingung mengapa tes `minimalDelapanTesBuatanSendiri` mensyaratkan `>= 9` padahal nama tesnya menyebut "delapan". Setelah membaca kodenya langsung, ternyata memang assertionnya `isGreaterThanOrEqualTo(9)`, bukan 8. `BatasBentrokTest` sudah punya 8 tes bawaan, sehingga saya perlu menambah minimal 1 tes lagi. Saya putuskan langsung membuat file baru `DendaStrategyTest.java` dengan 9 tes sekaligus supaya coverage tetap bermakna.

## Penggunaan AI

- Alat yang dipakai: Kiro
- Bagian yang dibantu AI: `AsetFactory.buat()`, `DendaStrategyTest.java`, `catatan/minggu-10.md`
- Prompt utama:
  1. "Kerjakan minggu-10 sesuaikan pengerjaan pada file docs/minggu-10.md untuk hasil pengerjaan pada file catatan/minggu-10.md untuk jawabannya dihumanize dan kerjakan untuk codenya juga"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Struktur `AsetFactory` yang dihasilkan AI sudah sesuai, tidak ada yang saya tolak. Untuk tes, saya memastikan jumlahnya cukup (9) dan masing-masing menguji invariant yang memang penting secara bisnis, bukan sekadar memenuhi angka minimum.
- Satu hal yang saya pahami lebih baik sekarang: Pola Factory dan Strategy saling melengkapi — Factory menangani *pembuatan* objek dengan atribut yang benar, Strategy menangani *perilaku* yang bisa ditukar tanpa mengubah konteksnya. Keduanya sama-sama menghindari `instanceof` dan `switch` yang tersebar di seluruh kode.
