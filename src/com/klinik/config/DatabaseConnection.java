package com.klinik.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Utility class untuk mengelola konfigurasi dan koneksi ke database MySQL.
 */
public class DatabaseConnection {

    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "db_klinik";
    private static String user = "root";
    private static String password = "";
    private static boolean configLoaded = false;

    private static void loadConfig() {
        if (configLoaded) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
            host = props.getProperty("db.host", host).trim();
            port = props.getProperty("db.port", port).trim();
            dbName = props.getProperty("db.name", dbName).trim();
            user = props.getProperty("db.user", user).trim();
            password = props.getProperty("db.password", password);
        } catch (IOException ignored) {
            // Menggunakan konfigurasi default XAMPP jika db.properties tidak ditemukan
        }
        configLoaded = true;
    }

    public static void reloadConfig() {
        configLoaded = false;
        loadConfig();
    }

    private static String buildUrl(boolean includeDatabase) {
        loadConfig();
        String base = "jdbc:mysql://" + host + ":" + port + (includeDatabase ? "/" + dbName : "/");
        return base + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC (mysql-connector-j) tidak ditemukan di classpath.", e);
        }
        return DriverManager.getConnection(buildUrl(true), user, password);
    }

    /**
     * Memastikan database db_klinik dan seluruh tabel tersedia saat aplikasi dibuka.
     */
    public static void ensureSchemaInitialized() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan.", e);
        }

        try (Connection conn = DriverManager.getConnection(buildUrl(false), user, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS `" + dbName + "` " +
                "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS pasien (" +
                "id_pasien INT AUTO_INCREMENT PRIMARY KEY," +
                "no_rm VARCHAR(20) NOT NULL UNIQUE," +
                "nama VARCHAR(100) NOT NULL," +
                "jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL," +
                "tanggal_lahir DATE NOT NULL," +
                "no_telepon VARCHAR(20)," +
                "alamat TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS dokter (" +
                "id_dokter INT AUTO_INCREMENT PRIMARY KEY," +
                "kode_dokter VARCHAR(20) NOT NULL UNIQUE," +
                "nama VARCHAR(100) NOT NULL," +
                "spesialis VARCHAR(80) NOT NULL," +
                "no_telepon VARCHAR(20)," +
                "jadwal_praktik VARCHAR(100)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS kunjungan (" +
                "id_kunjungan INT AUTO_INCREMENT PRIMARY KEY," +
                "id_pasien INT NOT NULL," +
                "id_dokter INT NOT NULL," +
                "tanggal_kunjungan DATE NOT NULL," +
                "keluhan TEXT NOT NULL," +
                "diagnosa TEXT," +
                "tindakan_obat TEXT," +
                "biaya DECIMAL(12, 2) NOT NULL DEFAULT 0.00," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "CONSTRAINT fk_kunjungan_pasien FOREIGN KEY (id_pasien) REFERENCES pasien(id_pasien) " +
                "ON DELETE CASCADE ON UPDATE CASCADE," +
                "CONSTRAINT fk_kunjungan_dokter FOREIGN KEY (id_dokter) REFERENCES dokter(id_dokter) " +
                "ON DELETE CASCADE ON UPDATE CASCADE)"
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

    public static String getConnectionInfo() {
        loadConfig();
        return user + "@" + host + ":" + port + "/" + dbName;
    }
}
