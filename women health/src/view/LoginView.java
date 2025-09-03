package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginView extends JPanel {

    public interface OnLoginSuccess { void success(User user); }
    public interface OnGoRegister { void goRegister(); }

    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);

    public LoginView(AuthController auth, OnLoginSuccess onSuccess, OnGoRegister onRegister) {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 240)); // Light gray background
        setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50), 2, true)); // Rounded rectangle

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label & Field
        gc.gridx = 0; gc.gridy = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(new Color(50, 50, 50));
        add(userLabel, gc);

        gc.gridx = 1;
        username.setBackground(Color.WHITE);
        username.setForeground(Color.BLACK);
        add(username, gc);

        // Password Label & Field
        gc.gridy = 1; gc.gridx = 0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(new Color(50, 50, 50));
        add(passLabel, gc);

        gc.gridx = 1;
        password.setBackground(Color.WHITE);
        password.setForeground(Color.BLACK);
        add(password, gc);

        // Login Button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(70, 130, 180)); // Steel Blue
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        gc.gridy = 2; gc.gridx = 0; gc.gridwidth = 2;
        add(loginBtn, gc);

        // Register Button
        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        gc.gridy = 3; gc.gridx = 0; gc.gridwidth = 2;
        add(registerBtn, gc);

        // Button actions
        loginBtn.addActionListener(e -> {
            String u = username.getText().trim();
            String p = new String(password.getPassword());
            try {
                User loggedIn = auth.login(u, p);
                if (loggedIn != null) {
                    onSuccess.success(loggedIn);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error during login");
            }
        });

        registerBtn.addActionListener(e -> onRegister.goRegister());
    }
}
