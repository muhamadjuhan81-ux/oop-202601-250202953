package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return bentuk(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return bentuk(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> perField = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> perField.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return bentuk(HttpStatus.BAD_REQUEST, "Validasi gagal", perField);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> argumenTidakValid(IllegalArgumentException e) {
        return bentuk(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> badanTidakTerbaca(HttpMessageNotReadableException e) {
        return bentuk(HttpStatus.BAD_REQUEST, "Badan permintaan tidak valid", Map.of());
    }

    /** SQLState berawalan 23 = melanggar aturan tabel (kode ganda, data masih dipakai). */
    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> dataAkses(DataAksesException e) {
        if (e.getCause() instanceof SQLException s
                && s.getSQLState() != null && s.getSQLState().startsWith("23")) {
            return bentuk(HttpStatus.CONFLICT,
                    "Data bertentangan dengan data yang sudah ada", Map.of());
        }
        return bentuk(HttpStatus.INTERNAL_SERVER_ERROR, "Gagal mengakses database", Map.of());
    }

    private ResponseEntity<KesalahanApi> bentuk(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status)
                .body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}