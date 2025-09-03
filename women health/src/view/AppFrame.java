package view;

import controller.AuthController;
import controller.ChatBotController;
import controller.FeedController;
import dao.PostDao;
import dao.UserDao;
import db.Db;
import model.User;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();

    private final AuthController authController = new AuthController(userDao);
    private final FeedController feedController = new FeedController(postDao);
    private final ChatBotController chatBotController = new ChatBotController();

    private User loggedInUser;  // <-- keep track of logged-in user

    public AppFrame() {
        super("Women’s Health — MVC");
        Db.init();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(840, 600);
        setLocationRelativeTo(null);

        LoginView loginView = new LoginView(
            (User user) -> {
                this.loggedInUser = user;
                feedController.setCurrentUser(user);
                FeedView feedView = new FeedView(
                    user,
                    feedController,
                    chatBotController,
                    this::goLogin,
                    this::goProfile   // <-- add navigation to profile
                );
                root.add(feedView, "FEED");
                showCard("FEED");
            },
            this::goRegister,
            authController
        );

        RegisterView registerView = new RegisterView(
            this::goLogin,
            authController
        );

        root.add(loginView, "LOGIN");
        root.add(registerView, "REGISTER");
        setContentPane(root);
        showCard("LOGIN");
    }

    private void showCard(String name) {
        cards.show(root, name);
    }

    private void goLogin() {
        loggedInUser = null;
        showCard("LOGIN");
    }

    private void goRegister() {
        showCard("REGISTER");
    }

    private void goProfile() {
        if (loggedInUser == null) return;
        ProfileView profileView = new ProfileView(
            loggedInUser,
            feedController,
            this::goBackToFeed
        );
        root.add(profileView, "PROFILE");
        showCard("PROFILE");
    }

    private void goBackToFeed() {
        showCard("FEED");
    }
}
