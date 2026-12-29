package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import jakarta.validation.constraints.NotBlank;

/** Badan permintaan untuk mengubah aset (FR-1). Kode dan jenis tidak bisa diubah. Kondisi boleh dikosongkan. */
public record AsetUbahRequest(
        @NotBlank(message = "nama wajib diisi") String nama,
        Kondisi kondisi) {
}