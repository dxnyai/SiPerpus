package siperpus.model;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import siperpus.exception.AturanSirkulasiException;
import siperpus.exception.StokTidakCukupException;

/**
 * Entitas transaksi sirkulasi peminjaman dan pengembalian buku.
 */
public class TransaksiSirkulasi {
    private static final int TARIF_DENDA_HARIAN = 2000;

    private final String idTransaksi;
    private final LocalDate tanggalPinjam;
    private final LocalDate jatuhTempo;
    private LocalDate tanggalKembali;
    private StatusTransaksi status;
    private final Anggota anggota;
    private final Petugas petugas;
    private final Map<Buku, ItemPeminjaman> daftarItem = new LinkedHashMap<>();
    private Denda denda;

    public TransaksiSirkulasi(String idTransaksi, Petugas petugas, Anggota anggota,
                              LocalDate tanggalPinjam, int lamaPinjamHari) throws AturanSirkulasiException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new IllegalArgumentException("ID transaksi wajib diisi.");
        }
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas pencatat wajib ada.");
        }
        if (tanggalPinjam == null || lamaPinjamHari <= 0) {
            throw new IllegalArgumentException("Tanggal pinjam dan lama pinjam (> 0) harus valid.");
        }
        if (anggota == null || !anggota.isAktif()) {
            throw new AturanSirkulasiException("Transaksi ditolak: Anggota tidak terdaftar atau status non-aktif.");
        }

        this.idTransaksi = idTransaksi.trim();
        this.petugas = petugas;
        this.anggota = anggota;
        this.tanggalPinjam = tanggalPinjam;
        this.jatuhTempo = tanggalPinjam.plusDays(lamaPinjamHari);
        this.status = StatusTransaksi.DIPINJAM;
    }

    public void tambahItem(Buku buku, int jumlah) throws StokTidakCukupException, AturanSirkulasiException {
        if (this.status != StatusTransaksi.DIPINJAM) {
            throw new AturanSirkulasiException("Tidak dapat menambah item pada transaksi yang sudah selesai.");
        }
        if (buku == null) {
            throw new IllegalArgumentException("Buku tidak boleh null.");
        }
        buku.kurangiStok(jumlah);

        ItemPeminjaman item = daftarItem.get(buku);
        if (item == null) {
            daftarItem.put(buku, new ItemPeminjaman(buku, jumlah));
        } else {
            item.tambahJumlah(jumlah);
        }
    }

    /**
     * Mengembalikan seluruh stok buku apabila proses transaksi dibatalkan sebelum disimpan.
     */
    public void pulihkanStokItem() {
        for (ItemPeminjaman item : daftarItem.values()) {
            item.getBuku().tambahStok(item.getJumlah());
        }
        daftarItem.clear();
    }

    public void selesaikanPengembalian(LocalDate tglKembali) throws AturanSirkulasiException {
        if (this.status == StatusTransaksi.DIKEMBALIKAN) {
            throw new AturanSirkulasiException("Transaksi " + idTransaksi + " sudah dikembalikan sebelumnya.");
        }
        if (daftarItem.isEmpty()) {
            throw new AturanSirkulasiException("Transaksi tidak memiliki item buku.");
        }
        if (tglKembali == null || tglKembali.isBefore(tanggalPinjam)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        }

        this.tanggalKembali = tglKembali;
        for (ItemPeminjaman item : daftarItem.values()) {
            item.getBuku().tambahStok(item.getJumlah());
        }

        if (tglKembali.isAfter(jatuhTempo)) {
            this.denda = new Denda(TARIF_DENDA_HARIAN);
            this.denda.hitungDenda(jatuhTempo, tglKembali);
        }

        this.status = StatusTransaksi.DIKEMBALIKAN;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public List<ItemPeminjaman> getDaftarItem() {
        return List.copyOf(daftarItem.values());
    }

    public Denda getDenda() {
        return denda;
    }
}
