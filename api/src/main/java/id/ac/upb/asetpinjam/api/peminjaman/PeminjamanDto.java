package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Bentuk JSON masuk dan keluar untuk peminjaman (Minggu 14). */
public final class PeminjamanDto {

    private PeminjamanDto() {
    }

    /** Waktu memakai format ISO, mis. 2027-03-01T09:00:00. */
    public record AjukanRequest(
            @NotBlank(message = "peminjamId wajib diisi") String peminjamId,
            @NotBlank(message = "kodeAset wajib diisi") String kodeAset,
            @NotNull(message = "mulai wajib diisi") LocalDateTime mulai,
            @NotNull(message = "selesai wajib diisi") LocalDateTime selesai) {
    }

    /** waktuKembali boleh dikosongkan (dipakai waktu sekarang). Dipakai juga untuk mensimulasikan keterlambatan. */
    public record KembalikanRequest(
            @NotNull(message = "kondisi wajib diisi") Kondisi kondisi,
            LocalDateTime waktuKembali) {
    }

    /** denda hanya terisi pada pengembalian; selain itu 0. */
    public record Respons(
            String id,
            String peminjamId,
            String kodeAset,
            LocalDateTime mulai,
            LocalDateTime selesai,
            StatusPeminjaman status,
            long denda) {

        public static Respons dari(Peminjaman p, long denda) {
            return new Respons(p.getId(), p.getPeminjam().id(), p.getAset().getKode(),
                    p.getMulai(), p.getSelesai(), p.getStatus(), denda);
        }
    }
}