# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
- `JadwalPeminjaman.bentrok(baru)` memeriksa semua peminjaman yang sudah ada. Hasilnya `true` bila ada peminjaman pada aset dengan kode yang sama dan rentang waktunya tumpang tindih. Peminjaman berstatus DITOLAK atau DIBATALKAN dilewati lewat method bantu `menempatiJadwal`.
- `semuaUrutMulai()` mengembalikan salinan daftar yang diurutkan menurut waktu mulai, dengan id sebagai pembeda bila waktu mulainya sama.
- `perAset()` mengelompokkan peminjaman menurut kode aset ke dalam `Map<String, List<Peminjaman>>`.
- `hapus(id)` menghapus peminjaman berdasarkan id dan mengembalikan `true` bila ada yang terhapus.
- Tes sendiri ditulis di `mahasiswa/BatasBentrokTest.java` (8 tes) untuk membuktikan keputusan batas waktu dan status.

## Rumus bentrok
Dua peminjaman pada aset yang sama bentrok bila:

`a.mulai < b.selesai && b.mulai < a.selesai`

Rentang dibaca setengah terbuka `(mulai, selesai)`.

| Peminjaman ada | Peminjaman baru | Bentrok? |
|---|---|---|
| 09:00-11:00 | 10:00-12:00 | Ya (sebagian tumpang tindih) |
| 09:00-11:00 | 11:00-13:00 | Tidak (selesai sama dengan mulai) |
| 09:00-11:00 | 09:00-11:00 | Ya (identik) |
| 09:00-11:00 (aset lain) | 10:00-12:00 | Tidak (aset berbeda) |

## Pilihan struktur data
- **List untuk `daftar`.** Urutan masuk dipertahankan dan jumlah data kecil, jadi pencarian dengan perulangan sudah cukup.
- **Map (`TreeMap`) untuk `perAset`.** Kebutuhannya mengelompokkan menurut kode aset. `TreeMap` dipilih supaya urutan kunci selalu sama (R-1 sebelum R-2), sehingga hasilnya dapat diprediksi dan dites.
- **Set tidak dipakai.** Tidak ada kebutuhan keunikan yang dijamin struktur data; pemeriksaan id ganda dibiarkan menjadi tanggung jawab layanan.

## Comparator
`Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId)`.
Pembeda kedua membuat urutan pasti ketika dua peminjaman mulai pada waktu yang sama. Tanpanya, urutan keduanya bergantung pada urutan masuk.

## Mutasi, view, dan salinan
- `semuaUrutMulai` mengembalikan salinan (`List.copyOf`). Mengubah hasilnya (misalnya `clear()`) melempar `UnsupportedOperationException` dan tidak merusak jadwal.
- `hapus` memakai `removeIf`, bukan `remove` di dalam `for-each`, karena menghapus saat iterasi memicu `ConcurrentModificationException`.

## Keputusan desain
- **Batas waktu: selesai sama dengan mulai tidak bentrok (A-01).**
  Peminjaman yang selesai pukul 11:00 melepas aset tepat saat peminjam berikutnya mulai pukul 11:00. Jika dianggap bentrok, aset kosong selama satu rentang yang sebenarnya bisa dipakai. [tambahkan alasan sendiri bila ada]
- **DITOLAK dan DIBATALKAN tidak menempati jadwal (A-0X).**
  Peminjaman yang tidak akan terjadi tidak boleh menghalangi orang lain meminjam aset yang sama.
- **Aset dibandingkan lewat kode, bukan objek.**
  `Aset` tidak punya `equals`, sehingga dua objek berbeda dengan kode `R-1` dianggap berbeda bila dibandingkan langsung. Kode aset adalah identitas yang dipakai di seluruh proyek.
- **Method bantu `menempatiJadwal` dibuat `private static`.**
  Aturan status ditulis di satu tempat dan tidak menjadi bagian API publik.

## Kendala
- Perbandingan aset di `bentrok` tidak bisa memakai `equals` pada objek `Aset`, karena `Aset` tidak mendefinisikan `equals` dan tes membuat objek `ruang("R-1")` yang berbeda untuk kode yang sama. Perbandingan diganti ke `getKode()`.

## Penggunaan AI
- Alat yang dipakai: Claude 
- Bagian yang dibantu AI: arahan perubahan kode `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus` di `JadwalPeminjaman`; kerangka `BatasBentrokTest`; penjelasan List/Map/Set, Comparator, dan salinan vs view; serta kerangka catatan.
- Prompt utama: 
    1. Berdasarkan tugas week 7, apa yang harus di lakukan berikan penjelasan seperti materi yang saya kirim sebelumnnya
    2. cek apakah kode ini sudah benar (menempelkan `JadwalPeminjaman.java` dan `BatasBentrokTest.java` untuk diperiksa)
    3. buatkan catatanya berdasarkan pembahasan week 7
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
- Satu hal yang saya pahami lebih baik sekarang: rentang waktu peminjaman dibaca setengah terbuka `[mulai, selesai)`. Rumus `a.mulai < b.selesai && b.mulai < a.selesai` memakai tanda "lebih kecil" tanpa "sama dengan", jadi peminjaman 09:00-11:00 dan 11:00-13:00 tidak bentrok karena 11:00 bukan lagi milik peminjaman pertama. Jika tandanya diganti `<=`, keduanya dianggap bentrok. Karena itu keputusan ini harus dicatat di A-01 dan dibuktikan oleh tes `selesaiSamaDenganMulaiTidakBentrok`.
