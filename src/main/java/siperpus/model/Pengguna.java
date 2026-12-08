package siperpus.model;

/**
 * Kelas induk abstrak untuk identitas pengguna perpustakaan.
 */
public abstract class Pengguna {
    private final String idPengguna;
    private final String nama;

    protected Pengguna(String idPengguna, String nama) {
        if (idPengguna == null || idPengguna.isBlank()) {
            throw new IllegalArgumentException("ID Pengguna tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        this.idPengguna = idPengguna.trim();
        this.nama = nama.trim();
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public abstract String getPeran();
}
