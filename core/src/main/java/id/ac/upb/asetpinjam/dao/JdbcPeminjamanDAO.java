package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk peminjaman. Aturan sama dengan JdbcAsetDAO.
 * Keputusan: peminjam dibaca lewat JOIN, aset dimuat lewat AsetDAO
 * (setelah koneksi pertama ditutup).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sqlPeminjam = """
                INSERT INTO peminjam (id, nama) VALUES (?, ?)
                ON CONFLICT (id) DO NOTHING
                """;
        String sqlPeminjaman = """
                INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = sumberKoneksi.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sqlPeminjam)) {
                    ps.setString(1, peminjaman.getPeminjam().id());
                    ps.setString(2, peminjaman.getPeminjam().nama());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(sqlPeminjaman)) {
                    ps.setString(1, peminjaman.getId());
                    ps.setString(2, peminjaman.getPeminjam().id());
                    ps.setString(3, peminjaman.getAset().getKode());
                    ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
                    ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
                    ps.setString(6, peminjaman.getStatus().name());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = """
                SELECT p.aset_kode, p.mulai, p.selesai, p.status,
                       pm.id AS peminjam_id, pm.nama AS peminjam_nama
                FROM peminjaman p
                JOIN peminjam pm ON pm.id = p.peminjam_id
                WHERE p.id = ?
                """;

        String asetKode;
        Peminjam peminjam;
        LocalDateTime mulai;
        LocalDateTime selesai;
        String status;

        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                asetKode = rs.getString("aset_kode");
                peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
                mulai = rs.getTimestamp("mulai").toLocalDateTime();
                selesai = rs.getTimestamp("selesai").toLocalDateTime();
                status = rs.getString("status");
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }

        // Koneksi di atas sudah ditutup, jadi aman memanggil AsetDAO.
        Aset aset = asetDao.cariByKode(asetKode).orElseThrow(() ->
                new DataAksesException(
                        "Aset " + asetKode + " untuk peminjaman " + id + " tidak ditemukan", null));
        try {
            Peminjaman hasil = new Peminjaman(id, peminjam, aset, mulai, selesai);
            hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(status));
            return Optional.of(hasil);
        } catch (IllegalArgumentException e) {
            throw new DataAksesException("Data peminjaman " + id + " di database tidak valid", e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}
