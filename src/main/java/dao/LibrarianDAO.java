package dao;

import model.Librarian;
import database.DatabaseConfig;

import java.sql.*;

public class LibrarianDAO {

    public void register(Librarian librarian) throws SQLException {
        String sql = "INSERT INTO librarians (username, password, full_name, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, librarian.getUsername());
            stmt.setString(2, librarian.getPassword());
            stmt.setString(3, librarian.getFullName());
            stmt.setString(4, librarian.getEmail());
            stmt.executeUpdate();
        }
    }

    public Librarian findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM librarians WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM librarians WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM librarians WHERE email = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Librarian findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM librarians WHERE email = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    private Librarian mapResultSet(ResultSet rs) throws SQLException {
        Librarian l = new Librarian();
        l.setLibrarianId(rs.getInt("librarian_id"));
        l.setUsername(rs.getString("username"));
        l.setPassword(rs.getString("password"));
        l.setFullName(rs.getString("full_name"));
        l.setEmail(rs.getString("email"));
        l.setCreatedAt(rs.getTimestamp("created_at"));
        return l;
    }
}
