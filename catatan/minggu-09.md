# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
- Tiga exception domain diberi konstruktor yang menerima data, sehingga pesannya jelas: `PeminjamanBentrokException(kodeAset)`, `KuotaHabisException(idPeminjam, kuota)`, dan `StatusTidakSahException(asal, tujuan)`.
- `Peminjaman.ubahStatus(baru)` memeriksa perpindahan ke peta `PERPINDAHAN_SAH`. Jika tidak sah, melempar `StatusTidakSahException` dan status tidak berubah.
- `JadwalPeminjaman.ajukan(baru)` memeriksa bentrok lebih dulu, lalu kuota laptop, baru menambahkan ke daftar.
- Tes sendiri ditulis di `mahasiswa/KuotaDanStatusTest.java` (5 tes) untuk membuktikan keputusan status yang dihitung dalam kuota.

## Aturan perpindahan status
Peta `PERPINDAHAN_SAH` mengikuti `docs/aturan-bisnis.md`:

| Status asal | Boleh pindah ke |
|---|---|
| DIAJUKAN | DISETUJUI, DITOLAK |
| DISETUJUI | DIPINJAM, DIBATALKAN |
| DIPINJAM | DIKEMBALIKAN, TERLAMBAT |
| TERLAMBAT | DIKEMBALIKAN |
| DITOLAK, DIBATALKAN, DIKEMBALIKAN | tidak ada (status akhir) |

Status akhir tidak punya entri di peta. `getOrDefault(status, Set.of())` memberi himpunan kosong, sehingga semua perpindahan dari sana ditolak tanpa aturan tambahan.

## Urutan pemeriksaan di `ajukan`
1. Bentrok → `PeminjamanBentrokException` (pesan memuat kode aset).
2. Aset laptop dan jumlah laptop aktif peminjam sudah mencapai kuota → `KuotaHabisException` (pesan memuat id peminjam dan angka kuota).
3. Jika keduanya lolos, peminjaman ditambahkan.

Kuota hanya berlaku untuk laptop. Pengajuan ruang atau alat lab tidak terpengaruh, dan peminjam lain juga tidak terpengaruh.

## Konsistensi saat gagal
Perubahan state hanya dilakukan setelah semua pemeriksaan lolos: `status = baru` di baris terakhir `ubahStatus`, dan `daftar.add(baru)` di baris terakhir `ajukan`. Jika exception dilempar, status dan jadwal tetap seperti semula. Hal ini dibuktikan oleh tes `statusTidakBerubahKetikaPerpindahanDitolak` dan `ajukanBentrokMelemparExceptionDanTidakMenambahkan`.

## Keputusan desain
- **DIAJUKAN tidak dihitung dalam kuota (A-0Y).**
  Hanya DISETUJUI dan DIPINJAM yang dihitung, sesuai aturan kuota. Pengajuan belum tentu disetujui, jadi belum memegang laptop. [tambahkan alasan sendiri bila ada]
- **DITOLAK dan DIBATALKAN tidak menempati jadwal (A-0X).**
  Sudah diputuskan di Minggu 7 dan sekarang dipakai juga oleh `ajukan` lewat `bentrok`.
- **Perpindahan status disimpan sebagai `Map<StatusPeminjaman, Set<StatusPeminjaman>>`.**
  Aturannya terbaca di satu tempat dan mudah dicocokkan dengan diagram di `docs/aturan-bisnis.md`, dibanding rangkaian `if` yang panjang.
- **Pesan exception dibuat lewat konstruktor yang menerima data**, bukan lewat teks yang disusun pemanggil, sehingga bentuk pesannya seragam.
- **`ubahStatus(null)` melempar `IllegalArgumentException`.**
  `Set.of().contains(null)` akan melempar `NullPointerException` yang pesannya tidak jelas, jadi `null` ditolak lebih dulu dengan pesan sendiri.

## Kendala
- Semula membingungkan kenapa AsetPinjamException tidak perlu throws di tanda tangan method. Penyebabnya turunan RuntimeException (unchecked), jadi pemanggil tidak dipaksa menangkapnya.
- Sulit membedakan kapan memakai IllegalArgumentException (argumen salah) dan exception domain (aturan bisnis dilanggar). Dipakai IllegalArgumentException untuk status null, dan StatusTidakSahException untuk perpindahan yang melanggar aturan.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic).
- Bagian yang dibantu AI: Arahan perubahan kode, pencari error, memperbaiki kode, memberikan penjelasan, dan membuatkan kerangka catatan.
- Prompt utama: 
1. Berikan arahan tentang tugas week 9. 
2. Menempelkan hasil `uji.ps1 -Minggu 9` berisi `COMPILATION ERROR` dan bertanya "kok masih error"
3. buatkan catatan sesuai yang di kerjakan
- Yang saya ubah atau tolak dari saran AI, dan alasannya: pesan exception atau nama variabel yang ditulis ulang sendiri, dan alasannya
- Satu hal yang saya pahami lebih baik sekarang: Satu hal yang saya pahami lebih baik sekarang: objek harus tetap konsisten ketika terjadi kegagalan. Di `ubahStatus`, status baru hanya ditulis di baris terakhir, setelah pemeriksaan perpindahan lolos. Jika `StatusTidakSahException` dilempar, `status` masih nilai lama (misalnya tetap DIAJUKAN setelah mencoba pindah ke DIPINJAM). Hal yang sama berlaku di `ajukan`: `daftar.add` dipanggil paling akhir, jadi pengajuan yang bentrok tidak masuk ke jadwal.
