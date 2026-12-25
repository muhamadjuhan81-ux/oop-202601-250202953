package id.ac.upb.asetpinjam.api.laporan;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final LaporanService service;

    public LaporanController(LaporanService service) {
        this.service = service;
    }

    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return service.asetPerJenis();
    }
}