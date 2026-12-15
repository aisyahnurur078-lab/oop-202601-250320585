# Prinsip SOLID di Kode Aset Pinjam

Dokumen ini menunjukkan minimal dua prinsip SOLID yang terlihat jelas di kode saat ini,
lengkap dengan kelas yang terlibat dan alasan desainnya.

---

## 1. Single Responsibility Principle (SRP)

**Prinsip:** Setiap kelas hanya punya satu alasan untuk berubah.

### `LayananDenda`

Kelas ini hanya bertanggung jawab sebagai *konteks* kalkulasi denda — ia meneruskan
permintaan ke strategi yang disuntikkan (`AturanDenda`). Ia tidak tahu rumus denda flat
atau progresif. Kalau rumus denda berubah, `LayananDenda` tidak ikut berubah.

```java
// denda/LayananDenda.java
public class LayananDenda {
    private final AturanDenda aturan;

    public LayananDenda(AturanDenda aturan) { ... }

    public long hitung(Aset aset, int hariTerlambat) {
        return aturan.hitung(aset, hariTerlambat);  // delegasi murni
    }
}
```

### `KatalogAset`

Hanya mengelola daftar aset dalam memori: tambah, cari, dan kembalikan semua. Ia tidak
tahu cara menyimpan ke database, tidak tahu cara menghitung denda, tidak tahu HTTP.
Satu-satunya alasan ia berubah adalah kalau kebutuhan katalog (misalnya, cara filter)
berubah.

---

## 2. Open/Closed Principle (OCP)

**Prinsip:** Kelas terbuka untuk ekstensi, tertutup untuk modifikasi.

### Hierarki `Aset` → `Laptop`, `AlatLab`, `Ruang`

`Aset` mendefinisikan template `hitungDenda()` yang mengembalikan 0. Setiap subkelas
meng-override metode itu dengan tarif masing-masing tanpa menyentuh `Aset`:

```java
// model/Laptop.java  — tarif 2×
@Override
public long hitungDenda(int hariTerlambat) {
    ValidateHariTerlambat(hariTerlambat);
    return (long) hariTerlambat * 5000 * 2;
}

// model/AlatLab.java  — tarif 4×
@Override
public long hitungDenda(int hariTerlambat) {
    ValidateHariTerlambat(hariTerlambat);
    return (long) hariTerlambat * 5000 * 4;
}

// model/Ruang.java  — tarif 1×
@Override
public long hitungDenda(int hariTerlambat) {
    ValidateHariTerlambat(hariTerlambat);
    return (long) hariTerlambat * 5000;
}
```

Kalau ada jenis aset baru (misal `Proyektor`) dengan tarif berbeda, cukup buat subkelas
baru dan override `hitungDenda()`. Kelas `Aset`, `KatalogAset`, dan `JadwalPeminjaman`
tidak perlu disentuh sama sekali.

### `LayananDenda` + `AturanDenda`

Prinsip yang sama berlaku di sisi strategi denda. Menambah `DendaBerjenjang` atau
`DendaLiburNasional` cukup dengan membuat kelas baru yang implements `AturanDenda`.
`LayananDenda` tidak perlu dimodifikasi.

---

## 3. Dependency Inversion Principle (DIP)

**Prinsip:** Modul tinggi tidak boleh bergantung pada modul rendah secara langsung;
keduanya bergantung pada abstraksi.

### `AsetService` → `AsetRepository` (interface)

`AsetService` menerima `AsetRepository` lewat konstruktor, bukan `InMemoryAsetRepository`
langsung. Spring Boot menyuntikkan implementasi konkret saat runtime.

```java
// api/aset/AsetService.java
public class AsetService {
    private final AsetRepository repository;  // interface, bukan kelas konkret

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }
}
```

Kalau suatu hari `InMemoryAsetRepository` diganti dengan `JdbcAsetRepository`, kode
`AsetService` tidak perlu berubah sepatah kata pun.

### `LayananDenda` → `AturanDenda` (interface)

Sama seperti di atas. `LayananDenda` bergantung pada abstraksi `AturanDenda`, bukan
`DendaFlat` atau `DendaProgresif`. Strategi bisa ditukar saat runtime.

---

## Ringkasan

| Prinsip | Kelas Utama | Kelas Terkait | Bukti |
|---------|-------------|---------------|-------|
| SRP | `LayananDenda` | `AturanDenda` | Hanya mendelegasikan; tidak punya logika rumus |
| SRP | `KatalogAset` | `Aset` | Hanya mengelola daftar; tidak ada logika bisnis lain |
| OCP | `Aset` (abstract) | `Laptop`, `AlatLab`, `Ruang` | Subkelas baru cukup override `hitungDenda()` |
| OCP | `LayananDenda` | `DendaFlat`, `DendaProgresif` | Strategi baru tidak mengubah `LayananDenda` |
| DIP | `AsetService` | `AsetRepository`, `InMemoryAsetRepository` | Bergantung pada interface, bukan implementasi |
| DIP | `LayananDenda` | `AturanDenda`, `DendaFlat`, `DendaProgresif` | Strategi disuntikkan lewat konstruktor |


