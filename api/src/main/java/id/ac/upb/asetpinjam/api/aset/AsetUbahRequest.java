package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AsetUbahRequest(
        @NotBlank(message = "nama wajib diisi") String nama,
        @NotNull(message = "kondisi wajib diisi") Kondisi kondisi) {
}