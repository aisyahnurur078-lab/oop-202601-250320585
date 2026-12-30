# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

Minggu ini saya mengerjakan tiga bagian utama, yaitu `AsetService`, `AsetController`, dan `GlobalExceptionHandler`. Ketiganya berfungsi untuk mengelola data aset, memproses permintaan dari pengguna, serta menangani error agar respons yang diberikan lebih terstruktur.
## Keputusan desain

Pemetaan dari `AsetRequest` ke `AsetFactory.buat()` saya letakkan di private method `buatDariPermintaan()` di dalam `AsetService`. Caranya: `switch` pada `jenis` untuk menyusun array `atribut` yang sesuai, lalu serahkan ke `AsetFactory`. Atribut null diteruskan apa adanya — validasi tetap di `AsetFactory` yang sudah menangani kasus itu dengan `IllegalArgumentException`.

Untuk DELETE, saya memanfaatkan nilai balik `boolean` dari `AsetRepository.hapus()`. Kalau `false`, berarti kode tidak ditemukan, langsung lempar `AsetTidakDitemukanException`. Ini lebih bersih daripada memanggil `cariByKode()` dua kali.

`AsetController` tidak menggunakan `ResponseStatusException` lagi — semua penanganan error terpusat di `GlobalExceptionHandler`, sesuai pola yang disiapkan dosen.

## Kendala

`AsetResponse` sudah disediakan dengan lima field (kode, nama, jenis, status, kondisi) dan static method `dari(Aset)`. Versi awal `AsetService` yang sudah ada di kode memanggil konstruktor dengan tiga argumen dan metode AsetFactory.create yang tidak ada — keduanya saya ganti agar sesuai dengan API yang sebenarnya.

## Penggunaan AI

- Alat yang dipakai: kiro
- Bagian yang dibantu AI: `AsetService.java`, `AsetController.java`, `GlobalExceptionHandler.java`, `catatan/minggu-12.md`
- Prompt utama:Saya meminta bantuan AI untuk memahami dan memperbaiki kode Java yang mengalami error, mencari penyebab pengujian Maven yang gagal, serta menjelaskan cara menambahkan validasi pada perhitungan denda.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI langsung membaca semua file yang relevan sebelum menulis — `AsetRepository`, `InMemoryAsetRepository`, `AsetResponse`, `AsetFactory`, dan file tes — sehingga tidak perlu koreksi besar. Satu hal yang saya perhatikan: logika hapus di kode awal terbalik (melempar exception setelah berhasil menghapus), dan AI memperbaikinya dengan memanfaatkan nilai balik `boolean` dari repository.
- Satu hal yang saya pahami lebih baik sekarang: Controller yang bersih itu benar-benar tidak perlu tahu apa-apa soal exception atau logika bisnis — cukup terima permintaan, panggil service, kembalikan respons. Semua penanganan error terpusat di `GlobalExceptionHandler`, dan itu membuat setiap bagian punya tanggung jawab yang jelas.
