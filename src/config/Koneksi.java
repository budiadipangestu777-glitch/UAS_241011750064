package config;

import java.sql.*;

public class Koneksi {
    // Nilai bawaan untuk XAMPP lokal. Dapat diganti melalui VM Options.
    public static Connection buka() throws SQLException {
        String url = "jdbc:mysql://" + System.getProperty("db.host", "localhost")
                + ":" + System.getProperty("db.port", "3306") + "/"
                + System.getProperty("db.name", "UAS_241011750064")
                + "?connectTimeout=4000&serverTimezone=Asia/Jakarta";
        try {
            return DriverManager.getConnection(url, System.getProperty("db.user", "root"),
                    System.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Koneksi database gagal. Periksa MySQL dan konfigurasi Koneksi.", e);
        }
    }
}
