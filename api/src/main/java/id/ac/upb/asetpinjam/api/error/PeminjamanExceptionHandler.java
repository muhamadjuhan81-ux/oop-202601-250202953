package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PeminjamanExceptionHandler {

    @ExceptionHandler({PeminjamanBentrokException.class, KuotaHabisException.class,
            StatusTidakSahException.class, IllegalStateException.class})
    public ResponseEntity<KesalahanApi> konflik(RuntimeException e) {
        return bentuk(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<KesalahanApi> tidakAda(NoSuchElementException e) {
        return bentuk(HttpStatus.NOT_FOUND, e.getMessage());
    }

    private ResponseEntity<KesalahanApi> bentuk(HttpStatus s, String pesan) {
        return ResponseEntity.status(s).body(new KesalahanApi(s.value(), pesan, Map.of()));
    }
}