package id.ac.upb.asetpinjam.api.aset;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aset")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buat(permintaan));
    }

    @GetMapping
    public List<AsetResponse> semua(@RequestParam(name = "nama", required = false) String nama) {
        return service.semua(nama);
    }

    @GetMapping("/{kode}")
    public AsetResponse cari(@PathVariable("kode") String kode) {
        return service.cari(kode);
    }

    @PutMapping("/{kode}")
    public AsetResponse ubah(@PathVariable("kode") String kode,
            @Valid @RequestBody AsetUbahRequest permintaan) {
        return service.ubah(kode, permintaan);
    }

    @DeleteMapping("/{kode}")
    public ResponseEntity<Void> hapus(@PathVariable("kode") String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}