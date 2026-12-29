package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanService;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13: laporan memakai stream. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;
    private final PeminjamanService peminjamanService;

    public LaporanController(AsetRepository repository, PeminjamanService peminjamanService) {
        this.repository = repository;
        this.peminjamanService = peminjamanService;
    }

    /**
     * TODO minggu 13: jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}. Jenis yang belum punya aset
     * boleh tidak muncul. Gunakan stream dengan Collectors.groupingBy dan counting.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(a -> a.getJenis().name(), Collectors.counting()));
    }

    @GetMapping("/peminjaman-per-periode")
    public Map<String, Long> peminjamanPerPeriode(
            @RequestParam("dari") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam("sampai") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai) {
        return peminjamanService.laporanPerJenis(dari, sampai);
    }
}
