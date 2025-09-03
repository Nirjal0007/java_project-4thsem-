package view;

import controller.AuthController;
import javax.swing.*;
import java.awt.*;

public class RegisterView extends JPanel {

    public interface OnBackToLogin { void back(); }
    public interface OnProfileImageSelected { void imageSelected(String path); }

    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private final JPasswordField confirm  = new JPasswordField(16);
    private final JTextField fullName = new JTextField(16);

    public RegisterView(OnBackToLogin onBack, AuthController auth, OnProfileImageSelected onImageSelected) {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 240)); // Light gray background
        setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50), 2, true)); // Rounded rectangle

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10,10,10,10);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(new Color(50, 50, 50));
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        add(title, gc);
        gc.gridwidth = 1;

        // Username
        gc.gridy = 1; gc.gridx = 0; add(new JLabel("Username:"), gc);
        gc.gridx = 1; 
        username.setBackground(Color.WHITE);
        username.setForeground(Color.BLACK);
        add(username, gc);

        // Password
        gc.gridy = 2; gc.gridx = 0; add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        password.setBackground(Color.WHITE);
        password.setForeground(Color.BLACK);
        add(password, gc);

        // Confirm Password
        gc.gridy = 3; gc.gridx = 0; add(new JLabel("Confirm Password:"), gc);
        gc.gridx = 1;
        confirm.setBackground(Color.WHITE);
        confirm.setForeground(Color.BLACK);
        add(confirm, gc);

        // Full Name
        gc.gridy = 4; gc.gridx = 0; add(new JLabel("Full Name:"), gc);
        gc.gridx = 1;
        fullName.setBackground(Color.WHITE);
        fullName.setForeground(Color.BLACK);
        add(fullName, gc);

        // Upload button
        JButton uploadBtn = new JButton("Upload Profile Image");
        uploadBtn.setBackground(new Color(70, 130, 180));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.setFocusPainted(false);
        gc.gridy = 5; gc.gridx = 0; gc.gridwidth = 2;
        add(uploadBtn, gc);

        final String[] profileImagePath = {null};
        uploadBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                profileImagePath[0] = chooser.getSelectedFile().getAbsolutePath();
                if (onImageSelected != null) {
                    onImageSelected.imageSelected(profileImagePath[0]); // immediately notify ProfileView
                }
            }
        });

        // Row for Create & Back buttons
        JPanel row = new JPanel();
        row.setBackground(new Color(240, 240, 240)); // match panel bg
        JButton createBtn = new JButton("Create");
        createBtn.setBackground(new Color(70, 130, 180));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);

        JButton backBtn = new JButton("Back");
        backBtn.setBackground(new Color(100, 149, 237));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);

        row.add(createBtn); 
        row.add(backBtn);
        gc.gridy = 6; gc.gridx = 0; gc.gridwidth = 2;
        add(row, gc);

        // Button actions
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
                auth.register(u, p, f.isEmpty() ? null : f, profileImagePath[0]);
                JOptionPane.showMessageDialog(this, "Account created. Please login.");
                onBack.back();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Username may already exist.");
            }
        });

        backBtn.addActionListener(e -> onBack.back());
    }
}
