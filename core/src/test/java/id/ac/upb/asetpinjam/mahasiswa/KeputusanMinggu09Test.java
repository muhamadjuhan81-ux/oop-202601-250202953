package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class KeputusanMinggu09Test {

    private final Peminjam budi = new Peminjam("P1", "Budi");
    private final LocalDateTime jam9 = LocalDateTime.of(2026, 1, 1, 9, 0);
    private final LocalDateTime jam11 = LocalDateTime.of(2026, 1, 1, 11, 0);

    private Peminjaman pinjam(String id, Ruang ruang) {
        return new Peminjaman(id, budi, ruang, jam9, jam11);
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        Ruang ruang = new Ruang("R1", "Ruang A", 30);
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        Peminjaman pertama = pinjam("A", ruang);
        jadwal.ajukan(pertama);
        pertama.ubahStatus(StatusPeminjaman.DISETUJUI);
        pertama.ubahStatus(StatusPeminjaman.DIBATALKAN);

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", ruang)));
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        Ruang ruang = new Ruang("R1", "Ruang A", 30);
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        Peminjaman pertama = pinjam("A", ruang);
        jadwal.ajukan(pertama);
        pertama.ubahStatus(StatusPeminjaman.DITOLAK);

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", ruang)));
    }

    @Test
    void diajukanTidakDihitungKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1); // kuota 1 laptop
        Laptop laptop1 = new Laptop("L1", "Laptop 1", "i5", "INV-1");
        Laptop laptop2 = new Laptop("L2", "Laptop 2", "i5", "INV-2");

        jadwal.ajukan(new Peminjaman("A", budi, laptop1, jam9, jam11)); // masih DIAJUKAN

        assertDoesNotThrow(
                () -> jadwal.ajukan(new Peminjaman("B", budi, laptop2, jam9, jam11)));
    }
}