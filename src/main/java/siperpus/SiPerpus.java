package siperpus;

import java.util.List;
import java.util.Scanner;
import siperpus.barcode.InputManualBarcode;
import siperpus.barcode.PembacaBarcode;
import siperpus.barcode.ScannerFisikBarcode;
import siperpus.exception.AturanSirkulasiException;
import siperpus.model.Anggota;
import siperpus.model.Buku;
import siperpus.model.Pengguna;
import siperpus.model.Petugas;
import siperpus.model.RakBuku;
import siperpus.model.TransaksiSirkulasi;
import siperpus.repository.InMemoryRepository;
import siperpus.repository.Repository;
import siperpus.service.SirkulasiService;
import siperpus.ui.PerpustakaanView;

/**
 * Titik masuk utama (Composition Root) aplikasi SiPerpus v4.
 */
public class SiPerpus {
    public static void main(String[] args) {
        Scanner consoleScanner = new Scanner(System.in);

        // 1. Inisialisasi Repositori Generik
        Repository<TransaksiSirkulasi, String> transaksiRepo =
                new InMemoryRepository<>("Transaksi", TransaksiSirkulasi::getIdTransaksi);
        Repository<Anggota, String> anggotaRepo =
                new InMemoryRepository<>("Anggota", Anggota::getIdPengguna);
        Repository<RakBuku, String> rakRepo =
                new InMemoryRepository<>("RakBuku", RakBuku::getKodeRak);

        // 2. Merakit Perangkat Barcode & Service (Dependency Injection)
        PembacaBarcode scannerFisik = new ScannerFisikBarcode("Barcode Scanner", consoleScanner);
        PembacaBarcode scannerManual = new InputManualBarcode(consoleScanner);
        SirkulasiService sirkulasiService = new SirkulasiService(
                transaksiRepo, anggotaRepo, rakRepo, scannerFisik
        );

        // 3. Inisialisasi Data Master Awal
        Petugas petugas1 = new Petugas("PTG-01", "Dany Akhdan Imaduddin", "dany_admin", "untidar2026");
        Anggota anggota1 = new Anggota("AGT-001", "Muhammad Hanif Raharjo", "2505060074", "KTM-0074", true);
        Anggota anggota2 = new Anggota("AGT-002", "Nayla Rahmadani", "2505060075", "KTM-0075", true);
        Anggota anggotaNonAktif = new Anggota("AGT-003", "Gavin Nonaktif", "2505060073", "KTM-0073", false);

        try {
            sirkulasiService.simpanAnggotaAwal(anggota1);
            sirkulasiService.simpanAnggotaAwal(anggota2);
            sirkulasiService.simpanAnggotaAwal(anggotaNonAktif);
        } catch (AturanSirkulasiException e) {
            System.out.println("[INIT ERROR] " + e.getMessage());
        }

        RakBuku rakTI = new RakBuku("RAK-A1", "Lantai 2 - Zona Teknologi Informasi");
        rakTI.tambahBuku(new Buku("978-602-01", "BK-101", "Pemrograman Berorientasi Objek Java", 3));
        rakTI.tambahBuku(new Buku("978-602-02", "BK-102", "Clean Architecture & Prinsip SOLID", 2));
        rakTI.tambahBuku(new Buku("978-602-03", "BK-103", "Basis Data & Big Data Spark", 1));

        RakBuku rakUmum = new RakBuku("RAK-B1", "Lantai 1 - Zona Referensi Umum");
        rakUmum.tambahBuku(new Buku("978-602-04", "BK-104", "Algoritma dan Struktur Data", 4));

        sirkulasiService.simpanRak(rakTI);
        sirkulasiService.simpanRak(rakUmum);

        // Demonstrasi Polimorfisme Pengguna
        List<Pengguna> daftarPengguna = List.of(petugas1, anggota1, anggota2);
        System.out.println("=== VERIFIKASI ENTITAS PENGGUNA (POLIMORFISME) ===");
        for (Pengguna p : daftarPengguna) {
            System.out.println("- " + p.getNama() + " -> Peran: " + p.getPeran());
        }

        // 4. Jalankan Antarmuka Konsol
        PerpustakaanView view = new PerpustakaanView(
                sirkulasiService, petugas1, scannerFisik, scannerManual, consoleScanner
        );
        view.tampilkanMenuUtama();
    }
}
