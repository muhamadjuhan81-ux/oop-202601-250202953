package id.ac.upb.asetpinjam.api.laporan;

import java.time.LocalDate;
import org.springframework.context.annotation.Profile;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/laporan")
@Profile("jdbc")
public class LaporanPeriodeController {

    private final LaporanPeriodeService service;

    public LaporanPeriodeController(LaporanPeriodeService service) {
        this.service = service;
    }

    @GetMapping("/periode")
    public LaporanPeriodeService.Laporan periode(
            @RequestParam(name = "dari") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam(name = "sampai") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai) {
        return service.buat(dari, sampai);
    }
}