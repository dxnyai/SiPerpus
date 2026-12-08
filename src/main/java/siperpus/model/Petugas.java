package siperpus.model;

/**
 * Entitas petugas perpustakaan dengan hak akses autentikasi layanan.
 */
public class Petugas extends Pengguna {
    private final String username;
    private final String password;

    public Petugas(String idPengguna, String nama, String username, String password) {
        super(idPengguna, nama);
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username petugas wajib diisi.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password petugas wajib diisi.");
        }
        this.username = username.trim();
        this.password = password;
    }

    public boolean autentikasi(String passwordInput) {
        return passwordInput != null && passwordInput.equals(this.password);
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getPeran() {
        return "Petugas Perpustakaan";
    }
}
