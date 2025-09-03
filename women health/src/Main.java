import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import view.AppFrame;

public class Main {
    public static void main(String[] args) {
        try { FlatLightLaf.setup(); } catch (Exception ignored) {}
        UIManager.put("Component.arc", 14);
        UIManager.put("Button.arc", 18);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 999);

        SwingUtilities.invokeLater(() -> {
            AppFrame frame = new AppFrame();
            frame.setMinimumSize(new java.awt.Dimension(900, 640));
            frame.setVisible(true);
        });
    }
}