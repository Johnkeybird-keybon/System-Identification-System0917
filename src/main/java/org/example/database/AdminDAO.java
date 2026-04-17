package org.example.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

public class AdminDAO {

    public static void createAdminTable() {
        String sql = "CREATE TABLE IF NOT EXISTS admin (" +
                "email TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL)";
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            String insert = "INSERT OR IGNORE INTO admin (email, password) VALUES ('UCCadmin@gmail.com', 'admin123')";
            stmt.execute(insert);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean validateAdmin(String email, String password) {
        String sql = "SELECT 1 FROM admin WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email == null ? null : email.trim());
            pstmt.setString(2, password == null ? null : password.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
