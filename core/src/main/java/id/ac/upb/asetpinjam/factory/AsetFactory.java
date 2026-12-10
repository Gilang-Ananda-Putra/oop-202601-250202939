package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.util.Arrays;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        String[] data = (atribut == null) ? new String[0] : atribut;
        return switch (jenis) {
            case RUANG -> {
                wajibJumlah(jenis, data, 1);
                yield new Ruang(kode, nama, bilanganBulat(data[0], "kapasitas"));
            }
            case LAPTOP -> {
                wajibJumlah(jenis, data, 2);
                yield new Laptop(kode, nama, data[0], data[1]);
            }
            case ALAT_LAB -> {
                wajibJumlah(jenis, data, 2);
                yield new AlatLab(kode, nama, data[0], tingkatRisiko(data[1]));
            }
        };
    }
        private static void wajibJumlah(JenisAset jenis, String[] data, int jumlah) {
            if (data.length != jumlah) {
                throw new IllegalArgumentException(
                        "atribut " + jenis + " harus " + jumlah + " buah, diberikan " + data.length + ": " + Arrays.toString(data));
            }
        }

        private static int bilanganBulat(String teks, String namaAtribut) {
            if (teks == null || teks.isBlank()) {
                throw new IllegalArgumentException(namaAtribut + " tidak boleh kosong");
            }
            try {
                return Integer.parseInt(teks);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(namaAtribut + " harus berupa bilangan bulat: " + teks, e);
            }
        }

        private static TingkatRisiko tingkatRisiko(String teks) {
            if (teks == null) {
                throw new IllegalArgumentException("tingkatRisiko tidak boleh null");
            }
            try {
                return TingkatRisiko.valueOf(teks);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("tingkat risiko tidak dikenal: " + teks + " (pilihan: " + Arrays.toString(TingkatRisiko.values()) + ")", e);
            }
        }
    }
