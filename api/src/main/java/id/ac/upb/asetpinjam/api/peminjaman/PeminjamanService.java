package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.Keterlambatan;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Minggu 14: satu-satunya tempat orkestrasi aturan peminjaman (bentrok, kuota, batas durasi,
 * perpindahan status, denda). Controller hanya meneruskan, repository hanya menyimpan.
 */
@Service
public class PeminjamanService {

    private final PeminjamanRepository repository;
    private final AsetRepository asetRepository;
    private final LayananDenda layananDenda;
    private final Clock jam;

    public PeminjamanService(PeminjamanRepository repository, AsetRepository asetRepository,
            LayananDenda layananDenda, Clock jam) {
        this.repository = repository;
        this.asetRepository = asetRepository;
        this.layananDenda = layananDenda;
        this.jam = jam;
    }

    /**
     * FR-2 dan FR-3: mengajukan peminjaman. Status awal DIAJUKAN.
     *
     * @param permintaan peminjam, kode aset, dan rentang waktu
     * @return peminjaman yang tersimpan, denda 0
     * @throws id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException bila aset tidak ada (404)
     * @throws DataTidakDitemukanException bila peminjam tidak ada (404)
     * @throws AsetTidakTersediaException bila aset tidak bisa dipinjam (409)
     * @throws IllegalArgumentException bila durasi ruang melebihi batas varian (400)
     * @throws id.ac.upb.asetpinjam.exception.PeminjamanBentrokException bila jadwal beririsan (409)
     */
    public PeminjamanDto.Respons ajukan(PeminjamanDto.AjukanRequest permintaan) {
        Aset aset = asetRepository.cariByKode(permintaan.kodeAset())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.kodeAset()));
        Peminjam peminjam = repository.cariPeminjam(permintaan.peminjamId())
                .orElseThrow(() -> new DataTidakDitemukanException("Peminjam", permintaan.peminjamId()));
        if (!aset.bisaDipinjam()) {
            throw new AsetTidakTersediaException(aset.getKode());
        }
        Peminjaman baru = new Peminjaman(
                "PJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                peminjam, aset, permintaan.mulai(), permintaan.selesai());
        periksaBatasDurasi(baru);

        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        repository.semua().forEach(jadwal::tambah);
        jadwal.ajukan(baru);

        repository.simpan(baru);
        return PeminjamanDto.Respons.dari(baru, 0);
    }

    /** FR-4: setujui. Kuota laptop diperiksa lagi karena pengajuan (DIAJUKAN) tidak dihitung dalam kuota (A-06). */
    public PeminjamanDto.Respons setujui(String id) {
        Peminjaman p = ambil(id);
        if (p.getStatus() == StatusPeminjaman.DIAJUKAN
                && p.getAset().getJenis() == JenisAset.LAPTOP
                && laptopAktif(p) >= Varian.aktif().kuotaLaptop) {
            throw new KuotaHabisException(p.getPeminjam().id(), Varian.aktif().kuotaLaptop);
        }
        return pindah(p, StatusPeminjaman.DISETUJUI);
    }

    public PeminjamanDto.Respons tolak(String id) {
        return pindah(ambil(id), StatusPeminjaman.DITOLAK);
    }

    public PeminjamanDto.Respons batalkan(String id) {
        return pindah(ambil(id), StatusPeminjaman.DIBATALKAN);
    }

    /** FR-5: serah terima. Aset harus masih bisa dipinjam (A-13), lalu status aset menjadi DIPINJAM. */
    public PeminjamanDto.Respons pinjam(String id) {
        Peminjaman p = ambil(id);
        Aset aset = p.getAset();
        if (p.getStatus() == StatusPeminjaman.DISETUJUI && !aset.bisaDipinjam()) {
            throw new AsetTidakTersediaException(aset.getKode());
        }
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        aset.setStatus(StatusAset.DIPINJAM);
        asetRepository.simpan(aset);
        repository.perbaruiStatus(id, StatusPeminjaman.DIPINJAM);
        return PeminjamanDto.Respons.dari(p, 0);
    }

    /**
     * FR-5 dan FR-6: pengembalian. Mencatat kondisi aset dan menghitung denda lewat LayananDenda (Strategy).
     *
     * @param id id peminjaman berstatus DIPINJAM
     * @param permintaan kondisi aset dan waktu kembali (boleh kosong, dipakai waktu sekarang)
     * @return peminjaman berstatus DIKEMBALIKAN beserta denda
     * @throws DataTidakDitemukanException bila id tidak ada (404)
     * @throws id.ac.upb.asetpinjam.exception.StatusTidakSahException bila status bukan DIPINJAM (409)
     */
    public PeminjamanDto.Respons kembalikan(String id, PeminjamanDto.KembalikanRequest permintaan) {
        Peminjaman p = ambil(id);
        LocalDateTime kembali = permintaan.waktuKembali() != null
                ? permintaan.waktuKembali()
                : LocalDateTime.now(jam);
        int hariTerlambat = Keterlambatan.hitungHari(p.getSelesai(), kembali);

        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        Aset aset = p.getAset();
        aset.setKondisi(permintaan.kondisi());
        aset.setStatus(permintaan.kondisi() == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);
        long denda = layananDenda.hitung(aset, hariTerlambat);

        asetRepository.simpan(aset);
        repository.perbaruiStatus(id, StatusPeminjaman.DIKEMBALIKAN);
        return PeminjamanDto.Respons.dari(p, denda);
    }

    public PeminjamanDto.Respons cari(String id) {
        return PeminjamanDto.Respons.dari(ambil(id), 0);
    }

    public List<PeminjamanDto.Respons> semua() {
        return repository.semua().stream().map(p -> PeminjamanDto.Respons.dari(p, 0)).toList();
    }

    /** FR-7: jumlah peminjaman per jenis aset yang waktu mulainya jatuh pada periode (kedua tanggal ikut). */
    public Map<String, Long> laporanPerJenis(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null || sampai.isBefore(dari)) {
            throw new IllegalArgumentException("Periode tidak valid: 'sampai' tidak boleh sebelum 'dari'");
        }
        LocalDateTime awal = dari.atStartOfDay();
        LocalDateTime akhir = sampai.plusDays(1).atStartOfDay();
        return repository.semua().stream()
                .filter(p -> !p.getMulai().isBefore(awal) && p.getMulai().isBefore(akhir))
                .collect(Collectors.groupingBy(p -> p.getAset().getJenis().name(), Collectors.counting()));
    }

    private Peminjaman ambil(String id) {
        return repository.cariById(id).orElseThrow(() -> new DataTidakDitemukanException("Peminjaman", id));
    }

    private PeminjamanDto.Respons pindah(Peminjaman p, StatusPeminjaman tujuan) {
        p.ubahStatus(tujuan);
        repository.perbaruiStatus(p.getId(), tujuan);
        return PeminjamanDto.Respons.dari(p, 0);
    }

    /** Batas durasi hanya untuk RUANG; tepat sama dengan batas masih diizinkan (A-15). */
    private static void periksaBatasDurasi(Peminjaman p) {
        int batas = Varian.aktif().batasDurasiJam;
        if (p.getAset().getJenis() == JenisAset.RUANG
                && Duration.between(p.getMulai(), p.getSelesai()).compareTo(Duration.ofHours(batas)) > 0) {
            throw new IllegalArgumentException("Durasi peminjaman ruang melebihi batas " + batas + " jam");
        }
    }

    private int laptopAktif(Peminjaman p) {
        return (int) repository.semua().stream()
                .filter(x -> !x.getId().equals(p.getId()))
                .filter(x -> x.getPeminjam().id().equals(p.getPeminjam().id()))
                .filter(x -> x.getAset().getJenis() == JenisAset.LAPTOP)
                .filter(x -> x.getStatus() == StatusPeminjaman.DISETUJUI || x.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}