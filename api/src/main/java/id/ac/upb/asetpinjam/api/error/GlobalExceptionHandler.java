package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan yang diuji:
 * AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" berisi pesan per field;
 * IllegalArgumentException (mis. dari AsetFactory) -> 400.
 *
 * <p>TODO: tambahkan metode @ExceptionHandler untuk masing-masing.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return respons(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return respons(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError fe : e.getBindingResult().getFieldErrors()) {
            kesalahan.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        return respons(HttpStatus.BAD_REQUEST, "Permintaan tidak valid", kesalahan);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> aturanDilanggar(IllegalArgumentException e) {
        return respons(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> jsonTidakTerbaca(HttpMessageNotReadableException e) {
        return respons(HttpStatus.BAD_REQUEST,
                "Isi permintaan tidak dapat dibaca. Periksa format JSON dan nilai jenis (RUANG, LAPTOP, ALAT_LAB)",
                Map.of());
    }

    private static ResponseEntity<KesalahanApi> respons(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status).body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}