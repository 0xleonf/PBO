# Finance Tracker (Java Swing + MySQL)

A desktop GUI application built with Java Swing to track personal income and expenses, connected to a MySQL database.

## Key Features
- **Financial Summary**: Displays Total Income, Total Expense, and Net Balance in real time.
- **Transaction CRUD**: Create, read, update, and delete transaction records using a DAO pattern (`Connection`, `PreparedStatement`, `ResultSet`, and JDBC transactions with `commit()`/`rollback()`).
- **Non-Blocking UI**: Database operations run on background threads and update the GUI via `SwingUtilities.invokeLater`, disabling action buttons and showing status text (`Connecting...`, `Saving...`, `Deleting...`).
- **Filter & Search**: Filter by type (`All`, `Income`, `Expense`) and search by category or description.
- **Auto-Setup Database**: Automatically creates the `db_keuangan` database and `transaksi` table on first connection.
- **GUI Connection Settings**: Click **DB Settings** in the top-right corner to configure MySQL host, port, database name, username, and password (saved to `db.properties`).

## Project Structure
- `src/com/keuangan/Main.java` — Application entry point
- `src/com/keuangan/config/DatabaseConfig.java` — MySQL connection & auto-initialization (`db.properties`)
- `src/com/keuangan/model/` — Domain models (`Transaksi`, `JenisTransaksi`, `RingkasanKeuangan`)
- `src/com/keuangan/dao/` — Data Access Object (`TransaksiDAO`, `TransaksiDAOImpl`)
- `src/com/keuangan/util/CurrencyFormatter.java` — Rupiah currency formatting & parsing
- `src/com/keuangan/ui/` — Swing UI (`MainFrame`, `DatabaseSettingsDialog`)
- `lib/mysql-connector-j-9.1.0.jar` — MySQL JDBC driver
- `lib/flatlaf-3.5.4.jar` — FlatLaf Look and Feel
- `.vscode/settings.json` — VS Code Referenced Libraries configuration (`lib/**/*.jar`)
- `database.sql` — Manual SQL setup script (optional; the app auto-creates the schema)

## How to Run
1. Make sure your **MySQL** server (XAMPP, Laragon, or MySQL Server) is running on port `3306`.
2. Update `db.properties` if your MySQL username or password differs (default: `root` with an empty password).
3. Compile the project:
   ```cmd
   build.bat
   ```
4. Run the application:
   ```cmd
   run.bat
   ```
