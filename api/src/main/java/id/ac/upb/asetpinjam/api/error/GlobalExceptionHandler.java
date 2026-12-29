package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.AsetTidakTersediaException;
import id.ac.upb.asetpinjam.api.peminjaman.DataTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.AsetPinjamException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    @ExceptionHandler({AsetTidakDitemukanException.class, DataTidakDitemukanException.class})
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetPinjamException e) {
        return respons(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler({AsetSudahAdaException.class, PeminjamanBentrokException.class, KuotaHabisException.class,
            StatusTidakSahException.class, AsetTidakTersediaException.class})
    public ResponseEntity<KesalahanApi> konflik(AsetPinjamException e) {
        return respons(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> databaseGagal(DataAksesException e) {
        return respons(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada penyimpanan data", Map.of());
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
                "Isi permintaan tidak dapat dibaca. Periksa format JSON, nilai jenis/kondisi, "
                        + "dan format waktu (contoh 2027-03-01T09:00:00)",
                Map.of());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<KesalahanApi> parameterSalah(Exception e) {
        return respons(HttpStatus.BAD_REQUEST,
                "Parameter permintaan tidak valid atau hilang (tanggal memakai format yyyy-MM-dd)", Map.of());
    }

    private static ResponseEntity<KesalahanApi> respons(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status).body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}