# Catatan Minggu 12: REST API Dasar dengan Spring Boot


## Yang saya kerjakan

Minggu ini saya melengkapi AsetService, AsetController, dan GlobalExceptionHandler. Hasilnya ada empat endpoint (tambah, lihat semua, lihat satu, hapus aset) yang sudah saya uji lewat tes dan Swagger.


## Keputusan desain

Data dari AsetRequest saya pindahkan ke AsetFactory memakai switch sesuai jenis aset, jadi hanya field yang dibutuhkan yang diambil. Nilai null saya teruskan apa adanya supaya pengecekan cukup di satu tempat (factory), lalu hasilnya 400. Sudah saya coba: POST ruang tanpa kapasitas menghasilkan 400.

## Kendala

Aplikasi sempat gagal jalan karena modul `core` belum terpasang, setelah saya jalankan `mvn -pl core -am install -DskipTests` akhirnya jadi.

## Penggunaan AI
- Alat yang dipakai:  Claude
- Bagian yang dibantu AI: AsetService, AsetController`, dan GlobalExceptionHandler
- Prompt utama:
    - Beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 12, jelaskan langkah langkah pengerjaannya, jelaskan sesuqi dengan ketentuan tugas , gunakan bahasa yang mudah dipahami.
    - Setelah aku melengkapi kode di 3 file tersebut, cara mengujinya gimana? Jelaskan bertahap,

- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak banyak yang saya ubah dari AI
- Satu hal yang saya pahami lebih baik sekarang: aset yang tidak ditemukan bisa dibuat menghasilkan 404 lewat GlobalExceptionHandler.

## Dokumentasi

![alt text](assets/12.png)

![alt text](assets/12.1.png)

![alt text](assets/12.2.png)
