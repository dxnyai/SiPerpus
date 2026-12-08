package siperpus.exception;

/**
 * Induk exception bisnis untuk seluruh kesalahan operasional SiPerpus.
 */
public class SiPerpusException extends Exception {
    private static final long serialVersionUID = 1L;

    public SiPerpusException(String pesan) {
        super(pesan);
    }

    public SiPerpusException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
