# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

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
- Keputusan: Tidak bentrok. Rentang waktu diperlakukan setengah terbuka: waktu mulai termasuk, waktu selesai tidak termasuk. Dua rentang bentrok hanya jika a.mulai < b.selesai dan b.mulai < a.selesai.
- Alasan: Peminjaman yang berurutan pada aset yang sama (selesai 11:00, lanjut 11:00) tidak memakai aset bersamaan, sehingga tidak perlu ditolak. Aturan ini juga konsisten dan sederhana: tidak ada menit yang dipakai dua peminjam.
- Dampak ke kode: JadwalPeminjaman.bentrok memakai perbandingan isBefore (bukan isBefore atau equals) dan hanya memeriksa peminjaman pada aset yang sama (kode aset sama).
- Tes yang membuktikan: mahasiswa/BatasBentrokTest (selesai sama dengan mulai = tidak bentrok) dan Minggu07JadwalTest.

## Asumsi lain
## A-02: normalisasi kode dan nama aset
- Pertanyaan: Apakah kode (dan nama) aset di-trim atau diubah menjadi huruf besar saat disimpan?
- Keputusan: Tidak. Nilai disimpan persis seperti yang diberikan. Hanya null, kosong, atau
  hanya spasi yang ditolak (IllegalArgumentException).
- Alasan: Repository dan DAO mencari dengan kode mentah, jadi mengubah kode di konstruktor
  membuat pencarian "a-01" gagal menemukan "A-01" tanpa terlihat. Menormalisasi juga
  mengubah data pemanggil secara diam-diam dan rawan salah lokal (toUpperCase tanpa
  Locale.ROOT). Validasi dipisahkan dari normalisasi.
- Dampak ke kode: Aset (konstruktor, setNama), metode bantu private wajibIsi dan wajibAda.
- Tes yang membuktikan: FactoryDanDendaTest.kodeAsetDisimpanApaAdanya (kode "a-01" tetap "a-01"); tes bawaan Minggu02AsetTest.kodeKosongDitolak membuktikan penolakan spasi saja
  tes bawaan Minggu02AsetTest.kodeKosongDitolak membuktikan penolakan spasi saja)
  
## A-03: rumus denda progresif
- Pertanyaan: rumus apa untuk DendaProgresif yang memenuhi syarat tes (0 hari = 0, tidak lebih murah dari flat, tidak turun, hari ke-30 lebih mahal dari flat)?
- Keputusan: 7 hari pertama sama dengan flat. Mulai hari ke-8, tiap hari tambahan dikenai 50% dari tarif harian.
  Rumus: denda = flat + tarifHarian × (hari − 7) / 2, dengan tarifHarian = aset.hitungDenda(1).
- Alasan: sederhana dijelaskan. Ada masa wajar 7 hari, lalu keterlambatan makin terasa. Tarif harian diambil dari
  hitungDenda(1), jadi multiplier jenis dan tarif Varian tetap dipakai tanpa hardcode. Angka 7 hari dan 50% adalah
  pilihan saya sendiri, bukan dari soal.
- Dampak ke kode: DendaProgresif.hitung (konstanta HARI_NORMAL = 7); DendaFlat dipakai sebagai pembanding.
- Tes yang membuktikan: Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal

## A-04: diagram untuk kode yang belum selesai
- Pertanyaan: bagaimana menggambar method yang masih TODO (ajukan, bentrok, LayananDenda) pada diagram minggu 6?
- Keputusan: diagram digambar sesuai tanda tangan method di kode dan alur dari Javadoc-nya, lalu diperbarui di minggu 14.
- Alasan: aturan minggu 6 menuntut diagram konsisten dengan kode, bukan sketsa ideal.
- Dampak ke kode: tidak ada; hanya dokumen docs/uml/.
- Tes yang membuktikan: Minggu06DokumenTest (hanya memeriksa berkas ada).

## A-05: peminjaman ditolak atau dibatalkan dan jadwal
- Pertanyaan: apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: tidak. Keduanya tidak dihitung saat memeriksa bentrok. Status lain tetap menempati jadwal.
- Alasan: peminjaman yang tidak akan terjadi tidak boleh menghalangi orang lain meminjam aset yang sama.
- Dampak ke kode: JadwalPeminjaman.bentrok memakai method bantu menempatiJadwal.
- Tes yang membuktikan: BatasBentrokTest.peminjamanDitolakTidakMenempatiJadwal dan peminjamanDibatalkanTidakMenempatiJadwal.

## A-06: status yang dihitung dalam kuota laptop
- Pertanyaan: apakah peminjaman DIAJUKAN dihitung dalam kuota laptop peminjam?
- Keputusan: tidak. Hanya DISETUJUI dan DIPINJAM yang dihitung, sesuai aturan kuota di docs/aturan-bisnis.md. DIAJUKAN, DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak dihitung.
- Alasan: pengajuan belum tentu disetujui, jadi belum memegang laptop; menghitungnya akan memblokir peminjam yang pengajuannya nanti ditolak.
- Dampak ke kode: JadwalPeminjaman.ajukan memakai method bantu laptopAktif.
- Tes yang membuktikan: KuotaDanStatusTest.diajukanTidakDihitungDalamKuota, dipinjamDihitungDalamKuota, dan dikembalikanTidakDihitungDalamKuota.

## A-07: ketelitian masukan AsetFactory
- Pertanyaan: seberapa longgar AsetFactory menerima atribut berupa teks (kapasitas, tingkat risiko)?
- Keputusan: ketat. Kapasitas harus bilangan bulat murni ("12.5", kosong, dan teks lain ditolak). Tingkat risiko harus persis salah satu nama enum (RENDAH, SEDANG, TINGGI); huruf kecil ("tinggi") ditolak.
- Alasan: factory menerima teks mentah, jadi menebak maksud pemanggil (membuang spasi, mengubah huruf) bisa menyimpan data yang berbeda dari yang dimaksud tanpa terlihat.
- Dampak ke kode: AsetFactory.bilanganBulat dan AsetFactory.tingkatRisiko.
- Tes yang membuktikan: FactoryDanDendaTest.kapasitasBukanBilanganBulatDitolak dan tingkatRisikoHarusPersisNamaEnum.

## A-08: pemetaan hierarki aset ke tabel dan perilaku DAO
- Pertanyaan: bagaimana hierarki Aset (Ruang, Laptop, AlatLab) disimpan, dan apa yang terjadi saat perbarui/perbaruiStatus pada data yang tidak ada?
- Keputusan: skema bawaan dipakai tanpa perubahan, yaitu satu tabel aset dengan kolom khusus tiap jenis (kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko). Kolom jenis lain diisi NULL. perbarui pada kode yang tidak ada tidak mengubah apa pun dan tidak melempar exception; perbaruiStatus mengembalikan false untuk id yang tidak ada. perbaruiStatus menulis status apa adanya; aturan perpindahan status tetap tanggung jawab Peminjaman.ubahStatus.
- Alasan: satu tabel membuat pencarian dan daftar semua aset tidak perlu JOIN antar jenis, dan jumlah kolom khusus kecil. Aturan perpindahan status sudah punya satu tempat (model), jadi DAO hanya menyimpan.
- Dampak ke kode: JdbcAsetDAO.isiKolomJenis dan dariBaris (lewat AsetFactory); JdbcPeminjamanDAO.perbaruiStatus.
- Tes yang membuktikan: Minggu11DaoTest.simpanLaluCariRuang, simpanLaluCariLaptop, perbaruiMengubahNamaStatusDanKondisi, dan perbaruiStatusPeminjaman.

### A-09: Pemetaan AsetRequest ke atribut AsetFactory (Minggu 12)

- **Situasi:** `AsetRequest` memuat semua atribut sekaligus (kapasitas, spesifikasi, nomorInventaris, laboratorium, tingkatRisiko), padahal `AsetFactory.buat` hanya memakai sebagian sesuai jenis, dan field yang tidak dikirim bernilai null.
- **Keputusan:** `AsetService.atributDari` memilih atribut menurut jenis (RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko). Nilai null diteruskan sebagai null, tidak lewat `String.valueOf`, supaya tidak berubah menjadi teks "null". Jenis null ditolak dengan `IllegalArgumentException`. Field milik jenis lain diabaikan.
- **Alasan:** Pemeriksaan isi atribut tetap satu tempat, yaitu `AsetFactory`, sehingga kapasitas kosong menghasilkan `IllegalArgumentException` yang jelas, bukan `NullPointerException`.
- **Dampak:** Pada Minggu 12 `IllegalArgumentException` belum dipetakan sehingga menjadi 500. Pemetaan ke 400 dikerjakan di Minggu 13. Cek kode ganda sudah ada di service dan dipetakan ke 409.

## A-10: validasi AsetRequest dan pemetaan error API
- Pertanyaan: anotasi validasi mana yang dipakai untuk atribut yang bergantung pada jenis (kapasitas, spesifikasi, nomorInventaris, laboratorium, tingkatRisiko)?
- Keputusan: hanya `jenis` (@NotNull) serta `kode` dan `nama` (@NotBlank) yang divalidasi di AsetRequest. Atribut khusus jenis tidak diberi @NotNull. Pemeriksaannya ditangani AsetFactory dan model, yang melempar IllegalArgumentException, lalu dipetakan ke 400. JSON rusak atau nilai `jenis` yang tidak dikenal juga dipetakan ke 400.
- Alasan: @NotNull pada kapasitas akan menolak permintaan LAPTOP yang memang tidak memakai kapasitas. Aturan "wajib untuk jenis tertentu" sudah ada satu tempat di AsetFactory, sehingga tidak ditulis dua kali.
- Dampak ke kode: AsetRequest (anotasi jakarta.validation), AsetController.buat (@Valid), GlobalExceptionHandler (MethodArgumentNotValidException, IllegalArgumentException, HttpMessageNotReadableException).
- Tes yang membuktikan: Minggu13LanjutanApiTest.kodeKosongDitolakDenganPesanPerField, jenisKosongDitolakDenganPesanPerField, dan aturanDomainYangDilanggarMenjadi400.

## A-11: pembulatan keterlambatan
- Pertanyaan: keterlambatan dihitung dalam menit, jam, atau hari, dan bagaimana sisa waktu yang tidak genap sehari dibulatkan?
- Keputusan: dibulatkan ke atas per hari yang dimulai. Terlambat 1 menit dihitung 1 hari, tepat 24 jam dihitung 1 hari, 25 jam dihitung 2 hari. Kembali tepat waktu atau lebih awal dihitung 0 hari.
- Alasan: denda dasar ditetapkan per hari (varian NIM: Rp6.000/hari), jadi hari yang sudah dimulai dikenai penuh. Kembali lebih awal tidak menghasilkan denda negatif.
- Dampak ke kode: kelas baru Keterlambatan.hitungHari (core, paket denda), dipanggil PeminjamanService.kembalikan, lalu hasilnya diteruskan ke LayananDenda.hitung.
- Tes yang membuktikan: AturanAmbiguTest.keterlambatanDibulatkanKeAtasPerHariYangDimulai, terlambat25JamDikenaiDendaDuaHari, dan waktuTidakBolehKosong.

## A-12: aset yang sama dipinjam dua kali pada hari yang sama
- Pertanyaan: bolehkah aset yang sama dipinjam lebih dari sekali dalam satu hari, termasuk oleh peminjam yang sama?
- Keputusan: boleh, selama rentang waktunya tidak tumpang tindih. Yang menentukan hanya tumpang tindih waktu pada aset yang sama; siapa peminjamnya tidak berpengaruh.
- Alasan: aturan bentrok sudah mendefinisikan konflik sebagai waktu yang beririsan. Melarang pinjam dua kali sehari akan menambah aturan yang tidak diminta.
- Dampak ke kode: tidak ada perubahan; JadwalPeminjaman.bentrok sudah berperilaku demikian. Dikunci dengan tes.
- Tes yang membuktikan: AturanAmbiguTest.asetSamaBolehDipinjamDuaKaliDiHariSamaBilaTidakTumpangTindih dan asetSamaDiJamTumpangTindihTetapDitolakWalauPeminjamSama.

## A-13: aset rusak sebelum serah terima
- Pertanyaan: apa yang terjadi pada pengajuan yang sudah DISETUJUI bila asetnya rusak berat sebelum diserahkan?
- Keputusan: pengajuan tidak dibatalkan otomatis dan statusnya tetap DISETUJUI. Saat serah terima (pinjam), bila aset tidak lagi bisa dipinjam, API menolak dengan 409. Pengajuan itu kemudian dapat dibatalkan lewat DISETUJUI ke DIBATALKAN, sehingga jadwalnya terlepas.
- Alasan: kerusakan adalah fakta tentang aset, bukan keputusan atas pengajuan. Pembatalan otomatis menyembunyikan kejadian dari pengelola, sedangkan penolakan saat serah terima memaksa keputusan manusia.
- Dampak ke kode: PeminjamanService.pinjam memeriksa Aset.bisaDipinjam sebelum ubahStatus; AsetTidakTersediaException dipetakan ke 409 di GlobalExceptionHandler.
- Tes yang membuktikan: AturanAmbiguTest.pengajuanDisetujuiTetapBerlakuTetapiAsetRusakBeratTidakBisaDipinjam dan pengajuanDisetujuiDariAsetRusakDibatalkanLaluMelepasJadwal.

## A-14: pembatalan mendadak
- Pertanyaan: bolehkah pengajuan DIAJUKAN langsung dibatalkan, dan adakah sanksi atau batas waktu pembatalan?
- Keputusan: DIAJUKAN ke DIBATALKAN tidak diizinkan (mengikuti peta perpindahan status yang ada, hasilnya 409). DISETUJUI ke DIBATALKAN diizinkan tanpa syarat waktu dan tanpa sanksi.
- Alasan: peta status sudah menjadi sumber kebenaran perpindahan, jadi tidak ditambah jalur khusus. Sanksi tidak disebut di aturan bisnis, sehingga tidak dibuat.
- Dampak ke kode: tidak ada perubahan; Peminjaman.ubahStatus sudah berperilaku demikian. PeminjamanService.batalkan hanya meneruskannya.
- Tes yang membuktikan: AturanAmbiguTest.diajukanTidakBolehLangsungDibatalkan dan disetujuiBolehDibatalkanTanpaSyaratWaktu.

## A-15: keputusan arsitektur API dan database (Minggu 14)
- Pertanyaan: bagaimana API disambungkan ke PostgreSQL tanpa merusak tes Minggu 12-13, dan bagaimana bentuk data peminjaman di API?
- Keputusan:
  1. Repository JDBC aktif hanya pada profil "jdbc" (@Profile dan @Primary). Tanpa profil itu, repository in-memory tetap dipakai sehingga tes Minggu 12-13 tidak berubah.
  2. JdbcAsetRepository.simpan bersifat upsert: kode yang sudah ada diperbarui, kode baru disisipkan.
  3. Skema SQL tidak diubah. Denda tidak disimpan di database, hanya dihitung dan dikembalikan pada respons kembalikan.
  4. Id peminjaman dibuat sistem berbentuk "PJ-" ditambah 8 karakter UUID.
  5. Durasi ruang tepat sama dengan batas varian (5 jam) diizinkan; lebih dari itu ditolak 400.
  6. Status TERLAMBAT tidak diubah otomatis; keterlambatan dihitung saat pengembalian.
  7. Pembaruan status aset dan status peminjaman dilakukan di dua tabel tanpa transaksi bersama.
  8. Laporan per periode memakai waktu mulai peminjaman dan menghitung semua status.
  9. Aturan ambigu nomor 4 (biaya kondisi lebih buruk) belum dijawab; yang terjawab 6 dari 7 (nomor 1, 2, 3, 5, 6, 7).
- Alasan: menjaga tes lama tetap hijau, memakai DAO Minggu 11 apa adanya, dan membatasi perubahan ke satu tempat (PeminjamanService). Tidak adanya transaksi bersama dicatat sebagai keterbatasan yang diketahui.
- Dampak ke kode: JdbcAsetRepository, JdbcPeminjamanRepository, JdbcPeminjamanDAO.semua dan cariPeminjam, PeminjamanService, KonfigurasiAplikasi, GlobalExceptionHandler.
- Tes yang membuktikan: Minggu14PeminjamanApiTest.siklusPenuhDenganKeterlambatanTigaHari, jadwalBentrokDitolakDenganStatus409, durasiRuangMelebihiBatasVarianDitolak, dan laporanPerPeriodeMemuatJumlahPerJenis. Dibuktikan juga secara manual lewat Swagger dengan profil jdbc dan Docker Compose (data tampil di tabel peminjaman pada DBeaver).