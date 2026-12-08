package id.ac.upb.asetpinjam.exception;

/** Minggu 9: perpindahan status peminjaman tidak sah. Pesan menyebut status asal dan tujuan. */
public class StatusTidakSahException extends AsetPinjamException {

    public StatusTidakSahException(Object asal, Object tujuan) {
        super("Perpindahan status dari " + asal + " ke " + tujuan + " tidak diizinkan");
    }
}
