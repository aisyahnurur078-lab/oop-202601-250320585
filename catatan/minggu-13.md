# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan

Minggu ini saya menambahkan validasi input pada `AsetRequest` menggunakan anotasi Jakarta (`@NotNull`, `@NotBlank`), lalu mengaktifkannya di `AsetController` dengan `@Valid`. Saya juga memperluas `GlobalExceptionHandler` untuk menangani `MethodArgumentNotValidException` sehingga pesan kesalahan per field dikembalikan dalam bentuk `KesalahanApi`. Terakhir, saya mengimplementasikan endpoint `GET /api/laporan/aset-per-jenis` di `LaporanController` menggunakan stream dengan `Collectors.groupingBy`.

## Keputusan desain

Saya hanya memberi anotasi `@NotNull` dan `@NotBlank` pada tiga field wajib (`jenis`, `kode`, `nama`). Field opsional seperti `kapasitas`, `spesifikasi`, dan `nomorInventaris` tidak dianotasi karena kewajibannya bergantung pada jenis aset — validasi itu sudah ditangani `AsetFactory` yang melempar `IllegalArgumentException`, dan handler untuk itu sudah ada di `GlobalExceptionHandler`.

Untuk `GlobalExceptionHandler`, saya memilih for-loop eksplisit dengan `HashMap` dan `putIfAbsent` daripada stream + method reference. Alasannya praktis: versi stream menyebabkan kode merah di IDE karena ambiguitas tipe, sedangkan for-loop lebih mudah dibaca dan hasilnya sama persis.

Untuk `asetPerJenis`, saya memakai `Collectors.groupingBy` dengan `aset.getJenis().name()` sebagai key agar hasil JSON berbentuk string (`"RUANG"`, `"LAPTOP"`) bukan nama enum penuh.

## Kendala

Handler `MethodArgumentNotValidException` sempat menyebabkan error merah di IDE karena versi awal memakai `Collectors.toMap` dengan method reference `FieldError::getField`. Solusinya adalah mengganti dengan for-loop biasa yang tipenya eksplisit sehingga IDE tidak bingung.

## Penggunaan AI

- Alat yang dipakai: Kiro
- Bagian yang dibantu AI: `AsetRequest.java`, `AsetController.java`, `GlobalExceptionHandler.java`, `LaporanController.java`, `catatan/minggu-13.md`
- Prompt utama: Saya meminta AI membaca docs/minggu-13.md dan file tes `Minggu13LanjutanApiTest.java`, lalu menjelaskan langkah-langkah yang harus dikerjakan beserta contoh kodenya.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Versi pertama `GlobalExceptionHandler` yang disarankan AI memakai stream + method reference yang menyebabkan kode merah di IDE. Saya meminta AI menggantinya dengan for-loop eksplisit yang lebih sederhana dan tidak ambigu.
- Satu hal yang saya pahami lebih baik sekarang: `@Valid` di controller dan anotasi di record adalah dua hal yang berbeda — anotasi di `AsetRequest` hanya mendefinisikan aturan, tapi validasinya tidak berjalan sama sekali kalau `@Valid` di parameter controller tidak ada.
