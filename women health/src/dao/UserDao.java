package dao;

import db.Db;
import model.User;
import java.sql.*;

public class UserDao {

    public User findByUsername(String username) {
        String sql = "SELECT id, username, password, full_name FROM users WHERE username = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password"), rs.getString("full_name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public User create(String username, String password, String fullName) throws SQLException {
        String sql = "INSERT INTO users(username, password, full_name) VALUES(?,?,?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return new User(keys.getInt(1), username, password, fullName);
            }
        }
        throw new SQLException("User creation failed");
    }

    public User login(String username, String password) {
        String sql = "SELECT id, username, password, full_name FROM users WHERE username = ? AND password = ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password"), rs.getString("full_name"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
