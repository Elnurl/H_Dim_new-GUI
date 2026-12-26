package az.hdimension;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

final class ModeButton extends JButton {
    private boolean darkMode;
    private boolean hover;

    ModeButton() {
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("İşıqlı və qaranlıq görünüş arasında keçid");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
        updateLabel();
    }

    void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        updateLabel();
        repaint();
    }

    private void updateLabel() {
        setText(darkMode ? "İşıqlı rejim" : "Qaranlıq rejim");
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(148, 36);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color fill;
        Color text;
        Color border;
        if (darkMode) {
            fill = hover ? new Color(0x2A, 0x2A, 0x2A) : new Color(0x1C, 0x1C, 0x1C);
            text = BrandTheme.WHITE;
            border = new Color(0x3A, 0x3A, 0x3A);
        } else {
            fill = hover ? new Color(0xF1, 0xEE, 0xE6) : BrandTheme.WHITE;
            text = BrandTheme.INK;
            border = BrandTheme.LINE;
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

        g2.setFont(BrandTheme.medium(13f));
        g2.setColor(text);
        var fm = g2.getFontMetrics();
        int tx = (getWidth() - fm.stringWidth(getText())) / 2;
        int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
}
