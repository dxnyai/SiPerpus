package siperpus.exception;

/**
 * Exception ketika stok buku tidak mencukupi untuk dipinjam.
 */
public class StokTidakCukupException extends SiPerpusException {
    private static final long serialVersionUID = 1L;
    private final String barcodeBuku;
    private final int diminta;
    private final int tersedia;

    public StokTidakCukupException(String barcodeBuku, int diminta, int tersedia) {
        super("Stok buku '" + barcodeBuku + "' tidak cukup: diminta " + diminta + ", tersedia " + tersedia);
        this.barcodeBuku = barcodeBuku;
        this.diminta = diminta;
        this.tersedia = tersedia;
    }

    public String getBarcodeBuku() {
        return barcodeBuku;
    }

    public int getDiminta() {
        return diminta;
    }

    public int getTersedia() {
        return tersedia;
    }
}
