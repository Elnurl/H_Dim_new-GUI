package az.hdimension;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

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
        ConsoleUi.installLookAndFeel();
        FleetConsoleFrame frame = new FleetConsoleFrame();
        frame.setVisible(true);
    }
}
