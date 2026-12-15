# Catatan Minggu 11 : Persistensi Data: DAO dan JDBC


## Yang saya kerjakan
Minggu ini saya mengisi dua kelas, yaitu JdbcAsetDAO dan JdbcPeminjamanDAO. Keduanya dipakai untuk menyimpan, mencari, mengubah, dan menghapus data aset dan peminjaman di database PostgreSQL. Database saya jalankan lewat Docker.

## Keputusan desain
Semua jenis aset (Ruang, Laptop, Alat Lab) disimpan di satu tabel. Kolom jenis menandai tipe asetnya, dan kolom khusus yang tidak dipakai diisi kosong (NULL). Saya memilih ini karena skema dari dosen sudah seperti itu, jadi saya tidak mengubah skema. Saat membaca data, kolom jenis menentukan data apa yang dikirim ke AsetFactory untuk membuat objeknya. Pada simpan peminjaman, saya memakai transaksi supaya data peminjam dan peminjaman tersimpan bersama atau batal bersama. Skema tidak diubah, jadi tidak ada tambahan di docs/asumsi.md.

## Kendala
Kendala pertama, tes sempat dilewati (skipped) walaupun tampak berhasil. Ternyata variabel DB_URL, DB_USER, dan DB_PASSWORD hanya berlaku di satu terminal, sedangkan saya menjalankan tes di terminal baru. Setelah saya atur ulang di terminal yang sama, tesnya berjalan. Kendala kedua, saya mengubah password di file .env setelah database menyala, padahal password lama masih dipakai database. Saya mengatasinya dengan menjalankan docker compose down -v lalu docker compose up -d.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: JdbcAsetDAO, JdbcPeminjamanDAO, serta panduan menjalankan Docker dan tes.
- Prompt utama: 
    - beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 11, jelaskan langkah langkah pengerjaannya, jelaskan sesuia dengan ketentuan tugas , gunakan bahasa yang mudah dipahami
    - bagaimana cara menjalankan dokernya?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak bayak yang saya ubah
- Satu hal yang saya pahami lebih baik sekarang:  DAO membuat urusan database terpisah dari bagian program lainnya. Jadi bagian lain cukup memanggil metode seperti simpan atau cariByKode tanpa perlu tahu cara kerja SQL-nya.


## Dokumentasi 

![alt text](assets/11.png)

![alt text](assets/11.2.png)