# SiPerpus — Sistem Manajemen Perpustakaan Kampus Terintegrasi Barcode

Aplikasi konsol Java berbasis Pemrograman Berorientasi Objek (PBO) untuk mengelola pendaftaran anggota, koleksi buku pada rak, transaksi peminjaman/pengembalian buku melalui barcode KTM & buku, serta perhitungan denda otomatis.

## Fitur Utama
1. **Autentikasi Petugas** (`Petugas.autentikasi`) sebelum mengakses layanan sirkulasi.
2. **Lihat Katalog Rak Buku & Daftar Anggota** secara langsung.
3. **Daftarkan Anggota Baru** dengan validasi duplikasi NIM dan Barcode KTM.
4. **Tambah Daftar Buku ke Rak Perpus** dengan validasi kode rak dan duplikasi barcode buku.
5. **Transaksi Peminjaman Multi-Buku** via pemindai barcode (USB Scanner / Input Manual) dengan penggabungan item otomatis (`LinkedHashMap`) dan rollback stok jika terjadi kegagalan.
6. **Transaksi Pengembalian & Kalkulasi Denda** otomatis (Rp 2.000/hari keterlambatan) beserta pemulihan stok.
7. **Laporan Riwayat Sirkulasi** lengkap dengan daftar item dan denda.

## Struktur Package
```text
src/main/java/siperpus/
├── SiPerpus.java                # Composition Root & Main Class
├── exception/                   # Custom business exceptions (SiPerpusException, dll.)
├── model/                       # Entitas domain (Pengguna, Petugas, Anggota, Buku, RakBuku, TransaksiSirkulasi, ItemPeminjaman, Denda, StatusTransaksi)
├── barcode/                     # Interface PembacaBarcode & implementasinya
├── repository/                  # Generic Repository<T, ID> & InMemoryRepository<T, ID>
├── service/                     # SirkulasiService
└── ui/                          # PerpustakaanView (antarmuka konsol)
```

## Cara Menjalankan Program & Pengujian (Maven / Apache NetBeans)
### Menjalankan Unit & Integration Tests (JUnit 5)
```bash
mvn test
```

### Mengompilasi & Menjalankan Aplikasi Konsol
```bash
mvn compile exec:java
```
Atau langsung jalankan file `siperpus.SiPerpus.java` di **Apache NetBeans** (`Shift+F6`).
- **Username Petugas**: `dany_admin`
- **Password Petugas**: `untidar2026`
