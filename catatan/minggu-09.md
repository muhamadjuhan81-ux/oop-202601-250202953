# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Saya mengubah tiga exception (PeminjamanBentrokException, KuotaHabisException, StatusTidakSahException) supaya pesannya jelas dan tidak lagi berisi TODO. Saya juga mengisi ubahStatus di Peminjaman agar status hanya bisa berpindah sesuai aturan bisnis, dan mengisi ajukan di JadwalPeminjaman untuk memeriksa bentrok dan kuota laptop sebelum peminjaman ditambahkan dan setelah di tes minggu 9 berhasil.

## Keputusan desain

- Cek dulu, ubah belakangan. Semua pemeriksaan dilakukan lebih dulu. Status atau jadwal baru diubah di akhir, jadi kalau gagal, datanya tetap seperti semula.

- DIAJUKAN tidak dihitung kuota. Pengajuan belum tentu disetujui, jadi belum dianggap sedang memegang laptop.

- DITOLAK dan DIBATALKAN tidak menempati jadwal. Peminjaman yang ditolak atau dibatalkan tidak jadi terjadi, jadi tidak boleh menghalangi orang lain.

- Dua keputusan di atas sudah saya buktikan dengan tiga tes di mahasiswa/KeputusanMinggu09Test.java, dan semuanya lulus.

## Kendala

Awalnya beberapa tes minggu 9 gagal dengan pesan "constructor StatusTidakSahException is undefined". Ternyata file StatusTidakSahException.java belum saya perbaiki. Setelah saya ubah konstruktornya dan jalankan tes lagi, semuanya lulus.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: PeminjamanBentrokException, KuotaHabisException, StatusTidakSahException, Peminjaman.ubahStatus, dan JadwalPeminjaman.ajukan, KeputusanMinggu09Test.
- Prompt utama:
  - Beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 9, jelaskan langkah langkah pengerjaannya, jelaskan sesuia dengan ketentuan tugas , gunakan bahasa yang mudah dipahami.
  - Carikan penyebab erornya apa dan jelaskan cara untuk memperbaikinya.
  - jelaskan apa yang di maksud dengan Exception Handling, gunakan bahasa yang mudah dipahami
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada banyak perubahan yang saya lakukan, AI menyarankan tes tambahan untuk dua keputusan desain, lalu saya buat dan jalankan, hasilnya tes lulus.
- Satu hal yang saya pahami lebih baik sekarang: exception handling, yaitu cara program menangani kesalahan supaya tidak berhenti mendadak dan datanya tidak rusak.

## Dokumentasi

![alt text](assets/9.png)

![alt text](assets/9.1.png)

![alt text](assets/9.2.png)