# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Minggu ini saya mengisi AsetFactory.buat supaya bisa membuat Ruang, Laptop, dan Alat Lab dari satu tempat, dan menolak data yang salah. Saya juga mengubah LayananDenda supaya aturan dendanya dikirim lewat konstruktor, bukan ditulis langsung di dalamnya. Lalu saya menulis 9 tes sendiri di PolaDanDendaTest. Tes yang saya lakukan di folder mahasiswa semuanya lulus.

## Keputusan desain
Di AsetFactory, saya mengecek jenis yang null paling awal, karena kalau tidak, Java akan memberi error yang berbeda dari yang diminta tugas. Angka yang tidak valid saya ubah menjadi pesan error yang jelas. Untuk bentrok jadwal, saya tetap memakai keputusan di docs/asumsi.md: peminjaman yang selesai jam 11:00 dan yang mulai jam 11:00 tidak dianggap bentrok. Tesnya adalah selesaiSamaDenganMulai di BatasBentrokTest.

## Kendala
Awalnya 4 tes dosen gagal sekaligus dengan pesan "missing type TingkatRisiko". Ternyata saya lupa menulis import TingkatRisiko di AsetFactory, setelah import ditambah, semua tes lulus.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetFactory.buat, LayananDenda, PolaDanDendaTest
- Prompt utama:
    - beperanlah sebagai seorang pembimbing, jelaskan apa yang dimaksud dari tugas minggu 10 dan tujuannya, jelaskan langkah langkah pengerjaannya, jelaskan sesuia dengan ketentuan tugas, gunakan bahasa yang mudah dipahami
    - Cara mengatasi erornya bagaimana jelaskan?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak banyak yang saya ubah
- Satu hal yang saya pahami lebih baik sekarang: Dengan Strategy, LayananDenda tidak perlu tahu cara menghitung denda. Ia hanya meneruskan ke aturan yang diberikan, jadi aturannya bisa diganti tanpa mengubah kelasnya.

## Dokumentasi

![alt text](assets/10.png)

![alt text](assets/10.1.png)

![alt text](assets/10.2.png)