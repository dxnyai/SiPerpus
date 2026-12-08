package siperpus.model;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Entitas rak fisik perpustakaan yang menampung koleksi buku (relasi Agregasi).
 */
public class RakBuku {
    private final String kodeRak;
    private final String lokasi;
    private final Set<Buku> daftarBuku = new LinkedHashSet<>();

    public RakBuku(String kodeRak, String lokasi) {
        if (kodeRak == null || kodeRak.isBlank()) {
            throw new IllegalArgumentException("Kode rak wajib diisi.");
        }
        if (lokasi == null || lokasi.isBlank()) {
            throw new IllegalArgumentException("Lokasi rak wajib diisi.");
        }
        this.kodeRak = kodeRak.trim().toUpperCase();
        this.lokasi = lokasi.trim();
    }

    public void tambahBuku(Buku buku) {
        if (buku == null) {
            throw new IllegalArgumentException("Buku tidak boleh null.");
        }
        daftarBuku.add(buku);
    }

    public boolean hapusBuku(String barcodeBuku) {
        if (barcodeBuku == null) {
            return false;
        }
        return daftarBuku.removeIf(b -> b.getBarcodeBuku().equalsIgnoreCase(barcodeBuku.trim()));
    }

    public List<Buku> getDaftarBuku() {
        return List.copyOf(daftarBuku);
    }

    public String getKodeRak() {
        return kodeRak;
    }

    public String getLokasi() {
        return lokasi;
    }
}
