package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman ada : daftar) {
            if (ada.getAset().getKode().equals(baru.getAset().getKode())
                    && baru.getMulai().isBefore(ada.getSelesai())
                    && ada.getMulai().isBefore(baru.getSelesai())) {
                return true;
            }
        }
        return false;
    }

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
       List<Peminjaman> urut = new ArrayList<>(daftar);
        urut.sort(Comparator.comparing(Peminjaman::getMulai));
        return urut;
    }

    /** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
       Map<String, List<Peminjaman>> hasil = new HashMap<>();
        for (Peminjaman p : daftar) {
            String kode = p.getAset().getKode();
            if (!hasil.containsKey(kode)) {
                hasil.put(kode, new ArrayList<>());
            }
            hasil.get(kode).add(p);
        }
        return hasil;
    }

    /** TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
      return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    public void ajukan(Peminjaman baru) {
       for (Peminjaman ada : daftar) {
            boolean menempatiJadwal = ada.getStatus() != StatusPeminjaman.DITOLAK
                    && ada.getStatus() != StatusPeminjaman.DIBATALKAN;
            if (menempatiJadwal
                    && ada.getAset().getKode().equals(baru.getAset().getKode())
                    && baru.getMulai().isBefore(ada.getSelesai())
                    && ada.getMulai().isBefore(baru.getSelesai())) {
                throw new PeminjamanBentrokException(baru.getAset().getKode());
            }
        }

        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            int aktif = 0;
            for (Peminjaman ada : daftar) {
                boolean statusAktif = ada.getStatus() == StatusPeminjaman.DISETUJUI
                        || ada.getStatus() == StatusPeminjaman.DIPINJAM;
                if (statusAktif
                        && ada.getPeminjam().id().equals(baru.getPeminjam().id())
                        && ada.getAset().getJenis() == JenisAset.LAPTOP) {
                    aktif++;
                }
            }
            if (aktif >= kuotaLaptop) {
                throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
            }
        }

        daftar.add(baru);
    }
}
