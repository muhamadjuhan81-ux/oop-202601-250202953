# Catatan Minggu 14: Integrasi Individu


## Yang saya kerjakan
- Menyambungkan penyimpanan aset ke PostgreSQL lewat JdbcAsetRepository.
- Menambah endpoint peminjaman, ubah dan cari aset, serta laporan per periode.
- Membuat Dockerfil dan memperluas docker-compose.yml untuk db dan api.
- Melengkapi tes, docs/asumsi.md, dan UML. Semua tes lulus.

## Keputusan desain
- Lapisan dipisah: controller -> service -> repository/DAO.
- JdbcAsetRepository memakai profil jdbc agar tes lama tetap memakai memori.
- Keterlambatan dibulatkan ke atas per 24 jam. Keputusan lain ada di docs/asumsi.md.
- Keterbatasan: nilai denda belum disimpan ke database, dan peran ADMIN belum memakai login.


## Kendala
- Service api tidak berjalan karena docker-compose.yml masih versi lama. Solusi: file ditulis ulang dan dicek dengan docker compose config --services.
- Tes DAO dilewati karena DB_URL belum diatur. Solusi: mengisi variabel lingkungan sebelum tes.
- Tes buatan sendiri tidak ikut berjalan. Solusi: menambahkan @Tag("week14").
- Build Docker gagal karena internet terputus. Solusi: menambahkan cache Maven di Dockerfile lalu build ulang.


## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: JdbcAsetRepository, PeminjamanService, PeminjamanController, LaporanPeriodeService, konfigurasi Docker,UML.
- Prompt utama:

    -beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 14, jelaskan langkah langkah pengerjaannya, jelaskan sesuai dengan ketentuan tugas , gunakan bahasa yang mudah dipahami
    - ini kenapa terus bagaimana cara mengatasinya dan jelaskan juga
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak banyak yang saya ubah dari ai karena sudah sesuai dengan tugas
- Satu hal yang saya pahami lebih baik sekarang: data yang disimpan di memori hilang saat aplikasi di-restart, sedangkan data di PostgreSQL tetap ada. Saya masih perlu mempelajari lagi alur antarlapisan dan Docker.

## Dokumentasi

![alt text](assets/14.1.png)

![alt text](assets/14.2.png)