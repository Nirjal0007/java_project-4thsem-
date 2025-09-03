package view;

import controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class RegisterView extends JPanel {

    public interface OnBackToLogin {
        void back();
    }

    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private final JPasswordField confirm  = new JPasswordField(16);
    private final JTextField fullName = new JTextField(16);

    public RegisterView(OnBackToLogin onBack, AuthController auth) {
        setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        gc.gridx=0; gc.gridy=0; gc.gridwidth=2; add(title, gc);
        gc.gridwidth=1;

        gc.gridy=1; gc.gridx=0; add(new JLabel("Username:"), gc);
        gc.gridx=1; add(username, gc);

        gc.gridy=2; gc.gridx=0; add(new JLabel("Password:"), gc);
        gc.gridx=1; add(password, gc);

        gc.gridy=3; gc.gridx=0; add(new JLabel("Confirm Password:"), gc);
        gc.gridx=1; add(confirm, gc);

        gc.gridy=4; gc.gridx=0; add(new JLabel("Full Name:"), gc);
        gc.gridx=1; add(fullName, gc);

        JPanel row = new JPanel();
        JButton createBtn = new JButton("Create");
        JButton backBtn   = new JButton("Back");
        row.add(createBtn); row.add(backBtn);
        gc.gridy=5; gc.gridx=0; gc.gridwidth=2; add(row, gc);

        createBtn.addActionListener(e -> {
            String u = username.getText().trim();
            String p = new String(password.getPassword());
            String c = new String(confirm.getPassword());
            String f = fullName.getText().trim();

            if (u.isEmpty() || p.isEmpty() || c.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields except Full Name are required");
                return;
            }
            if (!p.equals(c)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match");
                return;
            }
            if (p.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters");
                return;
            }
            try {
                auth.register(u, p, f.isEmpty() ? null : f);
                JOptionPane.showMessageDialog(this, "Account created. Please login.");
                onBack.back();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Username may already exist.");
            }
        });

        backBtn.addActionListener(e -> onBack.back());
    }
}
