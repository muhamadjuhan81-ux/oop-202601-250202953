package id.ac.upb.asetpinjam.api.common;

import java.util.List;
import java.util.function.Function;

/**
 * Pembungkus hasil halaman yang bisa dipakai untuk tipe data apa pun (aset, peminjaman, dst.).
 */
public record HasilHalaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    /** Mengubah isi halaman ke tipe lain (lambda), mis. Aset -> AsetResponse, tanpa mengubah info halaman. */
    public <R> HasilHalaman<R> ubah(Function<? super T, ? extends R> pengubah) {
        List<R> hasil = isi.stream().<R>map(pengubah).toList();
        return new HasilHalaman<>(hasil, halaman, ukuran, total);
    }
}