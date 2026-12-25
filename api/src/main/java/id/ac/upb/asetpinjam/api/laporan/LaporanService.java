package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class LaporanService {

    private final AsetRepository repository;

    public LaporanService(AsetRepository repository) {
        this.repository = repository;
    }

    public Map<String, Long> asetPerJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(
                        aset -> aset.getJenis().name(), Collectors.counting()));
    }
}