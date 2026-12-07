# Catatan Minggu 06: UML dan SOLID

## Yang saya kerjakan

Minggu ini saya fokus mendokumentasikan desain sistem lewat dua diagram UML dan menganalisis
prinsip SOLID di kode yang sudah ada. Saya memperbarui `docs/uml/class-diagram.mmd` supaya
lebih lengkap — sebelumnya paket `denda`, `dao`, dan `exception` belum masuk diagram, padahal
kelas-kelas itu sudah ada di kode. Saya juga memperluas `docs/uml/sequence-diagram.mmd` dengan
menambahkan alur HTTP layer (Client → Controller → Service → Repository) dan skenario
`KuotaHabisException` yang sebelumnya belum ada. Terakhir, saya membuat `docs/uml/solid.md`
yang menjelaskan tiga prinsip SOLID (SRP, OCP, DIP) dengan menunjuk langsung kelas dan
potongan kode yang relevan.

## Keputusan desain

**Class Diagram — cakupan paket:** Saya memutuskan untuk memasukkan semua paket utama
(model, kontrak, denda, exception, dao, katalog, jadwal, api) ke dalam satu diagram, bukan
memisah-misahnya. Alasannya supaya relasi antar-lapisan (misalnya `JdbcPeminjamanDAO` yang
bergantung pada interface `AsetDAO`, atau `GlobalExceptionHandler` yang menangani exception dari
modul api) terlihat jelas dalam satu gambar.

**Sequence Diagram — dua skenario terpisah:** Saya buat dua alur terpisah dalam satu file.
Skenario pertama menunjukkan alur HTTP POST untuk membuat aset (Controller → Service →
Repository), karena ini yang paling sering dipakai di minggu-minggu ke depan. Skenario kedua
tetap mempertahankan alur `ajukan()` di `JadwalPeminjaman` dengan tiga cabang `alt`: sukses,
bentrok, dan kuota laptop habis.

**SOLID — pilih SRP, OCP, dan DIP:** Ketiga prinsip ini yang paling jelas terlihat di kode saat
ini. LSP dan ISP sebetulnya juga ada (subkelas tidak melanggar kontrak `Aset`, dan interface
`AturanDenda` sangat kecil/fokus), tapi saya utamakan tiga yang paling mudah dibuktikan dengan
kutipan kode konkret.

## Kendala

Bagian paling tricky adalah menggambar relasi antara `LayananDenda`, `AturanDenda`, dan
implementasinya di PlantUML tanpa membuat diagram jadi terlalu ramai. Saya pakai dependency
arrow (`..>`) untuk hubungan pakai, dan composition arrow (`-->`) hanya untuk field yang
dipegang. Dengan pemisahan itu, diagram lebih mudah dibaca.

Waktu menulis `solid.md`, saya sempat ragu antara menjelaskan OCP lewat hierarki `Aset` atau
lewat strategi denda. Akhirnya saya masukkan keduanya karena keduanya membuktikan prinsip yang
sama dari sudut yang berbeda — satu dari sudut pewarisan, satu dari sudut komposisi.

## Penggunaan AI

- Alat yang dipakai: Kiro (Claude)
- Bagian yang dibantu AI: pembuatan draft isi `solid.md`, penambahan paket `denda`/`dao`/`exception` ke `class-diagram.mmd`, penambahan skenario HTTP ke `sequence-diagram.mmd`
- Prompt utama:
  1. "Kerjakan minggu-06 sesuaikan pengerjaan pada file docs/minggu-06.md untuk hasil pengerjaan pada file catatan/minggu-06.md untuk jawabannya dihumanize dan kerjakan untuk codenya juga"
  2. (konteks yang dipakai AI untuk memahami kode) AI membaca semua kelas di modul core dan api sebelum menulis diagram
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyederhanakan bagian ringkasan tabel di `solid.md` — draft awal terlalu panjang dan berulang. Saya juga mengubah urutan skenario di sequence diagram supaya alur HTTP muncul lebih dulu karena lebih relevan untuk minggu-minggu ke depan.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan aggregation dan composition di Class Diagram — aggregation (`o--`) berarti objek bisa hidup tanpa yang memilikinya, composition (`*--`) berarti siklus hidupnya ikut dengan pemilik. Di kode ini, `Peminjaman` memegang `Peminjam` dan `Aset` yang hidupnya independen, jadi relasi yang tepat adalah association biasa, bukan composition.
