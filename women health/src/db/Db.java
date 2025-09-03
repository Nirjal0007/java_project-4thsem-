package db;

import java.sql.*;

public class Db {
    private static final String URL = "jdbc:mysql://localhost:3306/women_health?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        String users = ""
            + "CREATE TABLE IF NOT EXISTS users ("
            + "  id INT PRIMARY KEY AUTO_INCREMENT,"
            + "  username VARCHAR(50) UNIQUE NOT NULL,"
            + "  password VARCHAR(255) NOT NULL,"
            + "  full_name VARCHAR(100),"
            + "  profile_image VARCHAR(255)"  // new column for profile image
            + ")";

        String posts = ""
            + "CREATE TABLE IF NOT EXISTS posts ("
            + "  id INT PRIMARY KEY AUTO_INCREMENT,"
            + "  user_id INT NOT NULL,"
            + "  content TEXT NOT NULL,"
            + "  likes INT DEFAULT 0,"
            + "  dislikes INT DEFAULT 0,"
            + "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
            + ")";

        String postReactions = ""
            + "CREATE TABLE IF NOT EXISTS post_reactions ("
            + "  post_id INT NOT NULL,"
            + "  user_id INT NOT NULL,"
            + "  reaction ENUM('like','dislike') NOT NULL,"
            + "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "  PRIMARY KEY (post_id, user_id),"
            + "  FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,"
            + "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
            + ")";

        String postComments = ""
            + "CREATE TABLE IF NOT EXISTS post_comments ("
            + "  id INT PRIMARY KEY AUTO_INCREMENT,"
            + "  post_id INT NOT NULL,"
            + "  user_id INT NOT NULL,"
            + "  text TEXT NOT NULL,"
            + "  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "  FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,"
            + "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE"
            + ")";

        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute(users);
            st.execute(posts);
            st.execute(postReactions);
            st.execute(postComments);
            System.out.println("DB init OK");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Connected to MySQL");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        init();
    }
}
