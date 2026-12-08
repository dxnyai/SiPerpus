package siperpus.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import siperpus.barcode.PembacaBarcode;
import siperpus.exception.AturanSirkulasiException;
import siperpus.exception.DataTidakDitemukanException;
import siperpus.exception.SiPerpusException;
import siperpus.exception.StokTidakCukupException;
import siperpus.model.Anggota;
import siperpus.model.Buku;
import siperpus.model.Petugas;
import siperpus.model.RakBuku;
import siperpus.model.StatusTransaksi;
import siperpus.model.TransaksiSirkulasi;
import siperpus.repository.InMemoryRepository;
import siperpus.repository.Repository;

class SirkulasiServiceTest {
    private Repository<TransaksiSirkulasi, String> transaksiRepo;
    private Repository<Anggota, String> anggotaRepo;
    private Repository<RakBuku, String> rakRepo;
    private SirkulasiService service;
    private Petugas petugas;
    private Anggota anggotaAktif;
    private Anggota anggotaNonAktif;
    private Buku bukuJava;
    private Buku bukuHabis;

    @BeforeEach
    void siapkanLingkungan() throws AturanSirkulasiException {
        transaksiRepo = new InMemoryRepository<>("Transaksi", TransaksiSirkulasi::getIdTransaksi);
        anggotaRepo = new InMemoryRepository<>("Anggota", Anggota::getIdPengguna);
        rakRepo = new InMemoryRepository<>("RakBuku", RakBuku::getKodeRak);

        PembacaBarcode scannerTiruan = new PembacaBarcode() {
            @Override
            public String pindaiKode() {
                return "KTM-0074";
            }

            @Override
            public String getNamaMode() {
                return "Mock Scanner";
            }
        };

        service = new SirkulasiService(transaksiRepo, anggotaRepo, rakRepo, scannerTiruan);
        petugas = new Petugas("PTG-01", "Dany", "admin", "untidar2026");
        anggotaAktif = new Anggota("AGT-001", "Hanif", "2505060074", "KTM-0074", true);
        anggotaNonAktif = new Anggota("AGT-002", "Gavin", "2505060073", "KTM-0073", false);

        service.simpanAnggotaAwal(anggotaAktif);
        service.simpanAnggotaAwal(anggotaNonAktif);

        RakBuku rakTI = new RakBuku("RAK-A1", "Lantai 2 - TI");
        bukuJava = new Buku("978-01", "BK-101", "Java OOP", 3);
        bukuHabis = new Buku("978-02", "BK-102", "Clean Code", 0);
        rakTI.tambahBuku(bukuJava);
        rakTI.tambahBuku(bukuHabis);
        service.simpanRak(rakTI);
    }

    @Test
    @DisplayName("Pendaftaran anggota baru berhasil dan otomatis aktif")
    void daftarAnggotaBaruBerhasil() throws SiPerpusException {
        Anggota baru = service.daftarkanAnggota("Rosifa", "2505060069", "KTM-0069");
        assertAll(
                () -> assertEquals("AGT-003", baru.getIdPengguna()),
                () -> assertTrue(baru.isAktif()),
                () -> assertEquals(baru, service.cariAnggotaByBarcode("KTM-0069"))
        );
    }

    @Test
    @DisplayName("Pendaftaran anggota gagal jika barcode KTM sudah terdaftar")
    void daftarAnggotaGagalBarcodeDuplikat() {
        assertThrows(
                AturanSirkulasiException.class,
                () -> service.daftarkanAnggota("Duplikat", "2505060088", "KTM-0074")
        );
    }

    @Test
    @DisplayName("Pendaftaran anggota gagal jika NIM sudah terdaftar")
    void daftarAnggotaGagalNimDuplikat() {
        assertThrows(
                AturanSirkulasiException.class,
                () -> service.daftarkanAnggota("Duplikat", "2505060074", "KTM-0088")
        );
    }

    @Test
    @DisplayName("Tambah buku ke rak valid berhasil dan dapat ditemukan lewat barcode")
    void tambahBukuKeRakBerhasil() throws SiPerpusException {
        Buku baru = service.tambahBukuKeRak("RAK-A1", "978-09", "BK-109", "Struktur Data", 4);
        assertAll(
                () -> assertEquals("BK-109", baru.getBarcodeBuku()),
                () -> assertEquals(4, baru.getStok()),
                () -> assertEquals(baru, service.cariBukuByBarcode("BK-109"))
        );
    }

    @Test
    @DisplayName("Tambah buku gagal jika kode rak tidak ditemukan")
    void tambahBukuGagalRakTidakAda() {
        assertThrows(
                DataTidakDitemukanException.class,
                () -> service.tambahBukuKeRak("RAK-Z9", "978-09", "BK-109", "Struktur Data", 2)
        );
    }

    @Test
    @DisplayName("Tambah buku gagal jika barcode buku sudah ada di rak")
    void tambahBukuGagalBarcodeDuplikat() {
        assertThrows(
                AturanSirkulasiException.class,
                () -> service.tambahBukuKeRak("RAK-A1", "978-01", "BK-101", "Duplikat", 2)
        );
    }

    @Test
    @DisplayName("Peminjaman ditolak untuk anggota berstatus non-aktif")
    void peminjamanGagalAnggotaNonAktif() {
        assertThrows(
                AturanSirkulasiException.class,
                () -> service.prosesPeminjaman(petugas, anggotaNonAktif, List.of(bukuJava))
        );
        assertEquals(3, bukuJava.getStok());
    }

    @Test
    @DisplayName("Peminjaman ditolak jika keranjang buku kosong")
    void peminjamanGagalKeranjangKosong() {
        assertThrows(
                AturanSirkulasiException.class,
                () -> service.prosesPeminjaman(petugas, anggotaAktif, List.of())
        );
    }

    @Test
    @DisplayName("Pengembalian gagal jika ID transaksi tidak ditemukan")
    void pengembalianGagalIdTidakDitemukan() {
        assertThrows(
                DataTidakDitemukanException.class,
                () -> service.prosesPengembalian("TRX-999", LocalDate.now())
        );
    }

    @Test
    @DisplayName("Pengembalian ganda pada transaksi DIKEMBALIKAN ditolak")
    void pengembalianGandaDitolak() throws SiPerpusException {
        service.prosesPeminjaman(petugas, anggotaAktif, List.of(bukuJava));
        service.prosesPengembalian("TRX-001", LocalDate.now());

        assertThrows(
                AturanSirkulasiException.class,
                () -> service.prosesPengembalian("TRX-001", LocalDate.now())
        );
        assertEquals(3, bukuJava.getStok());
    }

    @Test
    @DisplayName("Integrasi 1: Daftar anggota baru -> tambah buku ke rak -> pinjam -> kembali tepat waktu")
    void integrasiAlurDaftarTambahPinjamKembali() throws SiPerpusException {
        Anggota anggotaBaru = service.daftarkanAnggota("Nayla", "2505060075", "KTM-0075");
        Buku bukuBaru = service.tambahBukuKeRak("RAK-A1", "978-10", "BK-110", "Design Patterns", 2);

        TransaksiSirkulasi trx = service.prosesPeminjaman(petugas, anggotaBaru, List.of(bukuBaru));
        assertEquals(1, bukuBaru.getStok());
        assertEquals(StatusTransaksi.DIPINJAM, trx.getStatus());

        TransaksiSirkulasi kembali = service.prosesPengembalian(trx.getIdTransaksi(), LocalDate.now().plusDays(3));
        assertAll(
                () -> assertEquals(StatusTransaksi.DIKEMBALIKAN, kembali.getStatus()),
                () -> assertEquals(2, bukuBaru.getStok()),
                () -> assertNull(kembali.getDenda()),
                () -> assertEquals(1, service.ambilSemuaTransaksi().size())
        );
    }

    @Test
    @DisplayName("Integrasi 2: Pinjam buku sama 2x digabung jadi 1 item & denda terlambat 3 hari = Rp 6.000")
    void integrasiGabungItemDanDendaTerlambat() throws SiPerpusException {
        TransaksiSirkulasi trx = service.prosesPeminjaman(petugas, anggotaAktif, List.of(bukuJava, bukuJava));
        assertAll(
                () -> assertEquals(1, trx.getDaftarItem().size()),
                () -> assertEquals(2, trx.getDaftarItem().get(0).getJumlah()),
                () -> assertEquals(1, bukuJava.getStok())
        );

        LocalDate tglTerlambat3Hari = LocalDate.now().plusDays(10);
        TransaksiSirkulasi selesai = service.prosesPengembalian(trx.getIdTransaksi(), tglTerlambat3Hari);
        assertAll(
                () -> assertEquals(StatusTransaksi.DIKEMBALIKAN, selesai.getStatus()),
                () -> assertEquals(3, bukuJava.getStok()),
                () -> assertNotNull(selesai.getDenda()),
                () -> assertEquals(3, selesai.getDenda().getHariTerlambat()),
                () -> assertEquals(6000, selesai.getDenda().getTotalDenda())
        );
    }

    @Test
    @DisplayName("Integrasi 3: Peminjaman gagal di buku kedua memulihkan stok buku pertama (rollback)")
    void integrasiRollbackStokJikaGagalDiTengah() {
        assertThrows(
                StokTidakCukupException.class,
                () -> service.prosesPeminjaman(petugas, anggotaAktif, List.of(bukuJava, bukuHabis))
        );
        assertAll(
                () -> assertEquals(3, bukuJava.getStok(), "Stok buku pertama harus dikembalikan utuh"),
                () -> assertTrue(service.ambilSemuaTransaksi().isEmpty(), "Transaksi gagal tidak boleh tersimpan")
        );
    }
}
