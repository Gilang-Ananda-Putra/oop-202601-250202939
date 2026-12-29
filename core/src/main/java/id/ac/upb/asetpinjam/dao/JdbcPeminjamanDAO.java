package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String KOLOM_JOIN = "p.id, p.aset_kode, p.mulai, p.selesai, p.status, " + "m.id AS peminjam_id, m.nama AS peminjam_nama " + "FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id";
    private static final String SQL_SIMPAN = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI = "SELECT " + KOLOM_JOIN + " WHERE p.id = ?";
    private static final String SQL_SEMUA = "SELECT " + KOLOM_JOIN + " ORDER BY p.mulai, p.id";
    private static final String SQL_PERBARUI_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";
    private static final String SQL_CARI_PEMINJAM = "SELECT id, nama FROM peminjam WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        try (Connection koneksi = sumberKoneksi.get(); PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(dariBaris(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    public List<Peminjaman> semua() {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            List<Peminjaman> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar peminjaman", e);
        }
    }

        /** Minggu 14: mencari satu peminjam di tabel peminjam. */
    public Optional<Peminjam> cariPeminjam(String id) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI_PEMINJAM)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Peminjam(rs.getString("id"), rs.getString("nama")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        try (Connection koneksi = sumberKoneksi.get(); PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI_STATUS)) {            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }

    private Peminjaman dariBaris(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String kodeAset = rs.getString("aset_kode");
        Aset aset = asetDao.cariByKode(kodeAset).orElseThrow(
                () -> new DataAksesException("Aset " + kodeAset + " untuk peminjaman " + id + " tidak ditemukan", null));
        Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
        Peminjaman hasil = new Peminjaman(
                id,
                peminjam,
                aset,
                rs.getTimestamp("mulai").toLocalDateTime(),
                rs.getTimestamp("selesai").toLocalDateTime());
        hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
        return hasil;
    }
}