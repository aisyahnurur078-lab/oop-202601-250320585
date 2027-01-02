package id.ac.upb.asetpinjam.api.peminjaman;

public class PeminjamanTidakDitemukanException extends RuntimeException {

    public PeminjamanTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
