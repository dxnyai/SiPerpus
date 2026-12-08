package siperpus.ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import siperpus.barcode.PembacaBarcode;
import siperpus.exception.SiPerpusException;
import siperpus.model.Anggota;
import siperpus.model.Buku;
import siperpus.model.ItemPeminjaman;
import siperpus.model.Petugas;
import siperpus.model.RakBuku;
import siperpus.model.TransaksiSirkulasi;
import siperpus.service.SirkulasiService;

/**
 * Antarmuka konsol SiPerpus yang langsung berinteraksi dengan SirkulasiService.
 */
public class PerpustakaanView {
    private final SirkulasiService service;
    private final Petugas petugasAktif;
    private final PembacaBarcode scannerFisik;
    private final PembacaBarcode scannerManual;
    private final Scanner input;

    public PerpustakaanView(SirkulasiService service,
                            Petugas petugasAktif,
                            PembacaBarcode scannerFisik,
                            PembacaBarcode scannerManual,
                            Scanner input) {
        this.service = service;
        this.petugasAktif = petugasAktif;
        this.scannerFisik = scannerFisik;
        this.scannerManual = scannerManual;
        this.input = input;
    }

    public void tampilkanMenuUtama() {
        if (!prosesLoginPetugas()) {
            System.out.println("Autentikasi gagal. Program ditutup.");
            return;
        }

        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n=======================================================");
            System.out.println("  SIPERPUS v4 - SISTEM PERPUSTAKAAN KAMPUS BARCODE");
            System.out.println("  Petugas : " + petugasAktif.getNama());
            System.out.println("  Scanner : " + service.getNamaModeScanner());
            System.out.println("=======================================================");
            System.out.println("1. Lihat Katalog Rak Buku & Daftar Anggota");
            System.out.println("2. Daftarkan Anggota Baru");
            System.out.println("3. Tambah Daftar Buku ke Rak Perpus");
            System.out.println("4. Transaksi Peminjaman Buku (Scan Barcode)");
            System.out.println("5. Transaksi Pengembalian Buku & Cek Denda");
            System.out.println("6. Laporan Riwayat Sirkulasi");
            System.out.println("7. Ganti Mode Pembaca Barcode (USB / Manual)");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu [0-7]: ");

            String pilihan = input.nextLine().trim();
            switch (pilihan) {
                case "1" -> tampilkanKatalogDanAnggota();
                case "2" -> formDaftarAnggota();
                case "3" -> formTambahBukuKeRak();
                case "4" -> formPeminjaman();
                case "5" -> formPengembalian();
                case "6" -> tampilkanLaporan();
                case "7" -> gantiModeScanner();
                case "0" -> {
                    berjalan = false;
                    System.out.println("Terima kasih. Sistem ditutup.");
                }
                default -> System.out.println("Pilihan tidak valid. Masukkan angka 0-7.");
            }
        }
    }

    private boolean prosesLoginPetugas() {
        System.out.println("\n=== LOGIN PETUGAS SIPERPUS ===");
        System.out.println("Username Petugas: " + petugasAktif.getUsername());
        for (int coba = 1; coba <= 3; coba++) {
            System.out.print("Masukkan Password (petunjuk: untidar2026): ");
            String password = input.nextLine();
            if (petugasAktif.autentikasi(password)) {
                System.out.println("Login berhasil. Selamat datang, " + petugasAktif.getNama() + "!");
                return true;
            }
            System.out.println("Password salah (" + coba + "/3).");
        }
        return false;
    }

    private void tampilkanKatalogDanAnggota() {
        System.out.println("\n--- KATALOG KOLEKSI BUKU PER RAK ---");
        for (RakBuku rak : service.ambilSemuaRak()) {
            System.out.println("Rak [" + rak.getKodeRak() + "] - " + rak.getLokasi());
            if (rak.getDaftarBuku().isEmpty()) {
                System.out.println("  (Belum ada buku di rak ini)");
                continue;
            }
            for (Buku b : rak.getDaftarBuku()) {
                System.out.printf("  * Barcode: %-8s | ISBN: %-11s | Judul: %-34s | Stok: %d%n",
                        b.getBarcodeBuku(), b.getIsbn(), b.getJudul(), b.getStok());
            }
        }

        System.out.println("\n--- DAFTAR ANGGOTA PERPUSTAKAAN ---");
        for (Anggota a : service.ambilSemuaAnggota()) {
            System.out.printf("  * ID: %-7s | KTM: %-8s | NIM: %-10s | Nama: %-25s | Status: %s%n",
                    a.getIdPengguna(), a.getBarcodeKtm(), a.getNim(), a.getNama(),
                    a.isAktif() ? "AKTIF" : "NON-AKTIF");
        }
    }

    private void formDaftarAnggota() {
        System.out.println("\n--- PENDAFTARAN ANGGOTA BARU ---");
        try {
            System.out.print("Nama Lengkap : ");
            String nama = input.nextLine();
            System.out.print("NIM          : ");
            String nim = input.nextLine();
            System.out.print("Barcode KTM  (contoh: KTM-0076): ");
            String barcodeKtm = input.nextLine();

            Anggota baru = service.daftarkanAnggota(nama, nim, barcodeKtm);
            System.out.println("\n[BERHASIL] Anggota baru berhasil didaftarkan!");
            System.out.println("ID Anggota  : " + baru.getIdPengguna());
            System.out.println("Nama        : " + baru.getNama());
            System.out.println("NIM         : " + baru.getNim());
            System.out.println("Barcode KTM : " + baru.getBarcodeKtm());
            System.out.println("Status      : AKTIF");
        } catch (SiPerpusException | IllegalArgumentException e) {
            System.out.println("[GAGAL DAFTAR ANGGOTA] " + e.getMessage());
        }
    }

    private void formTambahBukuKeRak() {
        System.out.println("\n--- TAMBAH DAFTAR BUKU KE RAK PERPUS ---");
        try {
            System.out.println("Daftar Rak Tersedia:");
            for (RakBuku rak : service.ambilSemuaRak()) {
                System.out.println("  - " + rak.getKodeRak() + " (" + rak.getLokasi() + ")");
            }
            System.out.print("Masukkan Kode Rak tujuan (contoh: RAK-A1): ");
            String kodeRak = input.nextLine();
            System.out.print("Nomor ISBN          (contoh: 978-602-05): ");
            String isbn = input.nextLine();
            System.out.print("Barcode Buku        (contoh: BK-105): ");
            String barcodeBuku = input.nextLine();
            System.out.print("Judul Buku          : ");
            String judul = input.nextLine();
            System.out.print("Jumlah Stok Awal    : ");
            int stok = Integer.parseInt(input.nextLine().trim());

            Buku bukuBaru = service.tambahBukuKeRak(kodeRak, isbn, barcodeBuku, judul, stok);
            System.out.println("\n[BERHASIL] Buku berhasil ditambahkan ke rak " + kodeRak.trim().toUpperCase() + "!");
            System.out.println("Barcode : " + bukuBaru.getBarcodeBuku() + " | Judul: " + bukuBaru.getJudul()
                    + " | Stok: " + bukuBaru.getStok());
        } catch (NumberFormatException e) {
            System.out.println("[GAGAL TAMBAH BUKU] Stok harus berupa angka bulat.");
        } catch (SiPerpusException | IllegalArgumentException e) {
            System.out.println("[GAGAL TAMBAH BUKU] " + e.getMessage());
        }
    }

    private void formPeminjaman() {
        System.out.println("\n--- PEMINJAMAN BUKU VIA BARCODE ---");
        try {
            System.out.println("Langkah 1: Pindai Barcode Kartu Tanda Mahasiswa (KTM)");
            String kodeKtm = service.pindaiKodeBarcode();
            Anggota anggota = service.cariAnggotaByBarcode(kodeKtm);
            System.out.println("-> Pemustaka: " + anggota.getNama() + " (" + anggota.getNim() + ") | Status: "
                    + (anggota.isAktif() ? "AKTIF" : "NON-AKTIF"));

            List<Buku> keranjangBuku = new ArrayList<>();
            while (true) {
                System.out.println("\nLangkah 2: Pindai Barcode Buku (atau ketik 'SELESAI' untuk memproses)");
                String kodeBuku = service.pindaiKodeBarcode();
                if ("SELESAI".equalsIgnoreCase(kodeBuku)) {
                    break;
                }
                try {
                    Buku buku = service.cariBukuByBarcode(kodeBuku);
                    keranjangBuku.add(buku);
                    System.out.println("-> Ditambahkan: " + buku.getJudul() + " (Stok saat ini: " + buku.getStok() + ")");
                } catch (SiPerpusException e) {
                    System.out.println("[PERINGATAN] " + e.getMessage());
                }
            }

            TransaksiSirkulasi trx = service.prosesPeminjaman(petugasAktif, anggota, keranjangBuku);
            System.out.println("\n[BERHASIL] Peminjaman tercatat!");
            System.out.println("ID Transaksi : " + trx.getIdTransaksi());
            System.out.println("Jatuh Tempo  : " + trx.getJatuhTempo());
        } catch (SiPerpusException | IllegalArgumentException e) {
            System.out.println("[ERROR TRANSAKSI] " + e.getMessage());
        }
    }

    private void formPengembalian() {
        System.out.println("\n--- PENGEMBALIAN BUKU & KALKULASI DENDA ---");
        try {
            System.out.print("Masukkan ID Transaksi (contoh: TRX-001): ");
            String idTrx = input.nextLine();

            System.out.print("Simulasi keterlambatan hari (0 jika tepat waktu): ");
            int tambahHari = Integer.parseInt(input.nextLine().trim());
            if (tambahHari < 0) {
                throw new IllegalArgumentException("Jumlah hari keterlambatan tidak boleh negatif.");
            }
            LocalDate tglKembali = (tambahHari > 0) ? LocalDate.now().plusDays(7 + tambahHari) : LocalDate.now();

            TransaksiSirkulasi trx = service.prosesPengembalian(idTrx, tglKembali);
            System.out.println("\n[BERHASIL] Buku telah dikembalikan.");
            System.out.println("Status Transaksi : " + trx.getStatus());
            System.out.println("Tanggal Kembali  : " + trx.getTanggalKembali());
            if (trx.getDenda() != null && trx.getDenda().getTotalDenda() > 0) {
                trx.getDenda().tandaiLunas();
                System.out.println("Keterlambatan    : " + trx.getDenda().getHariTerlambat() + " hari");
                System.out.println("Total Denda      : Rp " + trx.getDenda().getTotalDenda() + " (LUNAS)");
            } else {
                System.out.println("Total Denda      : Rp 0 (Tepat Waktu)");
            }
        } catch (NumberFormatException e) {
            System.out.println("[ERROR PENGEMBALIAN] Input hari keterlambatan harus berupa angka.");
        } catch (SiPerpusException | IllegalArgumentException e) {
            System.out.println("[ERROR PENGEMBALIAN] " + e.getMessage());
        }
    }

    private void tampilkanLaporan() {
        System.out.println("\n--- LAPORAN RIWAYAT SIRKULASI ---");
        List<TransaksiSirkulasi> daftar = service.ambilSemuaTransaksi();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada transaksi sirkulasi.");
            return;
        }
        for (TransaksiSirkulasi t : daftar) {
            int nominalDenda = (t.getDenda() != null) ? t.getDenda().getTotalDenda() : 0;
            System.out.printf("ID: %-8s | Peminjam: %-24s | Status: %-12s | Denda: Rp %d%n",
                    t.getIdTransaksi(), t.getAnggota().getNama(), t.getStatus(), nominalDenda);
            for (ItemPeminjaman item : t.getDaftarItem()) {
                System.out.println("   -> Buku: " + item.getBuku().getJudul() + " (" + item.getJumlah() + " eks)");
            }
        }
    }

    private void gantiModeScanner() {
        System.out.println("\nPilih Perangkat Input Barcode:");
        System.out.println("1. " + scannerFisik.getNamaMode());
        System.out.println("2. " + scannerManual.getNamaMode());
        System.out.print("Pilihan [1-2]: ");
        String pilih = input.nextLine().trim();
        if ("1".equals(pilih)) {
            service.setScanner(scannerFisik);
            System.out.println("Mode diubah ke " + scannerFisik.getNamaMode());
        } else if ("2".equals(pilih)) {
            service.setScanner(scannerManual);
            System.out.println("Mode diubah ke " + scannerManual.getNamaMode());
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }
}
