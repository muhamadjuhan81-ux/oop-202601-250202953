package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record PeminjamanRequest(
        @NotBlank String peminjamId,
        @NotBlank String asetKode,
        @NotNull LocalDateTime mulai,
        @NotNull LocalDateTime selesai) {
}