package id.ac.upb.asetpinjam.api.aset;

import java.util.List;

/**
 * Pembungkus hasil berhalaman yang generik. Satu kelas ini dipakai ulang untuk jenis isi apa pun
 * (AsetResponse sekarang, bisa PeminjamanResponse nanti) tanpa menulis ulang, dan tipe isinya
 * tetap diperiksa kompilator (tidak perlu Object dan casting).
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public static <T> Halaman<T> dari(List<T> semua, int halaman, int ukuran) {
        if (halaman < 0 || ukuran < 1) {
            throw new IllegalArgumentException("halaman harus 0 atau lebih, dan ukuran harus 1 atau lebih");
        }
        int awal = (int) Math.min((long) halaman * ukuran, semua.size());
        int akhir = Math.min(awal + ukuran, semua.size());
        return new Halaman<>(List.copyOf(semua.subList(awal, akhir)), halaman, ukuran, semua.size());
    }
}