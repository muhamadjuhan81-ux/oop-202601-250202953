package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcDaftarPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("jdbc")
public class LaporanPeriodeService {

    public record Laporan(LocalDate dari, LocalDate sampai, int total,
            Map<String, Long> perStatus, Map<String, Long> perJenis) {
    }

    private final JdbcDaftarPeminjamanDAO dao =
            new JdbcDaftarPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru));

    /** Peminjaman yang tanggal mulainya berada di antara dari dan sampai (inklusif). */
    public Laporan buat(LocalDate dari, LocalDate sampai) {
        if (sampai.isBefore(dari)) {
            throw new IllegalArgumentException("tanggal sampai tidak boleh sebelum dari");
        }
        List<Peminjaman> data = dao.semua().stream()
                .filter(p -> !p.getMulai().toLocalDate().isBefore(dari)
                        && !p.getMulai().toLocalDate().isAfter(sampai))
                .toList();
        return new Laporan(dari, sampai, data.size(),
                data.stream().collect(Collectors.groupingBy(
                        p -> p.getStatus().name(), Collectors.counting())),
                data.stream().collect(Collectors.groupingBy(
                        p -> p.getAset().getJenis().name(), Collectors.counting())));
    }
}