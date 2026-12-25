package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    public AsetResponse buat(AsetRequest permintaan) {
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(),
                permintaan.nama(), susunAtribut(permintaan));
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    public AsetResponse cari(String kode) {
        return AsetResponse.dari(ambil(kode));
    }

    /** Semua aset, atau yang namanya mengandung kata tertentu. */
    public List<AsetResponse> semua(String nama) {
        String kata = nama == null ? "" : nama.toLowerCase();
        return repository.semua().stream()
                .filter(a -> a.getNama().toLowerCase().contains(kata))
                .map(AsetResponse::dari)
                .toList();
    }

    public AsetResponse ubah(String kode, AsetUbahRequest permintaan) {
        Aset aset = ambil(kode);
        aset.setNama(permintaan.nama());
        aset.setKondisi(permintaan.kondisi());
        if (permintaan.kondisi() == Kondisi.RUSAK_BERAT) {
            aset.setStatus(StatusAset.RUSAK);
        } else if (aset.getStatus() == StatusAset.RUSAK) {
            aset.setStatus(StatusAset.TERSEDIA);
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private Aset ambil(String kode) {
        return repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    private String[] susunAtribut(AsetRequest p) {
        if (p.jenis() == null) {
            return new String[0];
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