package model;

public class User {
    public int id;
    public String username;
    public String password;
    public String fullName;
    public String profileImagePath;

    public User(int id, String username, String password, String fullName, String profileImagePath) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.profileImagePath = profileImagePath;
    }
}
