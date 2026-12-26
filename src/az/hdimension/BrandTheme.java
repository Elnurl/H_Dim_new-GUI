package az.hdimension;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

final class BrandTheme {
    static final Color CREAM = new Color(0xFB, 0xFA, 0xF5);
    static final Color INK = new Color(0x11, 0x11, 0x11);
    static final Color MUTED = new Color(0x6B, 0x67, 0x60);
    static final Color LINE = new Color(0xD9, 0xD4, 0xC8);
    static final Color DARK_BG = new Color(0x0E, 0x0E, 0x0E);
    static final Color DARK_PANEL = new Color(0x16, 0x16, 0x16);
    static final Color DARK_LINE = new Color(0x2C, 0x2C, 0x2C);
    static final Color DARK_MUTED = new Color(0xA8, 0xA8, 0xA8);
    static final Color WHITE = Color.WHITE;

    private static Font regular;
    private static Font medium;
    private static Font semiBold;
    private static Font bold;

    private BrandTheme() {}

    static void loadFonts() {
        regular = load("/fonts/Inter-Regular.ttf", Font.PLAIN);
        medium = load("/fonts/Inter-Medium.ttf", Font.PLAIN);
        semiBold = load("/fonts/Inter-SemiBold.ttf", Font.PLAIN);
        bold = load("/fonts/Inter-Bold.ttf", Font.BOLD);
    }

    static Font regular(float size) {
        return regular.deriveFont(size);
    }

    static Font medium(float size) {
        return medium.deriveFont(size);
    }

    static Font semiBold(float size) {
        return semiBold.deriveFont(size);
    }

    static Font bold(float size) {
        return bold.deriveFont(size);
    }

    private static Font load(String path, int fallbackStyle) {
        try (InputStream in = BrandTheme.class.getResourceAsStream(path)) {
            if (in == null) {
                return new Font(Font.SANS_SERIF, fallbackStyle, 12);
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (FontFormatException | IOException ex) {
            return new Font(Font.SANS_SERIF, fallbackStyle, 12);
        }
    }
}
