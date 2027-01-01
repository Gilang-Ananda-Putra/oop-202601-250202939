package id.ac.upb.asetpinjam.api.aset;

import org.springframework.web.bind.annotation.PutMapping;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Minggu 12. Kontrak HTTP:
 * POST   /api/aset         -> 201 + AsetResponse
 * GET    /api/aset         -> 200 + daftar AsetResponse
 * GET    /api/aset/{kode}  -> 200 + AsetResponse, atau 404
 * DELETE /api/aset/{kode}  -> 204, atau 404
 * Controller TIDAK berisi logika bisnis; panggil AsetService.
 */
@RestController
@RequestMapping("/api/aset")
@Tag(name = "Aset", description = "Kelola aset: ruang, laptop, dan alat laboratorium")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    @Operation(summary = "Buat aset baru", description = "201 bila berhasil, 409 bila kode sudah ada, 400 bila isian tidak valid.")
    @PostMapping
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buat(permintaan));
    }

    @Operation(summary = "Daftar semua aset")
    @GetMapping
    public List<AsetResponse> semua() {
        return service.semua();
    }

    @Operation(summary = "Daftar aset dalam halaman")
    @GetMapping("/halaman")
    public Halaman<AsetResponse> halaman(
            @RequestParam(defaultValue = "0") int halaman,
            @RequestParam(defaultValue = "10") int ukuran) {
        return service.halaman(halaman, ukuran);
    }

    @Operation(summary = "Cari aset berdasarkan kode", description = "404 bila tidak ditemukan.")
    @GetMapping("/{kode}")
    public AsetResponse cari(@PathVariable String kode) {
        return service.cari(kode);
    }

    @Operation(summary = "Ubah nama atau kondisi aset", description = "404 bila tidak ditemukan, 400 bila nama kosong.")
    @PutMapping("/{kode}")
    public AsetResponse ubah(@PathVariable String kode, @Valid @RequestBody AsetUbahRequest permintaan) {
        return service.ubah(kode, permintaan);
    }

    @DeleteMapping("/{kode}")
    @Operation(summary = "Hapus aset", description = "204 bila berhasil, 404 bila tidak ditemukan.")
    public ResponseEntity<Void> hapus(@PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}
