package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/peminjaman")
@Profile("jdbc")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(r));
    }

    @PostMapping("/{id}/setujui")
    public PeminjamanResponse setujui(@PathVariable("id") String id,
            @RequestParam(name = "peran", defaultValue = "PETUGAS") String peran) {
        return service.setujui(id, peran);
    }

    @PostMapping("/{id}/tolak")
    public PeminjamanResponse tolak(@PathVariable("id") String id) {
        return service.tolak(id);
    }

    @PostMapping("/{id}/batalkan")
    public PeminjamanResponse batalkan(@PathVariable("id") String id) {
        return service.batalkan(id);
    }

    @PostMapping("/{id}/pinjam")
    public PeminjamanResponse pinjam(@PathVariable("id") String id) {
        return service.pinjam(id);
    }

    @PostMapping("/{id}/kembalikan")
    public PeminjamanResponse kembalikan(@PathVariable("id") String id,
            @RequestParam(name = "kondisi") Kondisi kondisi,
            @RequestParam(name = "waktu", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime waktu) {
        return service.kembalikan(id, kondisi, waktu);
    }
}