package siperpus.model;

import java.util.Objects;

/**
 * Entitas anggota perpustakaan (pemustaka) pemilik barcode KTM.
 */
public class Anggota extends Pengguna {
    private final String nim;
    private final String barcodeKtm;
    private boolean aktif;

    public Anggota(String idPengguna, String nama, String nim, String barcodeKtm, boolean aktif) {
        super(idPengguna, nama);
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM anggota wajib diisi.");
        }
        if (barcodeKtm == null || barcodeKtm.isBlank()) {
            throw new IllegalArgumentException("Barcode KTM wajib diisi.");
        }
        this.nim = nim.trim();
        this.barcodeKtm = barcodeKtm.trim();
        this.aktif = aktif;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public String getNim() {
        return nim;
    }

    public String getBarcodeKtm() {
        return barcodeKtm;
    }

    @Override
    public String getPeran() {
        return "Anggota Pemustaka";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Anggota other)) {
            return false;
        }
        return barcodeKtm.equalsIgnoreCase(other.barcodeKtm);
    }

    @Override
    public int hashCode() {
        return Objects.hash(barcodeKtm.toUpperCase());
    }
}
