package model;

public class User {
    public int id;
    public String username;
    public String password; // demo only; replace with hash later
    public String fullName;

    public User(int id, String username, String password, String fullName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }
}
