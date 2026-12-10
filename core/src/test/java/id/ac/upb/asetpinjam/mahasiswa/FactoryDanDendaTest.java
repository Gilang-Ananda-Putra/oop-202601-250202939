package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes keputusan sendiri minggu 10: validasi factory, strategi denda, dan batas waktu bentrok. */
@Tag("week10")
class FactoryDanDendaTest {

    // --- Factory dan validasi ---

    @Test
    void kapasitasNolDanNegatifDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kapasitasBukanBilanganBulatDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "12.5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("bilangan bulat");
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void jumlahAtributKelebihanDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10", "20"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void atributKosongDitolakOlehValidasiModel() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "   ", "INV-1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", ""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tingkatRisikoHarusPersisNamaEnum() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Fisika", "tinggi"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RENDAH");
    }

    @Test
    void kodeAsetDisimpanApaAdanya() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "a-01", "Aula", "10");
        assertThat(a.getKode()).isEqualTo("a-01");
        assertThat(a.getJenis()).isEqualTo(JenisAset.RUANG);
    }

    // --- Strategi denda ---

    @Test
    void dendaProgresifSamaDenganFlatSampaiTujuhHari() {
        Aset a = ruang("R-1");
        assertThat(new DendaProgresif().hitung(a, 7)).isEqualTo(new DendaFlat().hitung(a, 7));
    }

    @Test
    void dendaProgresifHariKeDelapanMenambahSetengahTarifHarian() {
        long tarif = Varian.aktif().dendaPerHari;
        assertThat(new DendaProgresif().hitung(ruang("R-1"), 8)).isEqualTo(8 * tarif + tarif / 2);
    }

    @Test
    void layananDendaMeneruskanAsetDanHariKeStrategi() {
        List<Object> dipanggil = new ArrayList<>();
        LayananDenda layanan = new LayananDenda((aset, hari) -> {
            dipanggil.add(aset);
            dipanggil.add(hari);
            return 99L;
        });
        Aset a = ruang("R-1");
        assertThat(layanan.hitung(a, 5)).isEqualTo(99L);
        assertThat(dipanggil).containsExactly(a, 5);
    }

    // --- Keputusan di docs/asumsi.md (A-01, batas waktu bentrok) ---

    @Test
    void ajukanPadaBatasWaktuTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.ajukan(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }
}