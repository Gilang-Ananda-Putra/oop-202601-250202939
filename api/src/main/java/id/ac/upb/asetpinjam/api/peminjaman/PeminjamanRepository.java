package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan peminjaman untuk lapisan API (Minggu 14). */
public interface PeminjamanRepository {

    Optional<Peminjam> cariPeminjam(String id);

    void simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(String id);

    /** Semua peminjaman, diurutkan menurut waktu mulai lalu id. */
    List<Peminjaman> semua();

    /** False jika id tidak ditemukan. */
    boolean perbaruiStatus(String id, StatusPeminjaman status);
}