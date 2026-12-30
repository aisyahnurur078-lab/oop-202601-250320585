package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /** Buat aset dari permintaan lalu simpan. Melempar AsetSudahAdaException jika kode sudah terdaftar. */
    public AsetResponse buat(AsetRequest permintaan) {
        if (repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }
        Aset aset = buatDariPermintaan(permintaan);
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Ambil satu aset berdasarkan kode. Melempar AsetTidakDitemukanException jika tidak ada. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    /** Kembalikan semua aset yang tersimpan. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .collect(Collectors.toList());
    }

    /** Hapus aset berdasarkan kode. Melempar AsetTidakDitemukanException jika tidak ada. */
    public void hapus(String kode) {
        boolean terhapus = repository.hapus(kode);
        if (!terhapus) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    // ---------------------------------------------------------------------------
    // Helper: petakan AsetRequest ke AsetFactory.buat()
    // ---------------------------------------------------------------------------

    private static Aset buatDariPermintaan(AsetRequest req) {
        JenisAset jenis = req.jenis();
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        String[] atribut = switch (jenis) {
            case RUANG -> new String[]{
                    req.kapasitas() != null ? req.kapasitas().toString() : null
            };
            case LAPTOP -> new String[]{
                    req.spesifikasi(),
                    req.nomorInventaris()
            };
            case ALAT_LAB -> new String[]{
                    req.laboratorium(),
                    req.tingkatRisiko()
            };
        };
        return AsetFactory.buat(jenis, req.kode(), req.nama(), atribut);
    }
}

