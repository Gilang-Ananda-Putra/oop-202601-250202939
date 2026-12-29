package id.ac.upb.asetpinjam.denda;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Menghitung jumlah hari keterlambatan dari waktu selesai dan waktu kembali.
 * Keputusan (A-11): keterlambatan dibulatkan ke ATAS per hari yang dimulai. Terlambat 1 menit dihitung
 * 1 hari, tepat 24 jam dihitung 1 hari, dan 25 jam dihitung 2 hari. Kembali tepat waktu atau lebih
 * awal dihitung 0 hari.
 */
public final class Keterlambatan {

    private Keterlambatan() {
    }

    public static int hitungHari(LocalDateTime selesai, LocalDateTime kembali) {
        if (selesai == null || kembali == null) {
            throw new IllegalArgumentException("waktu selesai dan waktu kembali wajib diisi");
        }
        if (!kembali.isAfter(selesai)) {
            return 0;
        }
        Duration selisih = Duration.between(selesai, kembali);
        long hari = selisih.toDays();
        if (!selisih.equals(Duration.ofDays(hari))) {
            hari++;
        }
        return Math.toIntExact(hari);
    }
}