package view;

import controller.ChatBotController;

import javax.swing.*;
import java.awt.*;

public class ChatBotView extends JPanel {
    private final JTextArea chat = new JTextArea(5, 60);
    private final JTextField input = new JTextField(40);
    private final JButton send = new JButton("Send");

    public ChatBotView(ChatBotController bot) {
        setLayout(new BorderLayout(4, 4));
        chat.setEditable(false);
        add(new JLabel("Chatbot"), BorderLayout.NORTH);
        add(new JScrollPane(chat), BorderLayout.CENTER);

        JPanel row = new JPanel();
        row.add(input);
        row.add(send);
        add(row, BorderLayout.SOUTH);

        send.addActionListener(e -> {
            String q = input.getText();
            if (q == null || q.trim().isEmpty())
                return;
            chat.append("You: " + q + "\n");
            String ans = bot.reply(q);
            chat.append("Bot: " + ans + "\n\n");
            input.setText("");
        });
    }
}
