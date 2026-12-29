package id.ac.upb.asetpinjam.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import id.ac.upb.asetpinjam.config.Varian;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Minggu 14: siklus peminjaman lewat API. Tiap tes memakai konteks baru (data memori bersih). */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14PeminjamanApiTest {

    @Autowired
    private MockMvc mvc;

    private void buatRuang(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                .content("{\"jenis\":\"RUANG\",\"kode\":\"" + kode + "\",\"nama\":\"Ruang Uji\",\"kapasitas\":20}"))
                .andExpect(status().isCreated());
    }

    private String ajukanJson(String kode, String mulai, String selesai) {
        return "{\"peminjamId\":\"P-01\",\"kodeAset\":\"" + kode + "\",\"mulai\":\"" + mulai
                + "\",\"selesai\":\"" + selesai + "\"}";
    }

    /** Mengajukan lalu mengembalikan id peminjaman dari respons 201. */
    private String ajukan(String kode, String mulai, String selesai) throws Exception {
        String isi = mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content(ajukanJson(kode, mulai, selesai)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(isi, "$.id");
    }

    private void aksi(String id, String nama, int statusHttp) throws Exception {
        mvc.perform(post("/api/peminjaman/" + id + "/" + nama)).andExpect(status().is(statusHttp));
    }

    @Test
    void siklusPenuhDenganKeterlambatanTigaHari() throws Exception {
        buatRuang("R-14A");
        String id = ajukan("R-14A", "2031-03-10T08:00:00", "2031-03-10T10:00:00");
        aksi(id, "setujui", 200);
        aksi(id, "pinjam", 200);
        mvc.perform(get("/api/aset/R-14A")).andExpect(jsonPath("$.status").value("DIPINJAM"));

        long dendaDiharapkan = 3L * Varian.aktif().dendaPerHari;
        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kondisi\":\"BAIK\",\"waktuKembali\":\"2031-03-13T10:00:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.denda").value(dendaDiharapkan));
        mvc.perform(get("/api/aset/R-14A")).andExpect(jsonPath("$.status").value("TERSEDIA"));
    }

    @Test
    void jadwalBentrokDitolakDenganStatus409() throws Exception {
        buatRuang("R-14B");
        ajukan("R-14B", "2031-03-10T08:00:00", "2031-03-10T10:00:00");
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content(ajukanJson("R-14B", "2031-03-10T09:00:00", "2031-03-10T11:00:00")))
                .andExpect(status().isConflict());
    }

    @Test
    void durasiRuangMelebihiBatasVarianDitolak() throws Exception {
        buatRuang("R-14C");
        int jam = Varian.aktif().batasDurasiJam + 1;
        String selesai = "2031-03-10T" + String.format("%02d", 6 + jam) + ":00:00";
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content(ajukanJson("R-14C", "2031-03-10T06:00:00", selesai)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void peminjamTidakAdaMenghasilkan404() throws Exception {
        buatRuang("R-14D");
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"peminjamId\":\"TIDAK-ADA\",\"kodeAset\":\"R-14D\","
                                + "\"mulai\":\"2031-03-10T08:00:00\",\"selesai\":\"2031-03-10T10:00:00\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void diajukanTidakBolehLangsungDipinjam() throws Exception {
        buatRuang("R-14E");
        String id = ajukan("R-14E", "2031-03-10T08:00:00", "2031-03-10T10:00:00");
        aksi(id, "pinjam", 409);
    }

    @Test
    void laporanPerPeriodeMemuatJumlahPerJenis() throws Exception {
        buatRuang("R-14F");
        ajukan("R-14F", "2031-03-10T08:00:00", "2031-03-10T10:00:00");
        mvc.perform(get("/api/laporan/peminjaman-per-periode?dari=2031-03-01&sampai=2031-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.RUANG").value(1));
    }
}