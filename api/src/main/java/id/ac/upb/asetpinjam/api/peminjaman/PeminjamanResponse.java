package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

public record PeminjamanResponse(String id, String peminjamId, String asetKode,
        StatusPeminjaman status, long denda, boolean kerusakanDitanggungPeminjam) {

    static PeminjamanResponse dari(Peminjaman p, long denda, boolean tanggung) {
        return new PeminjamanResponse(p.getId(), p.getPeminjam().id(), p.getAset().getKode(),
                p.getStatus(), denda, tanggung);
    }
}