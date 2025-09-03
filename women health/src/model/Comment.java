package model;

public class Comment {
    public int id;
    public int postId;
    public int userId;
    public String author;     // COALESCE(full_name, username)
    public String text;
    public String createdAt;  // e.g., "2025-09-01 14:22:39"

    public Comment(int id, int postId, int userId, String author, String text, String createdAt) {
        this.id = id;
        this.postId = postId;
        this.userId = userId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return author + " • " + createdAt + "\n" + text;
    }
}
