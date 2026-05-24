package app.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Kelas untuk mengelola koneksi ke database MySQL. Menggunakan konfigurasi default XAMPP (root, tanpa password).
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/daily_tracker_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Mendapatkan koneksi ke database MySQL. @return objek Connection @throws SQLException jika koneksi gagal
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
