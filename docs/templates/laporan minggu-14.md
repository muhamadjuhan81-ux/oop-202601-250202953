## 1. Tujuan dan ruang lingkup
Minggu ini saya menggabungkan lapisan API, service, DAO, dan PostgreSQL menjadi satu aplikasi yang dapat dijalankan dengan Docker Compose. Saya juga menambahkan fitur peminjaman, ubah dan cari aset, serta laporan per periode.

## 2. Desain
Alur aplikasi: controller -> service -> repository/DAO -> PostgreSQL.

- JdbcAsetRepository menyimpan aset ke database dan hanya aktif pada profil jdbc, sehingga tes lama tetap memakai memori.
- PeminjamanService memeriksa durasi, bentrok, kuota, perubahan status, dan denda.
- Controller tidak berisi SQL maupun aturan bisnis.

![Class diagram](../uml/class_diagram.drawio.png)

![Sequence diagram](../uml/sequence_peminjaman.drawio.png)

## 3. Hasil
Semua tes lulus (80 tes core dan 13 tes API). Sistem juga berhasil dijalankan dari database kosong dengan docker compose up --build.

![Hasil tes](dokumentasi/14.1.png)

![Container](dokumentasi/14.2.png)

![Swagger](dokumentasi/14.3.png)

Commit: https://github.com/muhamadjuhan81-ux/oop-202601-250202953/commit/9721649

| FR | Kebutuhan | Status |
|---|---|---|
| FR-1 | Tambah, ubah, hapus, cari aset | Terpenuhi |
| FR-2 | Ajukan peminjaman | Terpenuhi |
| FR-3 | Validasi bentrok, kuota, durasi | Terpenuhi |
| FR-4 | Persetujuan sesuai jenis aset | Sebagian: peran ADMIN belum memakai login |
| FR-5 | Serah terima dan pengembalian | Terpenuhi |
| FR-6 | Denda dengan pola Strategy | Terpenuhi, endpoint memakai DendaFlat |
| FR-7 | Laporan per periode dan jenis | Terpenuhi |

## 4. Keputusan dan asumsi
- Keputusan untuk aturan A-01 sampai A-07 ada di docs/asumsi.md. Contohnya, keterlambatan dibulatkan ke atas per 24 jam.

- Keterbatasan: nilai denda belum disimpan ke database, status TERLAMBAT belum diisi otomatis, dan aset yang sedang dipinjam masih dapat diubah kondisinya.

## 5. Kendala dan solusi
1. Service api tidak berjalan karena docker-compose.yml masih versi lama. Saya menulis ulang file tersebut dan memeriksanya dengan docker compose config --services.
2. Tes DAO dilewati karena DB_URL belum diatur. Saya mengisi variabel lingkungan sebelum menjalankan tes.
3. Build Docker gagal karena internet terputus. Saya menambahkan cache Maven pada Dockerfile lalu mengulang build.

## 6. Refleksi
Jika mengulang, saya akan melakukan commit pada setiap tahap, sehingga perubahan lebih mudah dilacak dan dipulihkan jika ada kesalahan.