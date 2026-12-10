package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import org.junit.jupiter.api.Test;

class PolaDanDendaTest {

    @Test
    void buatRuang_kapasitasNegatif_melemparException() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buatRuang_kapasitasNol_melemparException() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buatRuang_kodeKosong_melemparException() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "", "Aula", "10"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buatLaptop_atributBerlebih_melemparException() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buatAlatLab_risikoHurufKecil_melemparException() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Kimia", "tinggi"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buatLaptop_jenisHasilnyaLaptop() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5/16GB", "INV-1");
        assertThat(a.getJenis()).isEqualTo(JenisAset.LAPTOP);
    }

    @Test
    void layananDenda_memakaiStrategiBuatanSendiri() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10");
        LayananDenda layanan = new LayananDenda((aset, hari) -> hari * 100L);
        assertThat(layanan.hitung(a, 5)).isEqualTo(500L);
    }

    @Test
    void layananDenda_meneruskanAsetDanHariKeStrategi() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10");
        LayananDenda layanan = new LayananDenda((aset, hari) -> aset == a && hari == 7 ? 1L : 0L);
        assertThat(layanan.hitung(a, 7)).isEqualTo(1L);
        assertThat(layanan.hitung(a, 8)).isEqualTo(0L);
    }

    @Test
    void dendaAlatLab_lebihBesarDariDendaRuang() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab Fisika", "TINGGI");
        assertThat(alat.hitungDenda(3)).isGreaterThan(ruang.hitungDenda(3));
    }
}