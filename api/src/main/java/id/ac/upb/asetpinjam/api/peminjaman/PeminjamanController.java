package id.ac.upb.asetpinjam.api.peminjaman;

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
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PeminjamanDto.Respons> ajukan(@Valid @RequestBody PeminjamanDto.AjukanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    @GetMapping
    public List<PeminjamanDto.Respons> semua() {
        return service.semua();
    }

    @GetMapping("/{id}")
    public PeminjamanDto.Respons cari(@PathVariable String id) {
        return service.cari(id);
    }

    @PostMapping("/{id}/setujui")
    public PeminjamanDto.Respons setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @PostMapping("/{id}/tolak")
    public PeminjamanDto.Respons tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    @PostMapping("/{id}/batalkan")
    public PeminjamanDto.Respons batalkan(@PathVariable String id) {
        return service.batalkan(id);
    }

    @PostMapping("/{id}/pinjam")
    public PeminjamanDto.Respons pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @PostMapping("/{id}/kembalikan")
    public PeminjamanDto.Respons kembalikan(@PathVariable String id,
            @Valid @RequestBody PeminjamanDto.KembalikanRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }
}