package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String KOLOM = "kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko";
    private static final String SQL_SIMPAN = "INSERT INTO aset (" + KOLOM + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI = "SELECT " + KOLOM + " FROM aset WHERE kode = ?";
    private static final String SQL_SEMUA = "SELECT " + KOLOM + " FROM aset ORDER BY kode";
    private static final String SQL_PERBARUI = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
    private static final String SQL_HAPUS = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        try (Connection koneksi = sumberKoneksi.get();
             PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiKolomJenis(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset" + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(dariBaris(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset" + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_SEMUA)) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Aset> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        try (Connection koneksi = sumberKoneksi.get(); PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset" + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection koneksi = sumberKoneksi.get(); PreparedStatement ps = koneksi.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset" + kode, e);
        }
    }

    private static void isiKolomJenis(PreparedStatement ps, Aset aset) throws SQLException {
        if (aset instanceof Ruang r) {
            ps.setInt(6, r.getKapasitas());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
        if (aset instanceof Laptop l) {
            ps.setString(7, l.getSpesifikasi());
            ps.setString(8, l.getNomorInventaris());
        } else {
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
        }
        if (aset instanceof AlatLab t) {
            ps.setString(9, t.getLaboratorium());
            ps.setString(10, t.getTingkatRisiko().name());
        } else {
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
        }
    }

    private static Aset dariBaris(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String[] atribut = switch (jenis) {
            case RUANG -> new String[]{String.valueOf(rs.getInt("Kapasitas"))};
            case LAPTOP -> new String[]{rs.getString("spesifikasi"), rs.getString("nomor_inventaris")};
            case ALAT_LAB -> new String[]{rs.getString("laboratorium"), rs.getString("tingkat_risiko")};
        };
        Aset aset = AsetFactory.buat(jenis, rs.getString("kode"), rs.getString("nama"), atribut);
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }

}
