# Catatan Minggu 13: REST API Lanjutan dan Modern OOP



## Yang saya kerjakan

Saya menambahkan anotasi validasi di AsetReques, mengisi GlobalExceptionHandler supaya semua error memakai bentuk KesalahanApi, dan membuat endpoint /api/laporan/aset-per-jenis dengan stream. Saya juga membuat kelas generik HasilHalaman<T> di folder common. Selain itu saya menambah @Valid di AsetController dan pengecekan kode ganda di AsetService.


## Keputusan desain
- Validasi hanya di jenis, kode, dan nama karena wajib untuk semua jenis. Atribut lain (misalnya kapasitas) hanya dipakai jenis tertentu, dan aturannya sudah dijaga AsetFactory dan Ruang.
- Cek kode ganda dilakukan setelah aset dibuat, supaya input salah tetap 400, bukan 409.
- HasilHalaman.java dibuat generik supaya satu kelas bisa dipakai untuk banyak tipe data.

## Kendala

- Sempat error kompilasi karena saya salah ketik tanda kurung di GlobalExceptionHandler. Saya baca pesan error di terminal, menemukan barisnya, memperbaikinya, lalu menjalankan uji.ps1 13`lagi sampai BUILD SUCCESS.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetRequest, GlobalExceptionHandler, LaporanController, HasilHalaman, dan perubahan kecil di AsetController dan AsetService
- Prompt utama:
    - Beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 13, jelaskan langkah langkah pengerjaannya, jelaskan sesuai dengan ketentuan tugas, gunakan bahasa yang mudah dipahami. 
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Kode dari AI sebagian besar saya pakai karena sudah sesuai tes.
- Satu hal yang saya pahami lebih baik sekarang: Semua error bisa dikumpulkan di satu tempat (GlobalExceptionHandler) supaya bentuknya seragam.

## Dokumentasi

![alt text](assets/13.1.png)

![alt text](assets/13.png)