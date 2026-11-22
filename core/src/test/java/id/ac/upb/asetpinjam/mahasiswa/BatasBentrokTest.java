package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * FOLDER INI MILIK ANDA. Tulis tes Anda sendiri di sini (minggu 7 dan seterusnya).
 *
 * <p>Tes dosen sengaja tidak menentukan: apakah peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama
 * bentrok? Putuskan, catat alasannya di docs/asumsi.md, lalu tuliskan tesnya di sini.
 * Hapus @Disabled setelah Anda mengisinya.
 *
 * <p>Syarat minggu 10: folder ini memuat minimal 8 tes (tidak termasuk contoh bawaan ini).
 */
@Tag("week7")
class BatasBentrokTest {

    private JadwalPeminjaman jadwal;
    
    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(2);
    }

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void rentangIdentikBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void peminjamanDitolakTidakMenempatiJadwal() {
        Peminjaman ditolak = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.setStatusDariPenyimpanan(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void peminjamanDibatalkanTidakMenempatiJadwal() {
        Peminjaman batal = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        batal.setStatusDariPenyimpanan(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(batal);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void mulaiSamaDiurutkanMenurutId() {
        jadwal.tambah(pinjam("z", peminjam("P1"), ruang("R-1"), 9, 10));
        jadwal.tambah(pinjam("m", peminjam("P2"), ruang("R-2"), 9, 10));
        assertThat(jadwal.semuaUrutMulai()).extracting(Peminjaman::getId).containsExactly("m", "z");
    }

    @Test
    void hasilSemuaUrutMulaiAdalahSalinan() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 10));
        assertThatThrownBy(() -> jadwal.semuaUrutMulai().clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void perAsetMengembalikanKunciTerurut() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-2"), 9, 10));
        jadwal.tambah(pinjam("2", peminjam("P1"), ruang("R-1"), 11, 12));
        assertThat(jadwal.perAset().keySet()).containsExactly("R-1", "R-2");
    }   // TODO: buat dua peminjaman pada aset yang sama, satu selesai tepat saat yang lain mulai,
        // lalu nyatakan hasil yang Anda putuskan dengan assertThat(...).
}
