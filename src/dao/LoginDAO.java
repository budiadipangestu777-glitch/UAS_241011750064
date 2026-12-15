package dao;

import config.Koneksi;
import java.sql.*;

public class LoginDAO {
    public boolean login(String username, String password) throws SQLException {
        String sql = "SELECT 1 FROM tb_login WHERE username=? AND password=SHA2(?,256)";
        try (Connection c = Koneksi.buka(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            p.setString(2, password);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }
}
