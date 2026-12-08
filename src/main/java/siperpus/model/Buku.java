package siperpus.model;

import java.util.Objects;
import siperpus.exception.StokTidakCukupException;

/**
 * Entitas koleksi buku perpustakaan beserta validasi stok.
 */
public class Buku {
    private final String isbn;
    private final String barcodeBuku;
    private final String judul;
    private int stok;

    public Buku(String isbn, String barcodeBuku, String judul, int stok) {
        if (isbn == null || isbn.isBlank() || barcodeBuku == null || barcodeBuku.isBlank()) {
            throw new IllegalArgumentException("ISBN dan Barcode Buku wajib diisi.");
        }
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul buku wajib diisi.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal buku tidak boleh negatif.");
        }
        this.isbn = isbn.trim();
        this.barcodeBuku = barcodeBuku.trim();
        this.judul = judul.trim();
        this.stok = stok;
    }

    public boolean isTersedia() {
        return stok > 0;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah peminjaman harus lebih dari 0.");
        }
        if (this.stok < jumlah) {
            throw new StokTidakCukupException(barcodeBuku, jumlah, stok);
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengembalian harus lebih dari 0.");
        }
        this.stok += jumlah;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getBarcodeBuku() {
        return barcodeBuku;
    }

    public String getJudul() {
        return judul;
    }

    public int getStok() {
        return stok;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Buku other)) {
            return false;
        }
        return barcodeBuku.equalsIgnoreCase(other.barcodeBuku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(barcodeBuku.toUpperCase());
    }
}
