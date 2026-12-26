package az.hdimension;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

final class BrandPanel extends JPanel {
    private final BufferedImage logoLight;
    private final BufferedImage logoDark;
    private final String loadError;
    private boolean darkMode;

    BrandPanel() {
        setOpaque(true);
        BufferedImage light = null;
        BufferedImage dark = null;
        String error = null;
        try {
            light = readImage("/logo-light.png");
            dark = readImage("/logo-dark.png");
        } catch (IOException ex) {
            error = "Loqo faylı oxunmadı.";
        }
        this.logoLight = light;
        this.logoDark = dark;
        this.loadError = error;
        applyMode();
    }

    boolean isDarkMode() {
        return darkMode;
    }

    void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        applyMode();
        repaint();
    }

    private void applyMode() {
        setBackground(darkMode ? BrandTheme.DARK_BG : BrandTheme.CREAM);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(980, 700);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        Color ink = darkMode ? BrandTheme.WHITE : BrandTheme.INK;
        Color muted = darkMode ? BrandTheme.DARK_MUTED : BrandTheme.MUTED;
        Color line = darkMode ? BrandTheme.DARK_LINE : BrandTheme.LINE;
        Color card = darkMode ? BrandTheme.DARK_PANEL : Color.WHITE;

        int pad = Math.max(28, Math.min(w, h) / 18);
        drawHeader(g2, pad, w, ink, muted, line);

        if (loadError != null || logoLight == null || logoDark == null) {
            drawError(g2, w, h, ink, muted);
            g2.dispose();
            return;
        }

        BufferedImage logo = darkMode ? logoDark : logoLight;
        int headerBottom = pad + 42;
        int footerTop = h - pad - 36;
        int availableH = Math.max(120, footerTop - headerBottom - 118);
        int availableW = Math.max(120, w - pad * 2 - 24);

        double scale = Math.min(
                availableW / (double) logo.getWidth(),
                availableH / (double) logo.getHeight());
        scale = Math.min(scale, 1.15);
        int logoW = Math.max(1, (int) Math.round(logo.getWidth() * scale));
        int logoH = Math.max(1, (int) Math.round(logo.getHeight() * scale));

        int blockH = logoH + 92;
        int blockTop = headerBottom + Math.max(8, (footerTop - headerBottom - blockH) / 2);
        int logoX = (w - logoW) / 2;
        int logoY = blockTop;

        if (darkMode) {
            int cardPad = Math.max(18, logoW / 16);
            RoundRectangle2D cardShape = new RoundRectangle2D.Float(
                    logoX - cardPad,
                    logoY - cardPad / 2f,
                    logoW + cardPad * 2f,
                    logoH + cardPad,
                    28,
                    28);
            g2.setColor(card);
            g2.fill(cardShape);
        }

        g2.drawImage(logo, logoX, logoY, logoW, logoH, null);

        int textY = logoY + logoH + 46;
        drawCentered(g2, "H DIMENSION", BrandTheme.bold(Math.max(28f, Math.min(46f, w / 18f))), ink, w / 2, textY);

        int ruleY = textY + 22;
        int ruleW = Math.min(220, w / 4);
        g2.setColor(line);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(w / 2 - ruleW, ruleY, w / 2 - 78, ruleY);
        g2.drawLine(w / 2 + 78, ruleY, w / 2 + ruleW, ruleY);
        drawCentered(g2, "PRIMARY LOCKUP", BrandTheme.medium(12f), muted, w / 2, ruleY + 4);

        drawFooter(g2, pad, w, h, muted, line);
        g2.dispose();
    }

    private void drawHeader(Graphics2D g2, int pad, int w, Color ink, Color muted, Color line) {
        g2.setFont(BrandTheme.semiBold(13f));
        g2.setColor(ink);
        g2.drawString("H DIMENSION", pad, pad + 16);

        g2.setFont(BrandTheme.regular(12f));
        g2.setColor(muted);
        String sheet = "BRAND IDENTITY";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(sheet, w - pad - fm.stringWidth(sheet), pad + 16);

        g2.setColor(line);
        g2.drawLine(pad, pad + 30, w - pad, pad + 30);
    }

    private void drawFooter(Graphics2D g2, int pad, int w, int h, Color muted, Color line) {
        g2.setColor(line);
        g2.drawLine(pad, h - pad - 22, w - pad, h - pad - 22);
        g2.setFont(BrandTheme.regular(12f));
        g2.setColor(muted);
        g2.drawString("Minimum ölçü  24 px", pad, h - pad);
        String palette = darkMode ? "#FFFFFF  /  #000000" : "#000000  /  #FFFFFF";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(palette, w - pad - fm.stringWidth(palette), h - pad);
    }

    private void drawError(Graphics2D g2, int w, int h, Color ink, Color muted) {
        drawCentered(g2, "Loqo göstərilə bilmədi", BrandTheme.semiBold(22f), ink, w / 2, h / 2 - 8);
        drawCentered(g2, loadError == null ? "Şəkil resursu tapılmadı." : loadError,
                BrandTheme.regular(14f), muted, w / 2, h / 2 + 20);
    }

    private static void drawCentered(Graphics2D g2, String text, java.awt.Font font, Color color, int cx, int baseline) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, baseline);
    }

    private static BufferedImage readImage(String path) throws IOException {
        var url = BrandPanel.class.getResource(path);
        if (url == null) {
            throw new IOException("Missing resource: " + path);
        }
        BufferedImage image = ImageIO.read(url);
        if (image == null) {
            throw new IOException("Unreadable image: " + path);
        }
        return image;
    }
}
