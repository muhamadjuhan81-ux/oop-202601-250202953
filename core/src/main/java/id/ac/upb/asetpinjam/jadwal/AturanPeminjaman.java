package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.model.Kondisi;
import java.time.Duration;
import java.time.LocalDateTime;

/** Keputusan aturan ambigu yang berupa perhitungan (lihat docs/asumsi.md). */
public final class AturanPeminjaman {

    private AturanPeminjaman() {
    }

    /** A-02: keterlambatan dibulatkan ke atas per 24 jam. */
    public static int hariTerlambat(LocalDateTime selesai, LocalDateTime kembali) {
        long menit = Duration.between(selesai, kembali).toMinutes();
        return menit <= 0 ? 0 : (int) ((menit + 1439) / 1440);
    }

    /** A-04: kondisi yang memburuk menjadi tanggungan peminjam. */
    public static boolean ditanggungPeminjam(Kondisi awal, Kondisi akhir) {
        return akhir.ordinal() > awal.ordinal();
    }
}