package id.ac.upb.asetpinjam.exception;

/** Minggu 9: jadwal peminjaman bentrok. Pesan harus menyebut aset yang bentrok (ubah konstruktornya). */
public class PeminjamanBentrokException extends AsetPinjamException {

    public PeminjamanBentrokException(String KodeAset) {
        super("jadwal bentrok dengan aset " + KodeAset + " sudah dipinjam pada rentang waktu tersebut");
    }
}
