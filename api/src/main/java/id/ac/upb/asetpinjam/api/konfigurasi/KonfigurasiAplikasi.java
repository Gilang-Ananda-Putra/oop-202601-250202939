package id.ac.upb.asetpinjam.api.konfigurasi;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Minggu 14: bean milik modul core yang dirakit di sini (core tidak mengenal Spring). */
@Configuration
public class KonfigurasiAplikasi {

    @Bean
    public Clock jam() {
        return Clock.systemDefaultZone();
    }

    /**
     * Aturan denda bisa diganti tanpa mengubah kode lain (FR-6, pola Strategy):
     * properti asetpinjam.denda (atau variabel lingkungan ASETPINJAM_DENDA) = flat atau progresif. Bawaan: flat.
     */
    @Bean
    public LayananDenda layananDenda(@Value("${asetpinjam.denda:flat}") String jenis) {
        AturanDenda aturan = switch (jenis.trim().toLowerCase()) {
            case "flat" -> new DendaFlat();
            case "progresif" -> new DendaProgresif();
            default -> throw new IllegalArgumentException("asetpinjam.denda harus flat atau progresif, bukan: " + jenis);
        };
        return new LayananDenda(aturan);
    }
}