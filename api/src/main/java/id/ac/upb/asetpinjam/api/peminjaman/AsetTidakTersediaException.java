package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Aset tidak boleh dipinjam saat ini (status bukan TERSEDIA atau kondisi RUSAK_BERAT). Dipetakan ke HTTP 409. */
public class AsetTidakTersediaException extends AsetPinjamException {

    public AsetTidakTersediaException(String kodeAset) {
        super("Aset " + kodeAset + " tidak tersedia untuk dipinjam");
    }
}