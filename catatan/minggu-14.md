# Catatan Minggu 14: API Terhubung ke Database dan Docker

## Yang saya kerjakan
- Modul `core`: kelas `Keterlambatan` (pembulatan hari terlambat), serta `JdbcPeminjamanDAO.semua()` dan `cariPeminjam(...)`.
- Modul `api`: paket `peminjaman` (`PeminjamanService`, `PeminjamanController`, `PeminjamanDto`, repository in-memory dan JDBC, dua exception), `JdbcAsetRepository`, `KonfigurasiAplikasi`, pembaruan `GlobalExceptionHandler`, dan endpoint laporan per periode.
- Tes: `AturanAmbiguTest` (9 tes, core) dan `Minggu14PeminjamanApiTest` (6 tes, api).
- `Dockerfile`, `.dockerignore`, dan `docker-compose.yml` dengan service `db` dan `api`.
- Entri asumsi A-11 sampai A-15 di `docs/asumsi.md`.

## Hasil tes
- `.\scripts\uji.ps1 -Minggu 14` dengan `.env` termuat: core [...] tes lulus (Skipped [...]), api [...] tes lulus.
- Uji manual lewat Swagger dengan profil `jdbc` (data tersimpan di PostgreSQL):
  - Ajukan, setujui, pinjam, kembalikan dengan `waktuKembali` tiga hari setelah selesai: status `DIKEMBALIKAN` dan denda 18000 (3 hari x Rp6.000, flat, Ruang 1x).
  - Peminjam tidak ada: 404. Durasi 6 jam (batas 5 jam): 400. Jadwal tumpang tindih: 409.
  - Laporan per periode Maret 2027: `{"RUANG": 2}`.
  - DBeaver menampilkan dua baris di tabel `peminjaman`.
- Uji Docker: `docker compose up --build` menjalankan database dan API, log menunjukkan `Started AsetPinjamApplication`.

## Cara kerja
- Controller hanya menerima permintaan dan memanggil `PeminjamanService`. Service memeriksa aset dan peminjam, batas durasi ruang, jadwal bentrok dan kuota lewat `JadwalPeminjaman`, lalu menyimpan lewat repository. Tidak ada SQL di controller maupun service.
- `PeminjamanRepository` punya dua implementasi. `InMemoryPeminjamanRepository` dipakai secara bawaan dan oleh tes. `JdbcPeminjamanRepository` hanya aktif pada profil `jdbc` (`@Profile` dan `@Primary`) dan membungkus `JdbcPeminjamanDAO` dari `core`.
- Saat `kembalikan`, `Keterlambatan.hitungHari` menghitung hari terlambat (dibulatkan ke atas), lalu `LayananDenda` (pola Strategy) menghitung denda sesuai jenis aset. Aturan denda dipilih lewat properti `asetpinjam.denda` (flat atau progresif).
- `GlobalExceptionHandler` memetakan exception ke status HTTP: 404 untuk data tidak ada, 409 untuk bentrok, kuota habis, status tidak sah, aset tidak tersedia, dan kode ganda, 400 untuk validasi dan aturan domain, 500 dengan pesan umum untuk kegagalan database.
- Docker: tahap pertama `Dockerfile` membangun jar dengan Maven, tahap kedua hanya memuat JRE dan jar. Di `docker-compose.yml`, `api` menunggu `db` sehat (`pg_isready`) dan menerima kredensial dari `.env` lewat variabel lingkungan.

## Keputusan desain
- **Profil `jdbc` untuk database, in-memory untuk tes.** Tes Minggu 12-13 tetap berjalan tanpa database dan tidak berubah (A-15).
- **Keterlambatan dibulatkan ke atas per hari (A-11).** Sesuai denda dasar yang per hari.
- **Pengajuan disetujui tidak dibatalkan otomatis saat aset rusak (A-13).** Serah terima ditolak 409 dan keputusan dibatalkan ada pada pengelola.
- **DIAJUKAN tidak boleh langsung DIBATALKAN (A-14).** Mengikuti peta perpindahan status yang sudah ada.
- **Denda tidak disimpan di database.** Skema SQL tidak diubah, denda hanya dikembalikan pada respons pengembalian.
- **Kredensial hanya lewat `.env`.** `.env` masuk `.dockerignore` dan `.gitignore`, sehingga tidak ikut ke image maupun repositori.

## Kendala
- `PeminjamanService` gagal dibuat oleh Spring dan seluruh 19 tes api error dengan `No qualifying bean of type PeminjamanRepository`. Penyebabnya dua file belum dibuat di folder `peminjaman` (`InMemoryPeminjamanRepository` dan `JdbcPeminjamanRepository`), sehingga tidak ada implementasi yang bisa disuntikkan.
- Kompilasi `api` gagal dengan `cannot find symbol: method cariPeminjam` karena `JdbcPeminjamanDAO` di `core` belum berisi method itu (konstantanya sudah ada, methodnya belum). Perbaikannya menambahkan method tersebut lalu menjalankan `mvn -pl core install -DskipTests` supaya `api` membaca `core` yang baru.
- `KonfigurasiAplikasi.java` sempat tersimpan di folder `asetpinjam/konfigurasi`, padahal baris `package`-nya `id.ac.upb.asetpinjam.api.konfigurasi`. Folder dan package harus cocok, jadi berkas dipindah ke `api/konfigurasi`.
- Pada uji pertama di terminal baru, `Minggu11DaoTest` tercatat `Skipped: 10` karena `DB_URL` kosong. Hasil hijaunya tidak berarti, sehingga `.env` dimuat ke sesi PowerShell dulu.
- Di Swagger, `GET /api/peminjaman/{id}` sempat diisi `R-201` (kode aset) dan menghasilkan 404 "Peminjaman dengan id R-201 tidak ditemukan". Kode aset dan id peminjaman adalah dua hal berbeda, dan Swagger menampilkan endpoint yang mirip di dua grup.
- Setelah `docker compose up --build`, terminal tidak kembali ke prompt. Itu normal karena perintah berjalan di foreground dan menampilkan log server.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: kerangka kode `Keterlambatan`, `PeminjamanService`, controller, repository, `KonfigurasiAplikasi`, tes, Dockerfile dan compose; pencarian penyebab error dari log dan dari isi folder; langkah dan daftar pengujian Swagger; serta kerangka catatan dan asumsi ini.
- Prompt utama:
    1. Bantu saya mengerjakan/atau memberikan panduan soalnya tugasnya kelihatan berat
    2. Menempelkan hasil `Select-String ... "Caused by"` dari laporan tes yang gagal
    3. untuk pengetesan swegger gimana
- Yang saya ubah atau tolak dari saran AI, dan alasannya: 
- Satu hal yang saya pahami lebih baik sekarang: `@Profile("jdbc")` dengan `@Primary` memungkinkan dua implementasi repository hidup berdampingan. Tanpa profil, Spring memakai versi in-memory sehingga tes tidak butuh database, sedangkan dengan profil `jdbc` repository JDBC dipilih lebih dulu. Bean yang hilang membuat seluruh konteks Spring gagal start, sehingga semua tes ikut error walaupun masalahnya hanya satu file.