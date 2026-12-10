package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
     public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }

        switch (jenis) {
            case RUANG:
                cekJumlahAtribut(atribut, 1);
                return new Ruang(kode, nama, ubahKeAngka(atribut[0]));
            case LAPTOP:
                cekJumlahAtribut(atribut, 2);
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            case ALAT_LAB:
                cekJumlahAtribut(atribut, 2);
                return new AlatLab(kode, nama, atribut[0], ubahKeRisiko(atribut[1]));
            default:
                throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenis);
        }
    }

    private static void cekJumlahAtribut(String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "Jumlah atribut harus " + diharapkan + " tetapi diberi " + atribut.length);
        }
    }

    private static int ubahKeAngka(String teks) {
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka: " + teks);
        }
    }

    private static TingkatRisiko ubahKeRisiko(String teks) {
        try {
            return TingkatRisiko.valueOf(teks);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak valid: " + teks);
        }
    }
}