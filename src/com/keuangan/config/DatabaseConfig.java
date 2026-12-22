package com.keuangan.config;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {
    private static final String PROPERTIES_FILE = "db.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String database = "db_keuangan";
    private static String username = "root";
    private static String password = "";

    static {
        loadProperties();
    }

    public static void loadProperties() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(PROPERTIES_FILE)) {
            props.load(fis);
            host = props.getProperty("db.host", "localhost").trim();
            port = props.getProperty("db.port", "3306").trim();
            database = props.getProperty("db.name", "db_keuangan").trim();
            username = props.getProperty("db.username", "root").trim();
            password = props.getProperty("db.password", "");
        } catch (IOException ignored) {
            // Gunakan konfigurasi default jika db.properties belum ada
        }
    }

    public static void saveProperties(String newHost, String newPort, String newDatabase, String newUsername, String newPassword) throws IOException {
        host = newHost.trim();
        port = newPort.trim();
        database = newDatabase.trim();
        username = newUsername.trim();
        password = newPassword;

        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", database);
        props.setProperty("db.username", username);
        props.setProperty("db.password", password);

        try (FileOutputStream fos = new FileOutputStream(PROPERTIES_FILE)) {
            props.store(fos, "Konfigurasi Database MySQL - Aplikasi Pencatatan Keuangan");
        }
    }

    private static String getServerUrl() {
        return String.format(
            "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta",
            host, port
        );
    }

    private static String getDatabaseUrl() {
        return String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta",
            host, port, database
        );
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Pastikan mysql-connector-j ada di classpath.", e);
        }
        return DriverManager.getConnection(getDatabaseUrl(), username, password);
    }

    public static void initializeDatabase() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Pastikan mysql-connector-j ada di classpath.", e);
        }

        try (Connection conn = DriverManager.getConnection(getServerUrl(), username, password);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS `" + database + "` " +
                "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );

            stmt.executeUpdate("USE `" + database + "`");

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transaksi (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "tanggal DATE NOT NULL, " +
                "jenis ENUM('Pemasukan', 'Pengeluaran') NOT NULL, " +
                "kategori VARCHAR(50) NOT NULL, " +
                "keterangan VARCHAR(255) DEFAULT '', " +
                "nominal DECIMAL(15, 2) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDatabase() { return database; }
    public static String getUsername() { return username; }
    public static String getPassword() { return password; }
}
