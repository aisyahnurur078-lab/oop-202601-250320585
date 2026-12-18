package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

/**
 * Tes-tes yang saya anggap penting untuk memastikan perilaku denda dan factory benar.
 *
 * <p>Alasan pemilihan:
 * - Denda 0 hari harus selalu 0 untuk semua strategi — ini batas bawah yang sering luput.
 * - Progresif tidak boleh LEBIH MURAH dari flat — invariant kunci dari desain.
 * - Null-safety pada LayananDenda melindungi dari NullPointerException saat runtime.
 * - Denda meningkat seiring hari — pastikan fungsi tidak "menurun" (monoton naik).
 * - Multiplier antar jenis aset (Ruang 1x, Laptop 2x, AlatLab 4x) harus konsisten.
 */
class DendaStrategyTest {

    // --- Tes 1: denda 0 hari selalu 0, terlepas strategi ---
    @Test
    void dendaNolHariSelaluNol() {
        Ruang r = new Ruang("R-1", "Aula", 20);
        assertThat(new LayananDenda(new DendaFlat()).hitung(r, 0)).isEqualTo(0L);
        assertThat(new LayananDenda(new DendaProgresif()).hitung(r, 0)).isEqualTo(0L);
    }
    

    // --- Tes 2: DendaProgresif tidak boleh lebih murah dari DendaFlat ---
    @Test
    void progresifTidakLebihMurahDariFlat() {
        Ruang r = new Ruang("R-2", "Lab", 15);
        DendaFlat flat = new DendaFlat();
        DendaProgresif progresif = new DendaProgresif();
        for (int hari = 1; hari <= 30; hari++) {
            long hasilFlat = flat.hitung(r, hari);
            long hasilProgresif = progresif.hitung(r, hari);
            assertThat(hasilProgresif)
                    .as("Hari %d: progresif (%d) tidak boleh lebih murah dari flat (%d)", hari, hasilProgresif, hasilFlat)
                    .isGreaterThanOrEqualTo(hasilFlat);
        }
    }


    // --- Tes 3: DendaProgresif tidak pernah turun saat hari bertambah ---
    @Test
    void progresifMonotonNaik() {
        Laptop l = new Laptop("L-1", "ThinkPad", "i7/32GB", "INV-001");
        DendaProgresif progresif = new DendaProgresif();
        long sebelumnya = 0L;
        for (int hari = 1; hari <= 30; hari++) {
            long sekarang = progresif.hitung(l, hari);
            assertThat(sekarang)
                    .as("Hari %d: denda (%d) tidak boleh lebih kecil dari hari sebelumnya (%d)", hari, sekarang, sebelumnya)
                    .isGreaterThanOrEqualTo(sebelumnya);
            sebelumnya = sekarang;
        }
    }


    // --- Tes 4: multiplier antar jenis aset konsisten (Ruang 1x, Laptop 2x, AlatLab 4x) ---
    @Test
    void multiplierJenisAsetKonsisten() {
        Ruang ruang = new Ruang("R-1", "Aula", 10);
        Laptop laptop = new Laptop("L-1", "Laptop", "i5/16GB", "INV-1");
        AlatLab alat = new AlatLab("A-1", "Alat", "Lab Fisika", TingkatRisiko.SEDANG);

        long dendaRuang = ruang.hitungDenda(1);
        long dendaLaptop = laptop.hitungDenda(1);
        long dendaAlat = alat.hitungDenda(1);

        // Laptop seharusnya 2x Ruang
        assertThat(dendaLaptop).isEqualTo(dendaRuang * 2);
        // AlatLab seharusnya 4x Ruang
        assertThat(dendaAlat).isEqualTo(dendaRuang * 4);
    }


    // --- Tes 5: LayananDenda menolak aset null saat hitung ---
    @Test
    void layananDendaMenolakAsetNull() {
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        assertThatThrownBy(() -> layanan.hitung(null, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }


    // --- Tes 6: denda Laptop dengan DendaFlat 7 hari sesuai ekspektasi ---
    @Test
    void dendaFlatLaptopTujuhHari() {
        Laptop laptop = new Laptop("L-2", "Laptop Kampus", "i5/8GB", "INV-002");
        // Laptop: 2x, tarif 5000, 7 hari → 2 * 5000 * 7 = 70000
        long hasil = new LayananDenda(new DendaFlat()).hitung(laptop, 7);
        assertThat(hasil).isEqualTo(70_000L);
    }


    // --- Tes 7: denda AlatLab lebih besar dari Laptop yang lebih besar dari Ruang ---
    @Test
    void urutanBesarDendaAlatLabLaptopRuang() {
        Ruang ruang = new Ruang("R-10", "Ruang Rapat", 30);
        Laptop laptop = new Laptop("L-10", "Laptop Lab", "i9/64GB", "INV-010");
        AlatLab alat = new AlatLab("A-10", "Osiloskop", "Lab Elektronika", TingkatRisiko.TINGGI);

        int hari = 5;
        long dr = ruang.hitungDenda(hari);
        long dl = laptop.hitungDenda(hari);
        long da = alat.hitungDenda(hari);

        assertThat(dl).isGreaterThan(dr);
        assertThat(da).isGreaterThan(dl);
    }


    // --- Tes 8: hari negatif ditolak oleh semua jenis aset ---
    @Test
    void hariNegatifDitolakSemua() {
        Ruang ruang = new Ruang("R-3", "Aula Kecil", 10);
        Laptop laptop = new Laptop("L-3", "Notebook", "i3/4GB", "INV-003");
        AlatLab alat = new AlatLab("A-3", "Mikroskop", "Lab Bio", TingkatRisiko.RENDAH);

        assertThatThrownBy(() -> ruang.hitungDenda(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> laptop.hitungDenda(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> alat.hitungDenda(-1)).isInstanceOf(IllegalArgumentException.class);
    }


    // --- Tes 9: DendaProgresif lebih mahal dari flat setelah 7 hari ---
    @Test
    void progresifLebihMahalDariFlatSetelahTujuhHari() {
        Ruang r = new Ruang("R-4", "Auditorium", 200);
        long hasilFlat = new DendaFlat().hitung(r, 10);
        long hasilProgresif = new DendaProgresif().hitung(r, 10);
        assertThat(hasilProgresif).isGreaterThan(hasilFlat);
    }
}

