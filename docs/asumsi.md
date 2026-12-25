# Asumsi dan Keputusan Desain

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Kalau satu peminjaman selesai tepat pada jam peminjaman lain mulai, keduanya boleh.
- Alasan: Waktu selesai saya anggap bukan bagian dari pemakaian, jadi rentangnya dihitung dari mulai sampai sebelum selesai. Dengan begitu peminjam berikutnya bisa langsung memakai aset tanpa menunggu jeda, seperti jadwal kuliah yang berurutan.
- Dampak ke kode: Method bentrok dan ajukan di JadwalPeminjaman memakai perbandingan "sebelum" (isBefore), bukan "sebelum atau sama dengan", sehingga jam yang sama tidak dihitung bentrok.
- Tes yang membuktikan: selesaiSamaDenganMulai di mahasiswa/BatasBentrokTest.java

## A-02: pembulatan keterlambatan
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam?
- Keputusan: Dibulatkan ke atas per 24 jam (1 menit = 1 hari, 25 jam = 2 hari).
- Alasan: Perhitungannya sederhana dan mendorong pengembalian tepat waktu.
- Dampak ke kode: AturanPeminjaman.hariTerlambat
- Tes yang membuktikan: a02_dibulatkanKeAtas di mahasiswa/AturanAmbiguTest.java

## A-03: aset yang sama dua kali sehari
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, asalkan jadwalnya tidak bentrok.
- Alasan: Aset bisa dibutuhkan untuk dua kegiatan berbeda pada hari yang sama.
- Dampak ke kode: JadwalPeminjaman.ajukan
- Tes yang membuktikan: a03_asetSamaDuaKaliSehari di mahasiswa/AturanAmbiguTest.java

## A-04: kerusakan tanpa saksi
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Peminjam. Sistem hanya menandai, belum menghitung biayanya.
- Alasan: Aset menjadi tanggung jawab peminjam sejak serah terima.
- Dampak ke kode: AturanPeminjaman.ditanggungPeminjam, PeminjamanService.kembalikan
- Tes yang membuktikan: a04_kerusakanDitanggungPeminjam di mahasiswa/AturanAmbiguTest.java

## A-05: aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah disetujui bila aset rusak sebelum serah terima?
- Keputusan: Jika rusak berat, serah terima ditolak dan petugas membatalkan pengajuan.
- Alasan: Aset rusak berat tidak boleh dipinjamkan.
- Dampak ke kode: PeminjamanService.pinjam dan batalkan
- Tes yang membuktikan: a05_asetRusakBeratTidakBisaDiserahkan di mahasiswa/AturanAmbiguTest.java

## A-06: pembatalan
- Pertanyaan: Apakah pembatalan mendadak disanksi? Bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: Tanpa sanksi. DIAJUKAN tidak bisa langsung DIBATALKAN.
- Alasan: Mengikuti daftar perpindahan status yang sah; pengajuan yang belum disetujui cukup ditolak.
- Dampak ke kode: Peminjaman.ubahStatus
- Tes yang membuktikan: a06_diajukanTidakBisaDibatalkan di mahasiswa/AturanAmbiguTest.java

## A-07: jadwal dan kuota
- Pertanyaan: Apakah DITOLAK/DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: DITOLAK/DIBATALKAN tidak menempati jadwal. DIAJUKAN tidak dihitung dalam kuota.
- Alasan: Kuota hanya untuk peminjaman aktif dan dicek lagi saat disetujui.
- Dampak ke kode: JadwalPeminjaman.ajukan, PeminjamanService.setujui
- Tes yang membuktikan: a07_ditolakTidakMenempatiJadwal di mahasiswa/AturanAmbiguTest.java


Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan:
- Alasan: 
- Dampak ke kode: 
- Tes yang membuktikan: 

## Asumsi lain

- Rumus denda progresif = flat + (flat × hari / 10)

  Alasan: setiap 10 hari terlambat menambah satu kali denda flat, supaya keterlambatan yang lama dikenai denda lebih berat.

