package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes keputusan sendiri: status mana yang dihitung dalam kuota laptop, dan status yang ditolak. */
@Tag("week9")
class KuotaDanStatusTest {

    private int kuota;
    private JadwalPeminjaman jadwal;
    private Peminjam budi;

    @BeforeEach
    void siapkan() {
        kuota = Varian.aktif().kuotaLaptop;
        jadwal = new JadwalPeminjaman(kuota);
        budi = peminjam("P-BUDI");
    }

    private void tambahLaptopBerstatus(StatusPeminjaman... jalur) {
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, laptop("L-" + i), 8, 9);
            for (StatusPeminjaman langkah : jalur) {
                p.ubahStatus(langkah);
            }
            jadwal.tambah(p);
        }
    }

    @Test
    void diajukanTidakDihitungDalamKuota() {
        tambahLaptopBerstatus();
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void dipinjamDihitungDalamKuota() {
        tambahLaptopBerstatus(StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM);
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .isInstanceOf(KuotaHabisException.class);
    }

    @Test
    void dikembalikanTidakDihitungDalamKuota() {
        tambahLaptopBerstatus(StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM, StatusPeminjaman.DIKEMBALIKAN);
        assertThatCode(() -> jadwal.ajukan(pinjam("baru", budi, laptop("L-BARU"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void peminjamanDitolakTidakMenghalangiPengajuanBaru() {
        Peminjaman ditolak = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);
        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12)))
                .doesNotThrowAnyException();
    }

    @Test
    void statusTujuanKosongDitolak() {
        Peminjaman p = pinjam("1", budi, ruang("R-1"), 9, 11);
        assertThatThrownBy(() -> p.ubahStatus(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}