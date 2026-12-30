package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12 & 13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan:
 * MethodArgumentNotValidException -> 400 + map kesalahan per field
 * AsetTidakDitemukanException     -> 404
 * AsetSudahAdaException           -> 409
 * IllegalArgumentException        -> 400 + pesan (aturan domain)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            kesalahan.putIfAbsent(fe.getField(),
                    fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "tidak valid");
        }
        KesalahanApi body = new KesalahanApi(400, "Validasi gagal", kesalahan);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(AsetTidakDitemukanException ex) {
        KesalahanApi body = new KesalahanApi(404, ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> tanganiSudahAda(AsetSudahAdaException ex) {
        KesalahanApi body = new KesalahanApi(409, ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> tanganiArgumenTidakValid(IllegalArgumentException ex) {
        KesalahanApi body = new KesalahanApi(400, ex.getMessage(), Map.of());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
