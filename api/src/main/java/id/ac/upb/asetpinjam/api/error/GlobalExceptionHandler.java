package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan:
 * AsetTidakDitemukanException -> 404
 * AsetSudahAdaException       -> 409
 * IllegalArgumentException    -> 400
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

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
