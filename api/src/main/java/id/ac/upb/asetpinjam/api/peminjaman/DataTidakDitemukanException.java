package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Peminjaman atau peminjam yang dicari tidak ada. Dipetakan ke HTTP 404. */
public class DataTidakDitemukanException extends AsetPinjamException {

    public DataTidakDitemukanException(String jenisData, String id) {
        super(jenisData + " dengan id " + id + " tidak ditemukan");
    }
}