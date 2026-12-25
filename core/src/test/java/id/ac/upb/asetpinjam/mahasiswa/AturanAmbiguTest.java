package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.AturanPeminjaman;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week14")
class AturanAmbiguTest {

    private final LocalDateTime t = LocalDateTime.of(2027, 1, 4, 9, 0);
    private final Peminjam orang = new Peminjam("P-01", "Contoh");
    private final Aset laptop = new Laptop("L-1", "Laptop", "8GB", "INV-1");

    private Peminjaman buat(String id, int dariJam, int sampaiJam) {
        return new Peminjaman(id, orang, laptop, t.plusHours(dariJam), t.plusHours(sampaiJam));
    }

    @Test
    void a02_dibulatkanKeAtas() {
        assertEquals(0, AturanPeminjaman.hariTerlambat(t, t));
        assertEquals(1, AturanPeminjaman.hariTerlambat(t, t.plusMinutes(1)));
        assertEquals(2, AturanPeminjaman.hariTerlambat(t, t.plusHours(25)));
    }

    @Test
    void a03_asetSamaDuaKaliSehari() {
        JadwalPeminjaman j = new JadwalPeminjaman(1);
        j.ajukan(buat("1", 0, 1));
        assertDoesNotThrow(() -> j.ajukan(buat("2", 3, 4)));
    }

    @Test
    void a04_kerusakanDitanggungPeminjam() {
        assertTrue(AturanPeminjaman.ditanggungPeminjam(Kondisi.BAIK, Kondisi.RUSAK_RINGAN));
        assertFalse(AturanPeminjaman.ditanggungPeminjam(Kondisi.BAIK, Kondisi.BAIK));
    }

    @Test
    void a05_asetRusakBeratTidakBisaDiserahkan() {
        laptop.setKondisi(Kondisi.RUSAK_BERAT);
        assertFalse(laptop.bisaDipinjam());
    }

    @Test
    void a06_diajukanTidakBisaDibatalkan() {
        Peminjaman p = buat("1", 0, 1);
        assertThrows(StatusTidakSahException.class,
                () -> p.ubahStatus(StatusPeminjaman.DIBATALKAN));
    }

    @Test
    void a07_ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman j = new JadwalPeminjaman(1);
        Peminjaman lama = buat("1", 0, 2);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        j.tambah(lama);
        assertDoesNotThrow(() -> j.ajukan(buat("2", 0, 2)));
    }
}