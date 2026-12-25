package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcDaftarPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.AturanPeminjaman;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("jdbc")
public class PeminjamanService {

    private final AsetRepository asetRepo;
    private final JdbcDaftarPeminjamanDAO dao =
            new JdbcDaftarPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru));
    private final LayananDenda denda = new LayananDenda(new DendaFlat());

    public PeminjamanService(AsetRepository asetRepo) {
        this.asetRepo = asetRepo;
    }

    public PeminjamanResponse ajukan(PeminjamanRequest r) {
        Aset aset = asetRepo.cariByKode(r.asetKode())
                .orElseThrow(() -> new NoSuchElementException("Aset tidak ditemukan"));
        Peminjam peminjam = dao.cariPeminjam(r.peminjamId())
                .orElseThrow(() -> new NoSuchElementException("Peminjam tidak ditemukan"));
        if (!aset.bisaDipinjam()) {
            throw new IllegalStateException("Aset sedang tidak bisa dipinjam");
        }
        Peminjaman baru = new Peminjaman("PJ-" + UUID.randomUUID().toString().substring(0, 8),
                peminjam, aset, r.mulai(), r.selesai());
        int batas = Varian.aktif().batasDurasiJam;
        if (aset.getJenis() == JenisAset.RUANG
                && Duration.between(r.mulai(), r.selesai()).toMinutes() > batas * 60L) {
            throw new IllegalArgumentException("Durasi ruang maksimal " + batas + " jam");
        }
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        dao.semua().stream()
                .filter(p -> p.getStatus() != StatusPeminjaman.DIKEMBALIKAN)
                .forEach(jadwal::tambah);
        jadwal.ajukan(baru);
        dao.simpan(baru);
        return PeminjamanResponse.dari(baru, 0, false);
    }

    /** FR-4: alat lab berisiko tinggi hanya boleh disetujui ADMIN. */
    public PeminjamanResponse setujui(String id, String peran) {
        Peminjaman p = cari(id);
        if (p.getAset() instanceof AlatLab a && a.getTingkatRisiko() == TingkatRisiko.TINGGI
                && !"ADMIN".equalsIgnoreCase(peran)) {
            throw new IllegalStateException("Alat lab risiko tinggi harus disetujui ADMIN");
        }
        if (p.getAset().getJenis() == JenisAset.LAPTOP) {
            int kuota = Varian.aktif().kuotaLaptop;
            long aktif = dao.semua().stream()
                    .filter(x -> x.getAset().getJenis() == JenisAset.LAPTOP
                            && x.getPeminjam().id().equals(p.getPeminjam().id())
                            && (x.getStatus() == StatusPeminjaman.DISETUJUI
                                || x.getStatus() == StatusPeminjaman.DIPINJAM))
                    .count();
            if (aktif >= kuota) {
                throw new KuotaHabisException(p.getPeminjam().id(), kuota);
            }
        }
        return ubah(p, StatusPeminjaman.DISETUJUI);
    }

    public PeminjamanResponse tolak(String id) {
        return ubah(cari(id), StatusPeminjaman.DITOLAK);
    }

    public PeminjamanResponse batalkan(String id) {
        return ubah(cari(id), StatusPeminjaman.DIBATALKAN);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = cari(id);
        Aset aset = p.getAset();
        if (!aset.bisaDipinjam()) {
            throw new IllegalStateException("Aset rusak atau belum dikembalikan");
        }
        PeminjamanResponse hasil = ubah(p, StatusPeminjaman.DIPINJAM);
        aset.setStatus(StatusAset.DIPINJAM);
        asetRepo.simpan(aset);
        return hasil;
    }

    public PeminjamanResponse kembalikan(String id, Kondisi kondisi, LocalDateTime waktu) {
        Peminjaman p = cari(id);
        Aset aset = p.getAset();
        boolean tanggung = AturanPeminjaman.ditanggungPeminjam(aset.getKondisi(), kondisi);
        int hari = AturanPeminjaman.hariTerlambat(p.getSelesai(),
                waktu == null ? LocalDateTime.now() : waktu);
        long nilai = denda.hitung(aset, hari);
        ubah(p, StatusPeminjaman.DIKEMBALIKAN);
        aset.setKondisi(kondisi);
        aset.setStatus(kondisi == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);
        asetRepo.simpan(aset);
        return PeminjamanResponse.dari(p, nilai, tanggung);
    }

    private Peminjaman cari(String id) {
        return dao.cariById(id)
                .orElseThrow(() -> new NoSuchElementException("Peminjaman tidak ditemukan"));
    }

    private PeminjamanResponse ubah(Peminjaman p, StatusPeminjaman baru) {
        p.ubahStatus(baru);
        dao.perbaruiStatus(p.getId(), baru);
        return PeminjamanResponse.dari(p, 0, false);
    }
}