package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: AsetRepository yang menyimpan ke PostgreSQL lewat JdbcAsetDAO dari modul core.
 * Aktif hanya pada profil "jdbc" sehingga tes Minggu 12-13 tetap memakai InMemoryAsetRepository.
 * simpan(...) bersifat upsert (A-15): kode yang sudah ada diperbarui, kode baru disisipkan.
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository {

    private final JdbcAsetDAO dao = new JdbcAsetDAO(Koneksi::baru);

    @Override
    public void simpan(Aset aset) {
        if (dao.cariByKode(aset.getKode()).isPresent()) {
            dao.perbarui(aset);
        } else {
            dao.simpan(aset);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}