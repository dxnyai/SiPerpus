package siperpus.model;

/**
 * Rincian item buku dalam satu transaksi peminjaman (relasi Komposisi).
 */
public class ItemPeminjaman {
    private final Buku buku;
    private int jumlah;

    ItemPeminjaman(Buku buku, int jumlah) {
        if (buku == null) {
            throw new IllegalArgumentException("Buku tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus > 0.");
        }
        this.buku = buku;
        this.jumlah = jumlah;
    }

    void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus > 0.");
        }
        this.jumlah += tambahan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public Buku getBuku() {
        return buku;
    }
}
