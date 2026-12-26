package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

public final class HDimensionApp {
    private HDimensionApp() {}

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(HDimensionApp::showWindow);
    }

    private static void showWindow() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the default look if the cross-platform theme is unavailable.
        }

        BrandTheme.loadFonts();

        BrandPanel brandPanel = new BrandPanel();
        ModeButton modeButton = new ModeButton();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toolbar.setOpaque(true);
        toolbar.setBackground(BrandTheme.CREAM);
        toolbar.setBorder(BorderFactory.createEmptyBorder(16, 24, 0, 24));
        toolbar.add(modeButton);

        JFrame frame = new JFrame("H DIMENSION");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(720, 560));
        frame.setLayout(new BorderLayout());
        frame.add(toolbar, BorderLayout.NORTH);
        frame.add(brandPanel, BorderLayout.CENTER);
        frame.getContentPane().setBackground(BrandTheme.CREAM);

        Runnable toggle = () -> {
            boolean dark = !brandPanel.isDarkMode();
            brandPanel.setDarkMode(dark);
            modeButton.setDarkMode(dark);
            toolbar.setBackground(dark ? BrandTheme.DARK_BG : BrandTheme.CREAM);
            frame.getContentPane().setBackground(dark ? BrandTheme.DARK_BG : BrandTheme.CREAM);
        };
        modeButton.addActionListener(e -> toggle.run());
        frame.getRootPane().registerKeyboardAction(
                e -> toggle.run(),
                KeyStroke.getKeyStroke(KeyEvent.VK_D, KeyEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        try {
            var iconUrl = HDimensionApp.class.getResource("/icon.png");
            if (iconUrl != null) {
                Image icon = ImageIO.read(iconUrl);
                if (icon != null) {
                    frame.setIconImage(icon);
                }
            }
        } catch (IOException ignored) {
            // The window still opens if the icon cannot be loaded.
        }

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
