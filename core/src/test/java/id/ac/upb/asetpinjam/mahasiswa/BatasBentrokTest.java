package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Keputusan batas waktu: peminjaman yang selesai tepat saat peminjaman lain mulai
 * dianggap TIDAK bentrok (rentang dianggap setengah terbuka [mulai, selesai)).
 * Contoh: 09:00-11:00 dan 11:00-13:00 bisa berjalan berurutan tanpa bentrok.
 */
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }


    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        // R-1 dipakai 09:00–11:00, lalu 11:00–13:00 — harus bisa berurutan
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }


    @Test
    void mulaiSamaDenganSelesaiTidakBentrok() {
        // Urutan terbalik: 11:00–13:00 sudah ada, lalu tambah 09:00–11:00
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }


    @Test
    void satuMenitSebelumBatasTidakBentrok() {
        // 09:00–10:59 dan 11:00–12:00 — tidak tumpang tindih sama sekali
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 12, 14);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }


    @Test
    void tumpangTindihSatuMenitBentrok() {
        // 09:00–11:00 dan 10:00–12:00 — tumpang tindih 1 jam, harus bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }


    @Test
    void satumulaiDitengahRentangAdaBentrok() {
        // 08:00–14:00 sudah ada, tambah 10:00–12:00 — terkandung penuh, harus bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 14));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }


    @Test
    void asetBerbedaBatasMenyentuhTidakBentrok() {
        // R-1 dan R-2 pada waktu yang sama persis — beda aset, tidak bentrok
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-2"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }


    @Test
    void tigaPeminjamanBerturutTidakBentrok() {
        // Tiga slot berurutan di aset yang sama: semua selesai==mulai berikutnya
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 10));
        jadwal.tambah(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12));
        Peminjaman baru = pinjam("3", peminjam("P3"), ruang("R-1"), 12, 14);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }


    @Test
    void menambahDiAntaraDuaSlotTidakBentrok() {
        // Slot 08:00–10:00 dan 12:00–14:00 sudah ada, sisipkan 10:00–12:00
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 8, 10));
        jadwal.tambah(pinjam("2", peminjam("P2"), ruang("R-1"), 12, 14));
        Peminjaman baru = pinjam("3", peminjam("P3"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}


