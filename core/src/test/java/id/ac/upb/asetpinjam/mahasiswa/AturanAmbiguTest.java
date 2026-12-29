package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.jam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.Keterlambatan;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes keputusan aturan ambigu nomor 2, 3, 5, dan 6 (lihat docs/asumsi.md A-11 sampai A-14). */
@Tag("week14")
class AturanAmbiguTest {

    // --- A-11: keterlambatan dibulatkan ke atas per hari ---

    @Test
    void keterlambatanDibulatkanKeAtasPerHariYangDimulai() {
        LocalDateTime selesai = jam(11);
        assertThat(Keterlambatan.hitungHari(selesai, selesai)).isEqualTo(0);
        assertThat(Keterlambatan.hitungHari(selesai, selesai.minusMinutes(5))).isEqualTo(0);
        assertThat(Keterlambatan.hitungHari(selesai, selesai.plusMinutes(1))).isEqualTo(1);
        assertThat(Keterlambatan.hitungHari(selesai, selesai.plusHours(24))).isEqualTo(1);
        assertThat(Keterlambatan.hitungHari(selesai, selesai.plusHours(25))).isEqualTo(2);
        assertThat(Keterlambatan.hitungHari(selesai, selesai.plusDays(3))).isEqualTo(3);
    }

    @Test
    void terlambat25JamDikenaiDendaDuaHari() {
        Ruang aula = ruang("R-1");
        int hari = Keterlambatan.hitungHari(jam(11), jam(11).plusHours(25));
        assertThat(new DendaFlat().hitung(aula, hari)).isEqualTo(2L * Varian.aktif().dendaPerHari);
    }

    @Test
    void waktuTidakBolehKosong() {
        assertThatThrownBy(() -> Keterlambatan.hitungHari(null, jam(11)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Keterlambatan.hitungHari(jam(11), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // --- A-12: aset sama dua kali pada hari yang sama ---

    @Test
    void asetSamaBolehDipinjamDuaKaliDiHariSamaBilaTidakTumpangTindih() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam budi = peminjam("P-BUDI");
        Ruang aula = ruang("R-1");
        jadwal.ajukan(pinjam("a", budi, aula, 8, 9));
        assertThatCode(() -> jadwal.ajukan(pinjam("b", budi, aula, 13, 14))).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetSamaDiJamTumpangTindihTetapDitolakWalauPeminjamSama() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam budi = peminjam("P-BUDI");
        Ruang aula = ruang("R-1");
        jadwal.ajukan(pinjam("a", budi, aula, 8, 10));
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("b", budi, aula, 9, 11)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    // --- A-13: aset rusak sebelum serah terima ---

    @Test
    void pengajuanDisetujuiTetapBerlakuTetapiAsetRusakBeratTidakBisaDipinjam() {
        Ruang aula = ruang("R-1");
        Peminjaman p = pinjam("a", peminjam("P-BUDI"), aula, 8, 9);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        aula.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(aula.bisaDipinjam()).isFalse();
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DISETUJUI);
    }

    @Test
    void pengajuanDisetujuiDariAsetRusakDibatalkanLaluMelepasJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Ruang aula = ruang("R-1");
        Peminjaman p = pinjam("a", peminjam("P-BUDI"), aula, 8, 9);
        jadwal.ajukan(p);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        aula.setKondisi(Kondisi.RUSAK_BERAT);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(jadwal.bentrok(pinjam("b", peminjam("P-ANI"), aula, 8, 9))).isFalse();
    }

    // --- A-14: pembatalan ---

    @Test
    void diajukanTidakBolehLangsungDibatalkan() {
        Peminjaman p = pinjam("a", peminjam("P-BUDI"), ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void disetujuiBolehDibatalkanTanpaSyaratWaktu() {
        Peminjaman p = pinjam("a", peminjam("P-BUDI"), ruang("R-1"), 8, 9);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }
}