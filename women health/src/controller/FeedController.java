package controller;

import dao.PostDao;
import db.Db;
import model.Post;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class FeedController {
    private final PostDao postDao;
    private User currentUser;

    public FeedController(PostDao postDao) {
        this.postDao = postDao;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public List<Post> latest(int limit) {
        return postDao.fetchLatest(limit);
    }

    public boolean addPost(String content) {
        if (currentUser == null || content == null || content.trim().isEmpty()) return false;
        try {
            postDao.createPost(currentUser.id, content.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean deletePost(int postId) {
        try {
            Post post = postDao.getPostById(postId);
            if (post == null || post.userId != (currentUser != null ? currentUser.id : -1)) return false;
            postDao.deletePost(postId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Post> postsByUser(int userId) {
        return postDao.fetchByUser(userId);
    }

    public int[] react(int postId, String reaction) {
        if (currentUser == null) return new int[]{0,0};
        postDao.setReaction(currentUser.id, postId, reaction);
        return postDao.getReactionCounts(postId);
    }

    public int[] getReactionCounts(int postId) {
        return postDao.getReactionCounts(postId);
    }



    public java.util.List<String> getComments(int postId) {
        return postDao.getComments(postId);
    }

    public java.util.List<model.Comment> getCommentsDetailed(int postId) {
    return postDao.getCommentsDetailed(postId);
    }

    public void addCommentDetailed(int postId, String text) {
        if (currentUser == null || text == null || text.trim().isEmpty()) return;
        postDao.addComment(currentUser.id, postId, text.trim());
    }

    public boolean updatePost(int postId, String newContent) {
    String sql = "UPDATE posts SET content=? WHERE id=?";
    try (Connection c = Db.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, newContent);
        ps.setInt(2, postId);
        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

}
