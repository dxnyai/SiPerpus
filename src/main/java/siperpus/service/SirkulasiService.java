package siperpus.service;

import java.time.LocalDate;
import java.util.List;
import siperpus.barcode.PembacaBarcode;
import siperpus.exception.AturanSirkulasiException;
import siperpus.exception.DataTidakDitemukanException;
import siperpus.exception.SiPerpusException;
import siperpus.exception.StokTidakCukupException;
import siperpus.model.Anggota;
import siperpus.model.Buku;
import siperpus.model.Petugas;
import siperpus.model.RakBuku;
import siperpus.model.TransaksiSirkulasi;
import siperpus.repository.Repository;

/**
 * Layanan utama orkestrasi anggota, rak buku, peminjaman, dan pengembalian SiPerpus.
 */
public class SirkulasiService {
    private static final int LAMA_PINJAM_DEFAULT = 7;

    private final Repository<TransaksiSirkulasi, String> transaksiRepo;
    private final Repository<Anggota, String> anggotaRepo;
    private final Repository<RakBuku, String> rakRepo;
    private PembacaBarcode scanner;
    private int urutanTransaksi = 1;
    private int urutanAnggota = 1;

    public SirkulasiService(Repository<TransaksiSirkulasi, String> transaksiRepo,
                            Repository<Anggota, String> anggotaRepo,
                            Repository<RakBuku, String> rakRepo,
                            PembacaBarcode scanner) {
        this.transaksiRepo = transaksiRepo;
        this.anggotaRepo = anggotaRepo;
        this.rakRepo = rakRepo;
        this.scanner = scanner;
    }

    public void setScanner(PembacaBarcode scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Perangkat scanner tidak boleh null.");
        }
        this.scanner = scanner;
    }

    public String getNamaModeScanner() {
        return scanner.getNamaMode();
    }

    public String pindaiKodeBarcode() {
        return scanner.pindaiKode();
    }

    // --- Pengelolaan Anggota ---

    public void simpanAnggotaAwal(Anggota anggota) throws AturanSirkulasiException {
        validasiDuplikatAnggota(anggota.getNim(), anggota.getBarcodeKtm());
        anggotaRepo.simpan(anggota);
        urutanAnggota = Math.max(urutanAnggota, anggotaRepo.semua().size() + 1);
    }

    public Anggota daftarkanAnggota(String nama, String nim, String barcodeKtm) throws AturanSirkulasiException {
        if (nim == null || nim.isBlank() || barcodeKtm == null || barcodeKtm.isBlank()) {
            throw new IllegalArgumentException("NIM dan Barcode KTM wajib diisi.");
        }
        validasiDuplikatAnggota(nim.trim(), barcodeKtm.trim());

        String idBaru;
        do {
            idBaru = String.format("AGT-%03d", urutanAnggota++);
        } while (anggotaRepo.cari(idBaru).isPresent());

        Anggota anggotaBaru = new Anggota(idBaru, nama, nim, barcodeKtm, true);
        anggotaRepo.simpan(anggotaBaru);
        return anggotaBaru;
    }

    private void validasiDuplikatAnggota(String nim, String barcodeKtm) throws AturanSirkulasiException {
        for (Anggota a : anggotaRepo.semua()) {
            if (a.getBarcodeKtm().equalsIgnoreCase(barcodeKtm)) {
                throw new AturanSirkulasiException("Barcode KTM '" + barcodeKtm + "' sudah terdaftar.");
            }
            if (a.getNim().equalsIgnoreCase(nim)) {
                throw new AturanSirkulasiException("NIM '" + nim + "' sudah terdaftar.");
            }
        }
    }

    public Anggota cariAnggotaByBarcode(String barcodeKtm) throws DataTidakDitemukanException {
        if (barcodeKtm == null || barcodeKtm.isBlank()) {
            throw new IllegalArgumentException("Barcode KTM tidak boleh kosong.");
        }
        for (Anggota a : anggotaRepo.semua()) {
            if (a.getBarcodeKtm().equalsIgnoreCase(barcodeKtm.trim())) {
                return a;
            }
        }
        throw new DataTidakDitemukanException("Anggota (KTM)", barcodeKtm.trim());
    }

    public List<Anggota> ambilSemuaAnggota() {
        return anggotaRepo.semua();
    }

    // --- Pengelolaan Rak & Buku ---

    public void simpanRak(RakBuku rak) {
        rakRepo.simpan(rak);
    }

    public Buku tambahBukuKeRak(String kodeRak, String isbn, String barcodeBuku,
                                String judul, int stok) throws DataTidakDitemukanException, AturanSirkulasiException {
        if (kodeRak == null || kodeRak.isBlank()) {
            throw new IllegalArgumentException("Kode rak wajib diisi.");
        }
        RakBuku rak = rakRepo.ambil(kodeRak.trim().toUpperCase());

        if (barcodeBuku == null || barcodeBuku.isBlank()) {
            throw new IllegalArgumentException("Barcode buku wajib diisi.");
        }
        String kodeBarcode = barcodeBuku.trim();
        for (RakBuku r : rakRepo.semua()) {
            for (Buku b : r.getDaftarBuku()) {
                if (b.getBarcodeBuku().equalsIgnoreCase(kodeBarcode)) {
                    throw new AturanSirkulasiException(
                            "Barcode buku '" + kodeBarcode + "' sudah ada di rak " + r.getKodeRak() + ".");
                }
            }
        }

        Buku bukuBaru = new Buku(isbn, kodeBarcode, judul, stok);
        rak.tambahBuku(bukuBaru);
        return bukuBaru;
    }

    public Buku cariBukuByBarcode(String barcodeBuku) throws DataTidakDitemukanException {
        if (barcodeBuku == null || barcodeBuku.isBlank()) {
            throw new IllegalArgumentException("Barcode buku tidak boleh kosong.");
        }
        String target = barcodeBuku.trim();
        for (RakBuku rak : rakRepo.semua()) {
            for (Buku b : rak.getDaftarBuku()) {
                if (b.getBarcodeBuku().equalsIgnoreCase(target)) {
                    return b;
                }
            }
        }
        throw new DataTidakDitemukanException("Buku", target);
    }

    public List<RakBuku> ambilSemuaRak() {
        return rakRepo.semua();
    }

    // --- Sirkulasi Peminjaman & Pengembalian ---

    public TransaksiSirkulasi prosesPeminjaman(Petugas petugas, Anggota anggota,
                                             List<Buku> daftarBuku) throws SiPerpusException {
        if (daftarBuku == null || daftarBuku.isEmpty()) {
            throw new AturanSirkulasiException("Daftar buku yang dipinjam tidak boleh kosong.");
        }

        String idBaru = String.format("TRX-%03d", urutanTransaksi);
        TransaksiSirkulasi transaksi = new TransaksiSirkulasi(
                idBaru, petugas, anggota, LocalDate.now(), LAMA_PINJAM_DEFAULT);

        try {
            for (Buku buku : daftarBuku) {
                transaksi.tambahItem(buku, 1);
            }
        } catch (StokTidakCukupException | AturanSirkulasiException | IllegalArgumentException e) {
            transaksi.pulihkanStokItem();
            throw e;
        }

        urutanTransaksi++;
        transaksiRepo.simpan(transaksi);
        return transaksi;
    }

    public TransaksiSirkulasi prosesPengembalian(String idTransaksi) throws SiPerpusException {
        return prosesPengembalian(idTransaksi, LocalDate.now());
    }

    public TransaksiSirkulasi prosesPengembalian(String idTransaksi, LocalDate tglKembali) throws SiPerpusException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new IllegalArgumentException("ID Transaksi wajib diisi.");
        }
        TransaksiSirkulasi transaksi = transaksiRepo.ambil(idTransaksi.trim().toUpperCase());
        transaksi.selesaikanPengembalian(tglKembali);
        return transaksi;
    }

    public List<TransaksiSirkulasi> ambilSemuaTransaksi() {
        return transaksiRepo.semua();
    }
}
