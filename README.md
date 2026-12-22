# Aplikasi Pencatatan Keuangan (Java Swing + MySQL)

Aplikasi GUI desktop berbasis Java Swing untuk mencatat pemasukan dan pengeluaran keuangan pribadi yang terhubung langsung ke database MySQL.

## Fitur Utama
- **Ringkasan Keuangan**: Menampilkan Total Pemasukan, Total Pengeluaran, dan Saldo Akhir secara real-time.
- **CRUD Transaksi**: Tambah, Ubah, Hapus, dan Lihat riwayat transaksi.
- **Filter & Pencarian**: Filter berdasarkan jenis (`Semua`, `Pemasukan`, `Pengeluaran`) dan pencarian kata kunci pada kategori/keterangan.
- **Auto-Setup Database**: Otomatis membuat database `db_keuangan` dan tabel `transaksi` saat pertama kali terhubung ke MySQL.
- **Pengaturan Koneksi GUI**: Tombol **Pengaturan DB** di pojok kanan atas untuk mengubah host, port, nama database, username, dan password MySQL (tersimpan di `db.properties`).

## Struktur Proyek
- `src/com/keuangan/Main.java` — Entry point aplikasi
- `src/com/keuangan/config/DatabaseConfig.java` — Koneksi & inisialisasi MySQL (`db.properties`)
- `src/com/keuangan/model/` — Model OOP (`Transaksi`, `JenisTransaksi`, `RingkasanKeuangan`)
- `src/com/keuangan/dao/` — Data Access Object (`TransaksiDAO`, `TransaksiDAOImpl`)
- `src/com/keuangan/util/CurrencyFormatter.java` — Format & parsing mata uang Rupiah
- `src/com/keuangan/ui/` — Antarmuka GUI (`MainFrame`, `DatabaseSettingsDialog`)
- `lib/mysql-connector-j-9.1.0.jar` — Driver JDBC MySQL
- `database.sql` — Skrip SQL manual (opsional, karena aplikasi sudah auto-create)

## Cara Menjalankan
1. Pastikan server **MySQL** (XAMPP, Laragon, atau MySQL Server) sudah berjalan di port `3306`.
2. Sesuaikan konfigurasi di `db.properties` jika username/password MySQL Anda berbeda (default: `root` tanpa password).
3. Kompilasi proyek:
   ```cmd
   build.bat
   ```
4. Jalankan aplikasi:
   ```cmd
   run.bat
   ```
