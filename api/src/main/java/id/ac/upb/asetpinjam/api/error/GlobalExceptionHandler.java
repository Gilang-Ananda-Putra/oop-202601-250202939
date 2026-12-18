package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
        return respons(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return respons(HttpStatus.CONFLICT, e.getMessage());
    }

    private static ResponseEntity<KesalahanApi> respons(HttpStatus status, String pesan) {
        return ResponseEntity.status(status).body(new KesalahanApi(status.value(), pesan, Map.of()));
    }
}
