# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
- `JdbcAsetDAO`: `simpan`, `cariByKode`, `semua`, `perbarui`, dan `hapus` dengan `PreparedStatement` dan try-with-resources. `SQLException` dibungkus `DataAksesException`.
- `JdbcPeminjamanDAO`: `simpan`, `cariById` (JOIN dengan tabel `peminjam`, aset dimuat lewat `AsetDAO`), dan `perbaruiStatus`.
- PostgreSQL 16 dijalankan lewat Docker Compose dengan kata sandi dari `.env`. Variabel `DB_URL`, `DB_USER`, dan `DB_PASSWORD` dimuat ke terminal sebelum tes dijalankan.

## Persiapan database
1. `Copy-Item .env.example .env`, lalu `DB_PASSWORD` diganti dengan kata sandi lokal. `.env` tidak di-commit karena sudah ada di `.gitignore`.
2. `docker compose up -d` mengunduh image `postgres:16`, membuat jaringan dan container `db`, lalu menjalankan `sql/schema.sql` dan `sql/seed.sql` saat volume masih kosong. `docker compose ps` menunjukkan container berstatus `Up` dengan port 5432.
3. Isi `.env` dimuat ke sesi PowerShell yang sama, dan `$env:DB_URL` harus menampilkan `jdbc:postgresql://localhost:5432/asetpinjam`. Jika `DB_URL` kosong, seluruh `Minggu11DaoTest` dilewati (`Skipped`) sehingga hasil hijaunya tidak berarti.

## Cara kerja DAO
- Setiap method membuka koneksi dari `Supplier<Connection>`, menyiapkan `PreparedStatement` dengan placeholder `?`, mengisi nilainya dengan `setString`, `setInt`, atau `setTimestamp`, lalu mengeksekusi. `Connection`, `PreparedStatement`, dan `ResultSet` ditutup otomatis oleh try-with-resources.
- Masukan tidak pernah digabung ke teks SQL. Karena itu masukan seperti `X'; DROP TABLE aset;--` hanya tersimpan sebagai data biasa dan tabel tidak terhapus.
- Satu tabel `aset` menyimpan seluruh hierarki. Kolom khusus jenis (`kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`) diisi `NULL` untuk jenis lain, lewat `setNull(indeks, Types.INTEGER atau Types.VARCHAR)`.
- Membaca baris: kolom `jenis` menentukan atribut yang dikumpulkan, lalu `AsetFactory.buat` membuat objek, kemudian `status` dan `kondisi` dipulihkan dengan `setStatus` dan `setKondisi`.
- Membaca peminjaman: satu query JOIN mengambil data peminjaman dan nama peminjam. Aset dimuat lewat `asetDao.cariByKode`, waktu diubah dengan `Timestamp.valueOf` dan `toLocalDateTime`, dan status dipulihkan dengan `setStatusDariPenyimpanan`.

## Keputusan desain
- **Satu tabel untuk seluruh hierarki aset (A-08).** Skema bawaan dipakai tanpa perubahan, dan pencarian semua aset tidak membutuhkan JOIN antar jenis.
- **JOIN untuk membaca peminjam, `AsetDAO` untuk membaca aset.** Dengan begitu pembuatan objek aset tetap lewat `AsetFactory` dan tidak ditulis dua kali.
- **`perbaruiStatus` hanya menyimpan.** Aturan perpindahan status tetap berada di `Peminjaman.ubahStatus`.
- **Status dari database dipulihkan dengan `setStatusDariPenyimpanan`, bukan `ubahStatus`.** Data yang dibaca bukan perpindahan status baru, sehingga tidak boleh ditolak aturan perpindahan.
- **Pesan `DataAksesException` menyebut kode atau id yang gagal,** supaya log langsung menunjukkan baris mana yang bermasalah.

## Kendala
- Tahap kompilasi pertama gagal karena beberapa kesalahan ketik di `JdbcPeminjamanDAO`: `getPeminjam().id()d()` (ada `d()` yang nyasar), `new peminjaman(...)` (huruf kecil di depan nama kelas), dan `SQL_STATUS` yang tidak ada karena konstantanya bernama `SQL_PERBARUI_STATUS`.
- Pada `cariById`, `rs.next()` sempat dipanggil dua kali (`if (rs.next()) { if (!rs.next()) ...`). Pemanggilan kedua pindah ke baris yang tidak ada, sehingga hasilnya selalu `Optional.empty()`. Diperbaiki dengan satu `if (!rs.next()) return Optional.empty();`.
- Blok `catch (SQLException e)` sempat menempel di `try` bagian dalam (`ResultSet`), sedangkan `try` luar (`Connection`) tidak punya `catch`, sehingga `SQLException` dari `setString` tidak tertangani. Diperbaiki dengan satu `catch` di `try` paling luar.
- Pada `JdbcAsetDAO.dariBaris`, atribut Laptop sempat membaca `rs.getCursorName()` (bukan kolom data) dan kolom AlatLab tertulis `tingkat_resiko` (nama kolom yang benar `tingkat_risiko`). Keduanya akan membuat pembacaan Laptop dan AlatLab gagal. Dicocokkan dengan nama kolom di `sql/schema.sql`.
- Mengunduh image PostgreSQL pertama kali memakan waktu lama (sekitar tiga menit) karena `docker compose up -d` harus menarik image.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: kerangka `JdbcAsetDAO` dan `JdbcPeminjamanDAO`; penjelasan `PreparedStatement`, try-with-resources, dan SQL injection; pemeriksaan kode untuk mencari kesalahan ketik dan kesalahan struktur; serta kerangka catatan ini.
- Prompt utama: 
    1. "Lanjut ke minggu 11 aja, dengan mengikuti panduan dan doc"
    2. Menempelkan `JdbcAsetDAO` dan `JdbcPeminjamanDAO` dengan permintaan "coba cek"
    3. Menempelkan hasil `uji.ps1 -Minggu 11` berisi `COMPILATION ERROR` dengan kalimat "ada error"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
- Satu hal yang saya pahami lebih baik sekarang: Connection, PreparedStatement, dan ResultSet ditutup otomatis di akhir blok try, termasuk saat terjadi error. Tanpa itu, koneksi bisa tertinggal terbuka dan lama-lama koneksi ke database habis. Karena SQLException dilempar dari banyak bagian, satu catch di try paling luar cukup menangani semuanya.
