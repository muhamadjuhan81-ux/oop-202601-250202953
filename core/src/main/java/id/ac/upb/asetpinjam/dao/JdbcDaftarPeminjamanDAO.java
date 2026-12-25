package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Tambahan query: daftar peminjaman dan pencarian peminjam. */
public class JdbcDaftarPeminjamanDAO extends JdbcPeminjamanDAO {

    private final Supplier<Connection> sumber;

    public JdbcDaftarPeminjamanDAO(Supplier<Connection> sumber, AsetDAO asetDao) {
        super(sumber, asetDao);
        this.sumber = sumber;
    }

    public List<Peminjaman> semua() {
        List<String> daftarId = new ArrayList<>();
        try (Connection c = sumber.get();
             PreparedStatement ps = c.prepareStatement("SELECT id FROM peminjaman ORDER BY mulai");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarId.add(rs.getString("id"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar peminjaman", e);
        }
        return daftarId.stream().map(id -> cariById(id).orElseThrow()).toList();
    }

    public Optional<Peminjam> cariPeminjam(String id) {
        try (Connection c = sumber.get();
             PreparedStatement ps = c.prepareStatement("SELECT id, nama FROM peminjam WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Peminjam(rs.getString("id"), rs.getString("nama")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam " + id, e);
        }
    }
}