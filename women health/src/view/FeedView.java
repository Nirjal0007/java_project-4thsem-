package view;

import controller.ChatBotController;
import controller.FeedController;
import model.Post;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FeedView extends JPanel {
    private final JPanel postContainer = new JPanel();
    private final JScrollPane scrollPane;

    public FeedView(User user,
                    FeedController feed,
                    ChatBotController bot,
                    Runnable onLogout,
                    Runnable onProfile) {

        setLayout(new BorderLayout(8,8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel hello = new JLabel("Hello, " + (user.fullName != null ? user.fullName : user.username));
        hello.setFont(hello.getFont().deriveFont(Font.BOLD, 16f));
        JButton refreshBtn = new JButton("↻ Refresh");
        JButton newPostBtn = new JButton("＋ New Post");
        JButton logoutBtn = new JButton("⎋ Logout");
        JButton profileBtn = new JButton("👤 Profile");
        for (JButton b : new JButton[]{refreshBtn,newPostBtn,profileBtn,logoutBtn}) {
            b.putClientProperty("JButton.buttonType", "roundRect");
        }
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(refreshBtn);
        right.add(newPostBtn);
        right.add(profileBtn);
        right.add(logoutBtn);
        top.add(hello, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        postContainer.setLayout(new BoxLayout(postContainer, BoxLayout.Y_AXIS));
        postContainer.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        scrollPane = new JScrollPane(postContainer);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        ChatBotView chat = new ChatBotView(bot);
        add(chat, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> load(feed, user));
        newPostBtn.addActionListener(e -> {
            String txt = JOptionPane.showInputDialog(this, "Write your post:");
            if (txt != null && !txt.trim().isEmpty()) {
                boolean ok = feed.addPost(txt);
                if (!ok) JOptionPane.showMessageDialog(this, "Could not add post.");
                load(feed, user);
            }
        });
        logoutBtn.addActionListener(e -> onLogout.run());
        profileBtn.addActionListener(e -> onProfile.run());

        load(feed, user);
    }

    private void load(FeedController feed, User user) {
        postContainer.removeAll();
        List<Post> posts = feed.latest(50);
        for (Post p : posts) {
            postContainer.add(new PostPanel(p, user, feed));
            postContainer.add(Box.createVerticalStrut(12));
        }
        postContainer.revalidate();
        postContainer.repaint();
    }

    public static class PostPanel extends JPanel {
        private final JLabel likeLabel = new JLabel();
        private final JLabel dislikeLabel = new JLabel();

        public PostPanel(Post post, User user, FeedController feed) {
            setLayout(new BorderLayout(8,8));
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(2, 6, 2, 6),
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230,230,230), 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
            ));
            setBackground(Color.white);

            JLabel title = new JLabel("<html><b>" + post.author + "</b> • " + post.createdAt + "</html>");
            title.setBorder(BorderFactory.createEmptyBorder(0,0,6,0));
            add(title, BorderLayout.NORTH);

            JTextArea content = new JTextArea(post.content);
            content.setLineWrap(true);
            content.setWrapStyleWord(true);
            content.setEditable(false);
            content.setOpaque(false);
            content.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            content.setBorder(BorderFactory.createEmptyBorder(0,0,6,0));
            add(content, BorderLayout.CENTER);

            JButton likeBtn = new JButton("👍 Like");
            JButton dislikeBtn = new JButton("👎 Dislike");
            JButton commentBtn = new JButton("💬 Comment");
            likeBtn.putClientProperty("JButton.buttonType", "roundRect");
            dislikeBtn.putClientProperty("JButton.buttonType", "roundRect");
            commentBtn.putClientProperty("JButton.buttonType", "roundRect");

            int[] counts = feed.getReactionCounts(post.id);
            likeLabel.setText(String.valueOf(counts[0]));
            dislikeLabel.setText(String.valueOf(counts[1]));

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            actions.setOpaque(false);
            actions.add(likeBtn); actions.add(likeLabel);
            actions.add(dislikeBtn); actions.add(dislikeLabel);
            actions.add(Box.createHorizontalStrut(10));
            actions.add(commentBtn);
            add(actions, BorderLayout.SOUTH);

            likeBtn.setToolTipText("Like this post");
            dislikeBtn.setToolTipText("Dislike this post");
            commentBtn.setToolTipText("View & add comments");

            likeBtn.addActionListener(e -> {
                int[] c = feed.react(post.id, "like");
                likeLabel.setText(String.valueOf(c[0]));
                dislikeLabel.setText(String.valueOf(c[1]));
            });

            dislikeBtn.addActionListener(e -> {
                int[] c = feed.react(post.id, "dislike");
                likeLabel.setText(String.valueOf(c[0]));
                dislikeLabel.setText(String.valueOf(c[1]));
            });

            commentBtn.addActionListener(e -> {
                Window w = SwingUtilities.getWindowAncestor(this);
                CommentDialog dlg = new CommentDialog(w, post, user, feed);
                dlg.setVisible(true);
            });
        }
    }

    public static class PostRenderer extends JLabel implements ListCellRenderer<Post> {
        @Override
        public Component getListCellRendererComponent(JList<? extends Post> list, Post value,int index,boolean isSelected,boolean cellHasFocus) {
            setText(value.content);
            setFont(new Font("Monospaced", Font.PLAIN, 12));
            setOpaque(true);
            setBackground(isSelected ? Color.LIGHT_GRAY : Color.WHITE);
            return this;
        }
    }
}
