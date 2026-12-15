package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk aset.
 * Semua query memakai PreparedStatement, try-with-resources, dan SQLException
 * dibungkus DataAksesException. Objek dibuat dari baris database lewat AsetFactory.
 * Pemetaan hierarki: single table, kolom jenis menentukan kolom khusus yang dipakai.
 */
public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = """
                INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                                  nomor_inventaris, laboratorium, tingkat_risiko)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());

            // Kolom khusus jenis: awalnya NULL, lalu diisi sesuai jenis aset.
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);

            switch (aset.getJenis()) {
                case RUANG -> ps.setInt(6, ((Ruang) aset).getKapasitas());
                case LAPTOP -> {
                    Laptop l = (Laptop) aset;
                    ps.setString(7, l.getSpesifikasi());
                    ps.setString(8, l.getNomorInventaris());
                }
                case ALAT_LAB -> {
                    AlatLab a = (AlatLab) aset;
                    ps.setString(9, a.getLaboratorium());
                    ps.setString(10, a.getTingkatRisiko().name());
                }
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            // Termasuk pelanggaran PRIMARY KEY (kode ganda).
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = """
                SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                       nomor_inventaris, laboratorium, tingkat_risiko
                FROM aset WHERE kode = ?
                """;
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(dariBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = """
                SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                       nomor_inventaris, laboratorium, tingkat_risiko
                FROM aset ORDER BY kode
                """;
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Aset> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    /** Membuat objek Aset dari satu baris hasil query lewat AsetFactory. */
    private Aset dariBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        try {
            JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
            Aset aset = switch (jenis) {
                case RUANG -> AsetFactory.buat(jenis, kode, nama,
                        String.valueOf(rs.getInt("kapasitas")));
                case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                        rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
                case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                        rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
            };
            aset.setStatus(StatusAset.valueOf(rs.getString("status")));
            aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
            return aset;
        } catch (IllegalArgumentException e) {
            throw new DataAksesException("Data aset " + kode + " di database tidak valid", e);
        }
    }
}
