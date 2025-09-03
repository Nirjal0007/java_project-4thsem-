package view;

import controller.AuthController;
import java.awt.*;
import javax.swing.*;
import model.User;

public class LoginView extends JPanel {

    public interface OnLogin {
        void loggedIn(User user);
    }
    public interface OnGoRegister {
        void goRegister();
    }

    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);

    public LoginView(OnLogin onLogin, OnGoRegister onGoRegister, AuthController auth) {
        setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Login", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        gc.gridx=0; gc.gridy=0; gc.gridwidth=2; add(title, gc);
        gc.gridwidth=1;

        gc.gridy=1; gc.gridx=0; add(new JLabel("Username:"), gc);
        gc.gridx=1; add(username, gc);

        gc.gridy=2; gc.gridx=0; add(new JLabel("Password:"), gc);
        gc.gridx=1; add(password, gc);

        JPanel row = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        row.add(loginBtn); row.add(registerBtn);
        gc.gridy=3; gc.gridx=0; gc.gridwidth=2; add(row, gc);

        // actions
        loginBtn.addActionListener(e -> {
            String u = username.getText().trim();
            String p = new String(password.getPassword());
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password");
                return;
            }
            User user = auth.login(u, p);
            if (user != null) onLogin.loggedIn(user);
            else JOptionPane.showMessageDialog(this, "Invalid credentials");
        });

        registerBtn.addActionListener(e -> onGoRegister.goRegister());
    }
}
