package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * TODO minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
     public AsetResponse buat(AsetRequest permintaan) {
       Aset aset = AsetFactory.buat(
                permintaan.jenis(),
                permintaan.kode(),
                permintaan.nama(),
                susunAtribut(permintaan));
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
     public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }


    /** TODO minggu 12. */
    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }


 private String[] susunAtribut(AsetRequest p) {
        if (p.jenis() == null) {
            return new String[0]; // AsetFactory yang menolak jenis null
        }
        return switch (p.jenis()) {
            case RUANG -> new String[] {
                p.kapasitas() == null ? null : String.valueOf(p.kapasitas())
            };
            case LAPTOP -> new String[] { p.spesifikasi(), p.nomorInventaris() };
            case ALAT_LAB -> new String[] { p.laboratorium(), p.tingkatRisiko() };
        };
    }
}