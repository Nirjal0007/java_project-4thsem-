package model;

public class Post {
    public int id;
    public int userId;
    public String content;
    public String author;
    public String createdAt;

    public Post(int id, int userId, String content, String author, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.content = content;
        this.author = author;
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return author + " • " + createdAt + "\n" + content;
    }
}
