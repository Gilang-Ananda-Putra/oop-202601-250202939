# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
- `AsetFactory.buat(jenis, kode, nama, atribut...)` membuat Ruang, Laptop, atau AlatLab dari urutan atribut: RUANG [kapasitas], LAPTOP [spesifikasi, nomorInventaris], ALAT_LAB [laboratorium, tingkatRisiko]. Jenis null, jumlah atribut salah, angka tidak valid, atau nama risiko yang tidak dikenal melempar `IllegalArgumentException`.
- `LayananDenda` menyimpan `AturanDenda` yang disuntikkan lewat konstruktor (field `final`), menolak `null`, dan `hitung` meneruskan ke strategi itu.
- 10 tes baru ditulis di `mahasiswa/FactoryDanDendaTest.java`: 6 untuk factory dan validasi, 3 untuk strategi denda, dan 1 untuk batas waktu bentrok lewat `ajukan`. Folder `mahasiswa/` sekarang berisi 23 tes.
- Laporan singkat ada di `docs/laporan-minggu-10.md`.

## Pola yang dipakai
- **Factory:** pemanggil tidak memakai `new Ruang(...)`, `new Laptop(...)`, atau `new AlatLab(...)` langsung, tetapi memanggil satu method dengan jenis dan atribut. Aturan pembuatan berada di satu tempat.
- **Strategy:** `AturanDenda` adalah antarmuka, `DendaFlat` dan `DendaProgresif` adalah dua implementasinya, dan `LayananDenda` adalah konteks yang tidak tahu implementasi mana yang dipakai.

## Cara factory memeriksa masukan
| Kasus | Hasil |
|---|---|
| jenis `null` | `IllegalArgumentException` |
| jumlah atribut tidak sesuai jenis (termasuk `null`) | `IllegalArgumentException` |
| kapasitas bukan bilangan bulat ("12.5", kosong, "banyak") | `IllegalArgumentException` |
| kapasitas 0 atau negatif | `IllegalArgumentException` dari konstruktor `Ruang` |
| spesifikasi, nomor inventaris, atau laboratorium kosong | `IllegalArgumentException` dari konstruktor model |
| tingkat risiko bukan nama enum persis ("tinggi") | `IllegalArgumentException` dengan daftar pilihan |

Factory hanya memeriksa jenis, jumlah atribut, dan konversi teks ke angka atau enum. Pemeriksaan isi atribut tetap di konstruktor model yang sudah ada, jadi aturan tidak ditulis dua kali.

## Keputusan desain
- **Factory memakai `switch` bentuk ekspresi tanpa `default`.**
  Kompilator memastikan semua nilai `JenisAset` tertangani. Bila kelak ada jenis aset baru, kasusnya harus ditambahkan sebelum program bisa dikompilasi.
- **Masukan teks diperlakukan ketat (A-06).**
  Kapasitas harus bilangan bulat murni dan tingkat risiko harus persis nama enum, supaya tidak ada data yang diubah diam-diam.
- **Kode aset disimpan apa adanya (A-02).**
  Factory tidak mengubah huruf atau membuang spasi, jadi pencarian dengan kode mentah tetap konsisten.
- **Strategi diinjeksikan lewat konstruktor, bukan dibuat di dalam `LayananDenda`.**
  Aturan denda bisa diganti tanpa mengubah kelas layanan, bahkan dengan lambda di tes.
- **`atribut == null` diubah menjadi larik kosong.**
  Pemanggilan `buat(RUANG, "R-1", "Aula", (String[]) null)` dihitung sebagai jumlah atribut salah, bukan `NullPointerException`.

## Kendala
- Pada pengerjaan pertama, tiga method bantu (`wajibJumlah`, `bilanganBulat`, `tingkatRisiko`) tertempel di dalam method `buat` karena kurung penutupnya tidak ada. Maven menampilkan `illegal start of expression`. Diperbaiki dengan menutup `buat` tepat setelah `};` milik `switch`.
- Setelah itu muncul `class, interface, enum, or record expected` karena satu kurung penutup menjadi berlebih di bagian bawah berkas. Dicek dengan menghitung pasangan `{` dan `}` per method dan mengikuti tanda merah di VS Code.
- Method bantu `tingkatRisiko` sempat tertulis tetapi tidak dipanggil, sementara `buat` masih memakai `TingkatRisiko.valueOf(data[1])` langsung. Akibatnya masukan huruf kecil memberi pesan bawaan Java yang tidak menyebut pilihan yang valid. Dipasang kembali supaya pesannya jelas.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: Arahan perubahan kode `AsetFactory.buat` dan `LayananDenda`; kerangka `FactoryDanDendaTest`; membaca pesan error kompilasi; penjelasan pola Factory dan Strategy; serta kerangka laporan, asumsi, dan catatan ini.
- Prompt utama: 
    1. Jelaskan dan berikan arahan perubahan kode, dengan asumsi tersebut dengan jelas.
    2. Menempelkan hasil `uji.ps1 -Minggu 10` berisi `COMPILATION ERROR` di `AsetFactory.java` dan meminta penjelasan.
    3. Buatkan saya catatan berdasarkan yang saya kerjakan
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
- Satu hal yang saya pahami lebih baik sekarang: LayananDenda tidak tahu apakah yang dipakai DendaFlat atau DendaProgresif. Ia hanya memanggil aturan.hitung(aset, hari). Karena strategi masuk lewat konstruktor, aturan denda bisa diganti, bahkan dengan lambda (aset, hari) -> 99L di tes, tanpa mengubah satu baris pun di LayananDenda."
