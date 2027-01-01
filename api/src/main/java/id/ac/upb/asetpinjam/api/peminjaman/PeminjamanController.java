package id.ac.upb.asetpinjam.api.peminjaman;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minggu 14. Controller hanya menerima permintaan HTTP dan memanggil PeminjamanService.
 * Tidak ada SQL dan tidak ada aturan bisnis di sini.
 */
@RestController
@RequestMapping("/api/peminjaman")
@Tag(name = "Peminjaman", description = "Siklus peminjaman: ajukan, setujui, pinjam, kembalikan")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @Operation(summary = "Ajukan peminjaman", description = "Status awal DIAJUKAN. 404 bila aset atau peminjam tidak ada, 409 bila jadwal bentrok " + "atau aset tidak tersedia, 400 bila durasi ruang melebihi batas varian.")
    @PostMapping
    public ResponseEntity<PeminjamanDto.Respons> ajukan(@Valid @RequestBody PeminjamanDto.AjukanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    @Operation(summary = "Daftar semua peminjaman", description = "Diurutkan menurut waktu mulai.")
    @GetMapping
    public List<PeminjamanDto.Respons> semua() {
        return service.semua();
    }

    @Operation(summary = "Cari peminjaman berdasarkan id", description = "404 bila id tidak ditemukan.")
    @GetMapping("/{id}")
    public PeminjamanDto.Respons cari(@PathVariable String id) {
        return service.cari(id);
    }

    @Operation(summary = "Setujui pengajuan", description = "DIAJUKAN menjadi DISETUJUI. Untuk laptop, 409 bila kuota peminjam sudah penuh.")
    @PostMapping("/{id}/setujui")
    public PeminjamanDto.Respons setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @Operation(summary = "Tolak pengajuan", description = "DIAJUKAN menjadi DITOLAK dan melepas jadwal.")
    @PostMapping("/{id}/tolak")
    public PeminjamanDto.Respons tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    @Operation(summary = "Batalkan peminjaman", description = "DISETUJUI menjadi DIBATALKAN. DIAJUKAN tidak boleh langsung dibatalkan (409, lihat A-14).")
    @PostMapping("/{id}/batalkan")
    public PeminjamanDto.Respons batalkan(@PathVariable String id) {
        return service.batalkan(id);
    }

    @Operation(summary = "Serah terima aset", description = "DISETUJUI menjadi DIPINJAM dan status aset menjadi DIPINJAM. 409 bila aset rusak berat (A-13).")
    @PostMapping("/{id}/pinjam")
    public PeminjamanDto.Respons pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @Operation(summary = "Kembalikan aset dan hitung denda", description = "DIPINJAM menjadi DIKEMBALIKAN. waktuKembali boleh dikosongkan (dipakai waktu sekarang). " + "Denda dihitung dari keterlambatan yang dibulatkan ke atas per hari (A-11).")
    @PostMapping("/{id}/kembalikan")
    public PeminjamanDto.Respons kembalikan(@PathVariable String id,
            @Valid @RequestBody PeminjamanDto.KembalikanRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }
}