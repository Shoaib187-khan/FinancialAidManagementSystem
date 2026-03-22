package com.university.aid.dao;

import com.university.aid.util.DatabaseManager;
import java.sql.*;

public class AdminDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    /**
     * Returns admin username if credentials match, null otherwise.
     */
    public String login(String username, String password) {
        String sql = "SELECT full_name FROM Admins WHERE username = ? AND password = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getString("full_name");
            }
        } catch (SQLException e) {
            System.err.println("Admin login error: " + e.getMessage());
        }
        return null;
    }
}