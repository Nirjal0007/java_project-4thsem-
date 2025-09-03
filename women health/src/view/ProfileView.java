package view;

import controller.FeedController;
import model.Post;
import model.User;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class ProfileView extends JPanel {
    private final JPanel postContainer = new JPanel();
    private final User user;
    private final JLabel profilePicLabel = new JLabel();

    public ProfileView(User user, FeedController feed, Runnable onBack) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(245, 245, 245)); // light gray background

        // Top panel
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(245, 245, 245));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(top, BorderLayout.NORTH);

        // Left panel with profile image and name
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        left.setOpaque(false);

        loadProfileImage(user.profileImagePath); // Load image here
        left.add(profilePicLabel);

        JLabel title = new JLabel(user.fullName != null ? user.fullName : user.username);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        left.add(title);
        top.add(left, BorderLayout.WEST);

        // Back button (small, aligned top-right)
        JButton backBtn = new JButton("Back to Feed");
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backBtn.setBackground(new Color(70, 130, 180));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setPreferredSize(new Dimension(120, 28));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(backBtn);
        top.add(rightPanel, BorderLayout.EAST);

        backBtn.addActionListener(e -> onBack.run());

        // Post container
        postContainer.setLayout(new BoxLayout(postContainer, BoxLayout.Y_AXIS));
        postContainer.setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(postContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadPosts(feed);
    }

    // Load profile image with circular mask and high-quality scaling
    private void loadProfileImage(String path) {
        int size = 80; // circle diameter

        if (path == null || path.isEmpty() || !new File(path).exists()) {
            profilePicLabel.setIcon(null);
            profilePicLabel.setText("No Image");
            profilePicLabel.setHorizontalAlignment(SwingConstants.CENTER);
            profilePicLabel.setPreferredSize(new Dimension(size, size));
            profilePicLabel.setOpaque(true);
            profilePicLabel.setBackground(Color.LIGHT_GRAY);
            profilePicLabel.setForeground(Color.WHITE);
            return;
        }

        try {
            BufferedImage original = ImageIO.read(new File(path));

            // create a square image for proper scaling
            BufferedImage square = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = square.createGraphics();

            // High-quality rendering hints
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Circular clip
            g2d.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
            g2d.drawImage(original, 0, 0, size, size, null);
            g2d.dispose();

            profilePicLabel.setIcon(new ImageIcon(square));
            profilePicLabel.setText("");
            profilePicLabel.setOpaque(false);
            profilePicLabel.setPreferredSize(new Dimension(size, size));

        } catch (Exception e) {
            e.printStackTrace();
            profilePicLabel.setIcon(null);
            profilePicLabel.setText("Error");
            profilePicLabel.setOpaque(true);
            profilePicLabel.setBackground(Color.RED);
            profilePicLabel.setForeground(Color.WHITE);
        }

        profilePicLabel.revalidate();
        profilePicLabel.repaint();
    }

    private void loadPosts(FeedController feed) {
        postContainer.removeAll();
        List<Post> mine = feed.postsByUser(user.id);

        for (Post p : mine) {
            JPanel panel = new JPanel(new BorderLayout(8,8));
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200,200,220), 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            panel.setBackground(Color.WHITE);

            JLabel content = new JLabel("<html>" + p.content + "<br><i>" + p.createdAt + "</i></html>");
            panel.add(content, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            buttons.setOpaque(false);

            JButton editBtn = new JButton("Edit");
            JButton deleteBtn = new JButton("Delete");

            for (JButton b : new JButton[]{editBtn, deleteBtn}) {
                b.setBackground(new Color(70, 130, 180));
                b.setForeground(Color.WHITE);
                b.setFocusPainted(false);
            }

            buttons.add(editBtn);
            buttons.add(deleteBtn);
            panel.add(buttons, BorderLayout.SOUTH);

            editBtn.addActionListener(e -> {
                String newContent = JOptionPane.showInputDialog(this, "Edit your post:", p.content);
                if (newContent != null && !newContent.trim().isEmpty()) {
                    boolean updated = feed.updatePost(p.id, newContent.trim());
                    if (!updated) JOptionPane.showMessageDialog(this, "Could not update post.");
                    loadPosts(feed);
                }
            });

            deleteBtn.addActionListener(e -> {
                int ok = JOptionPane.showConfirmDialog(this,
                        "Delete this post?\n\n" + p.content,
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    boolean deleted = feed.deletePost(p.id);
                    if (!deleted) JOptionPane.showMessageDialog(this, "Could not delete post.");
                    loadPosts(feed);
                }
            });

            postContainer.add(panel);
            postContainer.add(Box.createVerticalStrut(12));
        }

        postContainer.revalidate();
        postContainer.repaint();
    }
}
