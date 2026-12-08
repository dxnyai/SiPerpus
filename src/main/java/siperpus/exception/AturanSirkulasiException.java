package siperpus.exception;

/**
 * Exception untuk pelanggaran aturan bisnis sirkulasi atau registrasi
 * (misalnya anggota non-aktif, pengembalian ganda, atau duplikasi kode).
 */
public class AturanSirkulasiException extends SiPerpusException {
    private static final long serialVersionUID = 1L;

    public AturanSirkulasiException(String pesan) {
        super(pesan);
    }
}
