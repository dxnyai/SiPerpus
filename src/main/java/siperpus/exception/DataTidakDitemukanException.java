package siperpus.exception;

/**
 * Exception ketika entitas yang dicari (Anggota, Buku, Rak, atau Transaksi) tidak ditemukan.
 */
public class DataTidakDitemukanException extends SiPerpusException {
    private static final long serialVersionUID = 1L;
    private final String jenisData;
    private final String id;

    public DataTidakDitemukanException(String jenisData, String id) {
        super(jenisData + " dengan identitas '" + id + "' tidak ditemukan.");
        this.jenisData = jenisData;
        this.id = id;
    }

    public String getJenisData() {
        return jenisData;
    }

    public String getId() {
        return id;
    }
}
