package siperpus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Perhitungan denda keterlambatan pengembalian buku (relasi Komposisi).
 */
public class Denda {
    private final int tarifPerHari;
    private int hariTerlambat;
    private int totalDenda;
    private boolean lunas;

    Denda(int tarifPerHari) {
        if (tarifPerHari <= 0) {
            throw new IllegalArgumentException("Tarif denda harian harus > 0.");
        }
        this.tarifPerHari = tarifPerHari;
        this.lunas = false;
    }

    public int hitungDenda(LocalDate jatuhTempo, LocalDate tglKembali) {
        if (jatuhTempo == null || tglKembali == null) {
            throw new IllegalArgumentException("Tanggal jatuh tempo dan tanggal kembali wajib diisi.");
        }
        if (tglKembali.isAfter(jatuhTempo)) {
            this.hariTerlambat = (int) ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
            this.totalDenda = this.hariTerlambat * this.tarifPerHari;
        } else {
            this.hariTerlambat = 0;
            this.totalDenda = 0;
        }
        return this.totalDenda;
    }

    public void tandaiLunas() {
        this.lunas = true;
    }

    public int getTotalDenda() {
        return totalDenda;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public boolean isLunas() {
        return lunas;
    }
}
