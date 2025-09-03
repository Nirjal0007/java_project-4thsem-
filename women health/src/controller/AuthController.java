package controller;

import db.Db;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthController {

    public void register(String username, String password, String fullName, String profileImagePath) throws Exception {
        String sql = "INSERT INTO users (username, password, full_name, profile_image) VALUES (?, ?, ?, ?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            ps.setString(4, profileImagePath);
            ps.executeUpdate();
        }
    }

    public User login(String username, String password) throws Exception {
        String sql = "SELECT id, username, password, full_name, profile_image FROM users WHERE username=? AND password=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("profile_image")
                );
            }
        }
        return null;
    }
}
