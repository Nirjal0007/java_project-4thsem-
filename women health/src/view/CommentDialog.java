package view;

import controller.FeedController;
import model.Comment;
import model.Post;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CommentDialog extends JDialog {
    private final FeedController feed;
    private final Post post;
    private final User user;

    private final DefaultListModel<Comment> model = new DefaultListModel<>();
    private final JList<Comment> list = new JList<>(model);
    private final JTextArea input = new JTextArea(3, 50);

    public CommentDialog(Window owner, Post post, User user, FeedController feed) {
        super(owner, "Comments", ModalityType.APPLICATION_MODAL);
        this.feed = feed;
        this.post = post;
        this.user = user;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8,8));

        JLabel header = new JLabel("<html><b>" + post.author + "</b> • " + post.createdAt + "</html>");
        header.setBorder(BorderFactory.createEmptyBorder(10,12,4,12));
        add(header, BorderLayout.NORTH);

        list.setCellRenderer(new CommentRenderer());
        JScrollPane centerScroll = new JScrollPane(list);
        centerScroll.setBorder(BorderFactory.createEmptyBorder());
        add(centerScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6,6));
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        bottom.add(new JScrollPane(input), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton addBtn = new JButton("Add Comment");
        JButton closeBtn = new JButton("Close");
        controls.add(addBtn);
        controls.add(closeBtn);
        bottom.add(controls, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            String txt = input.getText();
            if (txt != null && !txt.trim().isEmpty()) {
                feed.addCommentDetailed(post.id, txt.trim());
                input.setText("");
                reload();
            }
        });
        closeBtn.addActionListener(e -> dispose());

        reload();
    }

    private void reload() {
        model.clear();
        List<Comment> comments = feed.getCommentsDetailed(post.id);
        for (Comment c : comments) model.addElement(c);
    }

    static class CommentRenderer extends JPanel implements ListCellRenderer<Comment> {
        private final JLabel meta = new JLabel();
        private final JTextArea body = new JTextArea();
        CommentRenderer() {
            setLayout(new BorderLayout(4,4));
            JPanel card = new JPanel(new BorderLayout(4,4));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230,230,230), 1, true),
                BorderFactory.createEmptyBorder(8,10,8,10)
            ));
            card.setBackground(Color.white);
            meta.setFont(new Font("Segoe UI", Font.BOLD, 12));
            body.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            body.setLineWrap(true);
            body.setWrapStyleWord(true);
            body.setEditable(false);
            body.setOpaque(false);
            card.add(meta, BorderLayout.NORTH);
            card.add(body, BorderLayout.CENTER);
            add(card, BorderLayout.CENTER);
            setOpaque(false);
        }
        @Override
        public Component getListCellRendererComponent(JList<? extends Comment> list, Comment c, int index, boolean isSelected, boolean cellHasFocus) {
            meta.setText(c.author + " • " + c.createdAt);
            body.setText(c.text);
            return this;
        }
    }
}
