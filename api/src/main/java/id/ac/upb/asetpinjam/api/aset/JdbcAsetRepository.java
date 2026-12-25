package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/** Penyimpanan aset di PostgreSQL. Hanya aktif pada profil "jdbc". */
@Repository
@Primary
@Profile("jdbc")
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO dao = new JdbcAsetDAO(Koneksi::baru);

    /** Kode baru disimpan, kode lama diperbarui. */
    @Override
    public void simpan(Aset aset) {
        if (dao.cariByKode(aset.getKode()).isPresent()) {
            dao.perbarui(aset);
        } else {
            dao.simpan(aset);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}