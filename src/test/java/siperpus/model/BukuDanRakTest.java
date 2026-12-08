package siperpus.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import siperpus.exception.StokTidakCukupException;

class BukuDanRakTest {

    @ParameterizedTest(name = "Stok 5 dikurangi {0} -> sisa {1}")
    @CsvSource({"1, 4", "4, 1", "5, 0"})
    @DisplayName("Uji nilai batas valid pengurangan stok buku")
    void kurangiStokValid(int jumlah, int sisaDiharapkan) throws StokTidakCukupException {
        Buku buku = new Buku("978-01", "BK-101", "Java OOP", 5);
        buku.kurangiStok(jumlah);
        assertEquals(sisaDiharapkan, buku.getStok());
    }

    @ParameterizedTest(name = "Stok 5 dikurangi {0} -> IllegalArgumentException")
    @CsvSource({"0", "-1"})
    @DisplayName("Uji batas bawah tidak valid pengurangan stok (<= 0)")
    void kurangiStokTidakValid(int jumlah) {
        Buku buku = new Buku("978-01", "BK-101", "Java OOP", 5);
        assertThrows(IllegalArgumentException.class, () -> buku.kurangiStok(jumlah));
        assertEquals(5, buku.getStok());
    }

    @Test
    @DisplayName("Uji batas atas tidak valid: kurangi 6 dari stok 5 melempar StokTidakCukupException")
    void kurangiStokMelebihiTersedia() {
        Buku buku = new Buku("978-01", "BK-101", "Java OOP", 5);
        StokTidakCukupException ex = assertThrows(
                StokTidakCukupException.class,
                () -> buku.kurangiStok(6)
        );
        assertAll(
                () -> assertEquals("BK-101", ex.getBarcodeBuku()),
                () -> assertEquals(6, ex.getDiminta()),
                () -> assertEquals(5, ex.getTersedia()),
                () -> assertEquals(5, buku.getStok())
        );
    }

    @Test
    @DisplayName("equals dan hashCode Buku menyatukan objek berbarcode sama pada HashSet")
    void equalsDanHashCodeBuku() {
        Set<Buku> setBuku = new HashSet<>();
        setBuku.add(new Buku("978-01", "BK-101", "Java OOP", 3));
        setBuku.add(new Buku("978-01", "bk-101", "Java OOP Edisi 2", 5));
        assertEquals(1, setBuku.size());
    }

    @Test
    @DisplayName("RakBuku mencegah duplikasi buku berbarcode sama (LinkedHashSet)")
    void rakBukuCegahDuplikasi() {
        RakBuku rak = new RakBuku("RAK-A1", "Lantai 2");
        rak.tambahBuku(new Buku("978-01", "BK-101", "Java OOP", 2));
        rak.tambahBuku(new Buku("978-01", "BK-101", "Java OOP", 2));
        assertEquals(1, rak.getDaftarBuku().size());
    }
}
