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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Minggu 13: laporan memakai stream. */
@RestController
@RequestMapping("/api/laporan")
@Tag(name = "Laporan", description = "Ringkasan aset dan peminjaman (FR-7)")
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
    @Operation(summary = "Jumlah aset per jenis")
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(a -> a.getJenis().name(), Collectors.counting()));
    }

    @Operation(summary = "Jumlah peminjaman per jenis dalam satu periode", description = "Parameter dari dan sampai berformat yyyy-MM-dd, kedua tanggal ikut dihitung. 400 bila sampai sebelum dari.")
    @GetMapping("/peminjaman-per-periode")
    public Map<String, Long> peminjamanPerPeriode(
            @RequestParam("dari") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam("sampai") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai) {
        return peminjamanService.laporanPerJenis(dari, sampai);
    }
}
