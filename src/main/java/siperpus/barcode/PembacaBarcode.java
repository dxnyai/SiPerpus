package siperpus.barcode;

/**
 * Kontrak abstrak perangkat pembaca kode barcode (KTM dan Buku).
 */
public interface PembacaBarcode {
    String pindaiKode();
    String getNamaMode();
}
