package view;

import controller.FeedController;
import model.Post;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProfileView extends JPanel {
    private final DefaultListModel<Post> listModel = new DefaultListModel<>();
    private final JList<Post> list = new JList<>(listModel);
    private final User user;

    public ProfileView(User user, FeedController feed, Runnable onBack) {
        this.user = user;

        setLayout(new BorderLayout(8,8));

        // top bar
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("My Profile — " + (user.fullName != null ? user.fullName : user.username));
        JButton backBtn = new JButton("Back to Feed");
        top.add(title, BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // list of my posts (reuse the FeedView renderer)
        list.setFont(new Font("Monospaced", Font.PLAIN, 12));
        list.setCellRenderer(new FeedView.PostRenderer());
        add(new JScrollPane(list), BorderLayout.CENTER);

        // bottom actions
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteBtn = new JButton("Delete Selected Post");
        bottom.add(deleteBtn);
        add(bottom, BorderLayout.SOUTH);

        // actions
        backBtn.addActionListener(e -> onBack.run());
        deleteBtn.addActionListener(e -> {
            Post selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a post to delete.");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                    "Delete this post?\n\n" + selected.content,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                boolean deleted = feed.deletePost(selected.id);
                if (!deleted) {
                    JOptionPane.showMessageDialog(this, "Could not delete (only your own posts can be deleted).");
                }
                load(feed);
            }
        });

        // initial load
        load(feed);
    }

    private void load(FeedController feed) {
        listModel.clear();
        List<Post> mine = feed.postsByUser(user.id);
        for (Post p : mine) listModel.addElement(p);
    }
}
