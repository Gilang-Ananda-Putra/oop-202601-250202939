# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
- Mengisi `AsetService` (buat, cari, semua, hapus) dan `AsetController` (POST, GET daftar, GET per kode, DELETE) di modul `api`.
- Menambah pemetaan `AsetTidakDitemukanException` ke 404 dan `AsetSudahAdaException` ke 409 di `GlobalExceptionHandler`.
- Menulis entri A-09 di `docs/asumsi.md` tentang pemetaan `AsetRequest` ke atribut `AsetFactory`.

## Alur permintaan
Permintaan HTTP masuk ke `AsetController`, diteruskan ke `AsetService`, lalu `AsetService` memanggil `AsetFactory` (membuat objek) dan `AsetRepository` (menyimpan, memakai `InMemoryAsetRepository`). Hasilnya diubah menjadi `AsetResponse` sebelum dikembalikan. Controller tidak berisi logika: status 201 dan 204 diatur di sana, sedangkan 404 dan 409 berasal dari exception yang diterjemahkan `GlobalExceptionHandler`.

## Keputusan desain
- Atribut null diteruskan sebagai null ke `AsetFactory`, tidak lewat `String.valueOf`, agar tidak menjadi teks "null" dan pemeriksaannya tetap di satu tempat (lihat A-09).
- Cek kode ganda sudah dipasang di `AsetService.buat` sejak sekarang, jadi Minggu 13 tidak perlu mengubah service.
- Mapping 409 ikut ditambahkan agar kode ganda tidak berakhir sebagai 500.

## Kendala
- Kompilasi pertama modul `api` gagal dengan pesan `unnamed classes are a preview feature` di `AsetController`. Penyebabnya ada satu tanda `}` berlebih setelah method `semua()` yang menutup class terlalu cepat. Satu `}` dihapus.
- Di `AsetService` ada beberapa salah ketik: `sqitch` (seharusnya `switch`), `laboraterium` dan `p.TingkatRisiko` (seharusnya `laboratorium` dan `tingkatRisiko()`), `AsetResponse.from` (seharusnya `dari`), serta `repository.ada(...)` yang tidak ada di `AsetRepository`. Kurung penutup class juga hilang. Semuanya diperbaiki dengan membaca pesan `COMPILATION ERROR` baris demi baris.
- `spring-boot:run` tidak pernah "selesai" dan terminal tampak menggantung. Ternyata itu normal karena server tetap hidup sampai dihentikan dengan `Ctrl+C`.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: Pembahasan kerangka `AsetService`, `AsetController`, dan `GlobalExceptionHandler`; penjelasan alur controller–service–repository; pemeriksaan kode, .
- Prompt utama: 
    1. berdasarkan tugas yang saya kirim, melakukan apa saja, jelaskan:
    2. Menempelkan `AsetService`, `AsetController`, dan `GlobalExceptionHandler` dengan permintaan "cek apakah ada kesalahan"
    3. Menempelkan log `COMPILATION ERROR` dari `uji.ps1 -Minggu 12`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menunda tes untuk kasus kapasitas kosong sampai Minggu 13, karena `IllegalArgumentException` baru dipetakan ke 400 di minggu itu. Kalau ditulis sekarang, tes itu akan menguji respons 500 yang salah.
- Satu hal yang saya pahami lebih baik sekarang:controller, service, dan repository dipisah supaya tiap lapisan punya satu tugas. Karena `AsetService` hanya bergantung pada interface `AsetRepository`, `InMemoryAsetRepository` bisa diganti JDBC di Minggu 14 tanpa mengubah controller.

## Hasil tes

- `.\scripts\uji.ps1 -Minggu 12`: modul `core` 92 tes lulus (0 gagal, 0 dilewati, termasuk `Minggu11DaoTest` 10 tes), modul `api` `Minggu12AsetApiTest` 6 tes lulus, `BUILD SUCCESS`.
- Uji manual setelah `mvn -pl api spring-boot:run`: POST `R-101` berhasil dengan status `TERSEDIA` dan kondisi `BAIK`; GET daftar menampilkan `R-101`; POST kedua dengan kode sama menghasilkan 409 dengan pesan "Aset dengan kode R-101 sudah ada".
