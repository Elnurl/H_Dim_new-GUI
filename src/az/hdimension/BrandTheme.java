package az.hdimension;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

public final class BrandTheme {
    static final Color CREAM = new Color(0xFB, 0xFA, 0xF5);
    static final Color INK = new Color(0x11, 0x11, 0x11);
    static final Color MUTED = new Color(0x6B, 0x67, 0x60);
    static final Color LINE = new Color(0xD9, 0xD4, 0xC8);
    static final Color DARK_BG = new Color(0x0E, 0x0E, 0x0E);
    static final Color DARK_PANEL = new Color(0x16, 0x16, 0x16);
    static final Color DARK_LINE = new Color(0x2C, 0x2C, 0x2C);
    static final Color DARK_MUTED = new Color(0xA8, 0xA8, 0xA8);
    static final Color WHITE = Color.WHITE;

    public static final Color BG = new Color(0xF4, 0xF6, 0xF8);
    public static final Color CARD = new Color(0xFF, 0xFF, 0xFF);
    public static final Color CARD_ALT = new Color(0xF7, 0xF8, 0xFA);
    public static final Color BORDER = new Color(0xD5, 0xDB, 0xE3);
    public static final Color FG = new Color(0x1A, 0x1F, 0x26);
    public static final Color FG_MUTED = new Color(0x5C, 0x67, 0x70);
    public static final Color PRIMARY = new Color(0xE8, 0x77, 0x22);
    public static final Color PRIMARY_FG = new Color(0xFF, 0xFF, 0xFF);
    public static final Color SECONDARY = new Color(0xEE, 0xF1, 0xF4);
    public static final Color OK = new Color(0x1F, 0x8A, 0x4C);
    public static final Color WARNING = new Color(0xB5, 0x7E, 0x12);
    public static final Color CRITICAL = new Color(0xC4, 0x3C, 0x32);
    public static final Color AI = new Color(0x2F, 0x6F, 0x8F);
    public static final Color SELECTION = new Color(0xE8, 0x77, 0x22, 36);
    public static final Color INPUT = new Color(0xFF, 0xFF, 0xFF);
    public static final Color HOVER = new Color(0xE4, 0xE9, 0xEF);
    public static final Color CONSOLE = new Color(0xF7, 0xF8, 0xFA);

    private static Font regular;
    private static Font medium;
    private static Font semiBold;
    private static Font bold;

    private BrandTheme() {}

    public static void loadFonts() {
        regular = load("/fonts/Inter-Regular.ttf", Font.PLAIN);
        medium = load("/fonts/Inter-Medium.ttf", Font.PLAIN);
        semiBold = load("/fonts/Inter-SemiBold.ttf", Font.PLAIN);
        bold = load("/fonts/Inter-Bold.ttf", Font.BOLD);
    }

    public static Font regular(float size) {
        return font(regular, Font.PLAIN, size);
    }

    public static Font medium(float size) {
        return font(medium, Font.PLAIN, size);
    }

    public static Font semiBold(float size) {
        return font(semiBold, Font.PLAIN, size);
    }

    public static Font bold(float size) {
        return font(bold, Font.BOLD, size);
    }

    private static Font font(Font base, int fallbackStyle, float size) {
        if (base == null) {
            return new Font(Font.SANS_SERIF, fallbackStyle, Math.round(size));
        }
        return base.deriveFont(size);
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
