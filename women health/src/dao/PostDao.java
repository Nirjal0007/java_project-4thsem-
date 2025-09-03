package dao;

import db.Db;
import model.Post;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostDao {

    public void createPost(int userId, String content) throws SQLException {
        String sql = "INSERT INTO posts(user_id, content) VALUES(?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, content);
            ps.executeUpdate();
        }
    }

    public List<Post> fetchLatest(int limit) {
        List<Post> out = new ArrayList<>();
        String sql =
            "SELECT p.id, p.user_id, p.content, p.created_at, " +
            "COALESCE(u.full_name, u.username) AS author " +
            "FROM posts p JOIN users u ON u.id = p.user_id " +
            "ORDER BY p.created_at DESC LIMIT ?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(new Post(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("content"),
                    rs.getString("author"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return out;
    }

    public Post getPostById(int postId) {
        String sql =
            "SELECT p.id, p.user_id, p.content, p.created_at, " +
            "COALESCE(u.full_name, u.username) AS author " +
            "FROM posts p JOIN users u ON u.id=p.user_id WHERE p.id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Post(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("content"),
                    rs.getString("author"),
                    rs.getString("created_at")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void deletePost(int postId) throws SQLException {
        String sql = "DELETE FROM posts WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }

    public List<Post> fetchByUser(int userId) {
        List<Post> out = new ArrayList<>();
        String sql =
            "SELECT p.id, p.user_id, p.content, p.created_at, " +
            "COALESCE(u.full_name, u.username) AS author " +
            "FROM posts p JOIN users u ON u.id=p.user_id " +
            "WHERE p.user_id=? ORDER BY p.created_at DESC";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(new Post(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("content"),
                    rs.getString("author"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return out;
    }

    public void updateLikes(int postId, int likes) {
        String sql = "UPDATE posts SET likes=? WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, likes);
            ps.setInt(2, postId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateDislikes(int postId, int dislikes) {
        String sql = "UPDATE posts SET dislikes=? WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, dislikes);
            ps.setInt(2, postId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void addCommentLegacy(int postId, String comment, String username) {
        String sql = "INSERT INTO comments(post_id, username, comment) VALUES(?,?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setString(2, username);
            ps.setString(3, comment);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void setReaction(int userId, int postId, String reaction) {
        String sql = "INSERT INTO post_reactions(post_id, user_id, reaction) VALUES(?,?,?) " +
                     "ON DUPLICATE KEY UPDATE reaction=VALUES(reaction)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.setString(3, reaction);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int[] getReactionCounts(int postId) {
        String sql =
            "SELECT " +
            "SUM(reaction='like')    AS likes, " +
            "SUM(reaction='dislike') AS dislikes " +
            "FROM post_reactions WHERE post_id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new int[]{ rs.getInt("likes"), rs.getInt("dislikes") };
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new int[]{0,0};
    }

    public void addComment(int userId, int postId, String text) {
        String sql = "INSERT INTO post_comments(post_id, user_id, text) VALUES(?,?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.setInt(2, userId);
            ps.setString(3, text);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> getComments(int postId) {
        List<String> out = new ArrayList<>();
        String sql =
            "SELECT COALESCE(u.full_name, u.username) AS who, c.text " +
            "FROM post_comments c JOIN users u ON u.id=c.user_id " +
            "WHERE c.post_id=? ORDER BY c.created_at ASC";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                out.add(rs.getString("who") + ": " + rs.getString("text"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return out;
    }

    public java.util.List<model.Comment> getCommentsDetailed(int postId) {
    java.util.List<model.Comment> out = new java.util.ArrayList<>();
    String sql =
        "SELECT c.id, c.post_id, c.user_id, COALESCE(u.full_name, u.username) AS author, " +
        "c.text, DATE_FORMAT(c.created_at, '%Y-%m-%d %H:%i:%s') AS ts " +
        "FROM post_comments c JOIN users u ON u.id = c.user_id " +
        "WHERE c.post_id = ? ORDER BY c.created_at ASC";
    try (java.sql.Connection c = db.Db.getConnection();
         java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, postId);
        java.sql.ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            out.add(new model.Comment(
                rs.getInt("id"),
                rs.getInt("post_id"),
                rs.getInt("user_id"),
                rs.getString("author"),
                rs.getString("text"),
                rs.getString("ts")
            ));
        }
    } catch (java.sql.SQLException e) { e.printStackTrace(); }
    return out;
}
}
