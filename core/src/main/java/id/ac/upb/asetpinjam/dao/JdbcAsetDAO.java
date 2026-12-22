package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. Wajib PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database memakai AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = """
                INSERT INTO aset (kode, nama, jenis, status, kondisi,
                                  kapasitas, spesifikasi, nomor_inventaris,
                                  laboratorium, tingkat_risiko)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            AsetKolom k = AsetKolom.dari(aset);
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, k.jenis());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            ps.setObject(6, k.kapasitas());
            ps.setString(7, k.spesifikasi());
            ps.setString(8, k.nomorInventaris());
            ps.setString(9, k.laboratorium());
            ps.setString(10, k.tingkatRisiko());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal menyimpan aset dengan kode '" + aset.getKode() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT * FROM aset WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(barisMenjadiAset(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode '" + kode + "'", e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT * FROM aset";
        List<Aset> hasil = new ArrayList<>();
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(barisMenjadiAset(rs));
            }
            return hasil;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset dengan kode '" + aset.getKode() + "'", e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset dengan kode '" + kode + "'", e);
        }
    }

    // ---------------------------------------------------------
    // Helper: mapping baris ResultSet ke objek Aset via AsetFactory
    // ---------------------------------------------------------

    private Aset barisMenjadiAset(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String kode     = rs.getString("kode");
        String nama     = rs.getString("nama");

        String[] atribut = switch (jenis) {
            case RUANG    -> new String[]{ String.valueOf(rs.getInt("kapasitas")) };
            case LAPTOP   -> new String[]{ rs.getString("spesifikasi"), rs.getString("nomor_inventaris") };
            case ALAT_LAB -> new String[]{ rs.getString("laboratorium"), rs.getString("tingkat_risiko") };
        };

        Aset aset = AsetFactory.buat(jenis, kode, nama, atribut);
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }

    // ---------------------------------------------------------
    // Helper: ekstrak nilai kolom spesifik per jenis aset
    // ---------------------------------------------------------

    private record AsetKolom(
            String jenis,
            Integer kapasitas,
            String spesifikasi,
            String nomorInventaris,
            String laboratorium,
            String tingkatRisiko
    ) {
        static AsetKolom dari(Aset aset) {
            return switch (aset.getJenis()) {
                case RUANG -> {
                    id.ac.upb.asetpinjam.model.Ruang r = (id.ac.upb.asetpinjam.model.Ruang) aset;
                    yield new AsetKolom("RUANG", r.getKapasitas(), null, null, null, null);
                }
                case LAPTOP -> {
                    id.ac.upb.asetpinjam.model.Laptop l = (id.ac.upb.asetpinjam.model.Laptop) aset;
                    yield new AsetKolom("LAPTOP", null, l.getSpesifikasi(), l.getNomorInventaris(), null, null);
                }
                case ALAT_LAB -> {
                    id.ac.upb.asetpinjam.model.AlatLab a = (id.ac.upb.asetpinjam.model.AlatLab) aset;
                    yield new AsetKolom("ALAT_LAB", null, null, null,
                            a.getLaboratorium(), a.getTingkatRisiko().name());
                }
            };
        }
    }
}


