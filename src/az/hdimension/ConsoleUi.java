package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

final class ConsoleUi {
    private ConsoleUi() {}

    static void installLookAndFeel() {
        UIManager.put("Panel.background", BrandTheme.BG);
        UIManager.put("OptionPane.background", BrandTheme.CARD);
        UIManager.put("OptionPane.messageForeground", BrandTheme.FG);
        UIManager.put("Label.foreground", BrandTheme.FG);
        UIManager.put("TextField.background", BrandTheme.INPUT);
        UIManager.put("TextField.foreground", BrandTheme.FG);
        UIManager.put("TextField.caretForeground", BrandTheme.FG);
        UIManager.put("PasswordField.background", BrandTheme.INPUT);
        UIManager.put("PasswordField.foreground", BrandTheme.FG);
        UIManager.put("ComboBox.background", BrandTheme.INPUT);
        UIManager.put("ComboBox.foreground", BrandTheme.FG);
        UIManager.put("ComboBox.selectionBackground", BrandTheme.SECONDARY);
        UIManager.put("ComboBox.selectionForeground", BrandTheme.FG);
        UIManager.put("CheckBox.background", BrandTheme.CARD);
        UIManager.put("CheckBox.foreground", BrandTheme.FG);
        UIManager.put("Table.background", BrandTheme.CARD);
        UIManager.put("Table.foreground", BrandTheme.FG);
        UIManager.put("Table.gridColor", BrandTheme.BORDER);
        UIManager.put("Table.selectionBackground", BrandTheme.SELECTION);
        UIManager.put("Table.selectionForeground", BrandTheme.FG);
        UIManager.put("TableHeader.background", BrandTheme.CARD_ALT);
        UIManager.put("TableHeader.foreground", BrandTheme.FG_MUTED);
        UIManager.put("ScrollPane.background", BrandTheme.CARD);
        UIManager.put("Viewport.background", BrandTheme.CARD);
        UIManager.put("PopupMenu.background", BrandTheme.CARD);
        UIManager.put("PopupMenu.foreground", BrandTheme.FG);
        UIManager.put("MenuItem.background", BrandTheme.CARD);
        UIManager.put("MenuItem.foreground", BrandTheme.FG);
        UIManager.put("MenuItem.selectionBackground", BrandTheme.SECONDARY);
        UIManager.put("MenuItem.selectionForeground", BrandTheme.FG);
        UIManager.put("ToolTip.background", BrandTheme.CARD);
        UIManager.put("ToolTip.foreground", BrandTheme.FG);
        UIManager.put("Spinner.background", BrandTheme.INPUT);
        UIManager.put("FormattedTextField.background", BrandTheme.INPUT);
        UIManager.put("FormattedTextField.foreground", BrandTheme.FG);
        UIManager.put("ComboBox.disabledBackground", BrandTheme.INPUT);
        UIManager.put("ComboBox.disabledForeground", BrandTheme.FG_MUTED);
        UIManager.put("TextArea.background", BrandTheme.INPUT);
        UIManager.put("TextArea.foreground", BrandTheme.FG_MUTED);
        Font ui = BrandTheme.regular(13f);
        UIManager.put("Label.font", ui);
        UIManager.put("Button.font", BrandTheme.medium(12f));
        UIManager.put("TextField.font", BrandTheme.regular(12f));
        UIManager.put("ComboBox.font", BrandTheme.regular(12f));
        UIManager.put("Table.font", BrandTheme.regular(12f));
        UIManager.put("TableHeader.font", BrandTheme.medium(11f));
        UIManager.put("CheckBox.font", BrandTheme.regular(12f));
    }

    static JPanel panel() {
        JPanel p = new JPanel();
        p.setOpaque(true);
        p.setBackground(BrandTheme.BG);
        return p;
    }

    static JPanel card() {
        JPanel p = new JPanel();
        p.setOpaque(true);
        p.setBackground(BrandTheme.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BrandTheme.BORDER),
                new EmptyBorder(14, 16, 14, 16)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    static JPanel stack() {
        JPanel p = panel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(16, 18, 28, 18));
        return p;
    }

    static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BrandTheme.semiBold(13f));
        l.setForeground(BrandTheme.FG);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BrandTheme.semiBold(22f));
        l.setForeground(BrandTheme.FG);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JPanel emptyCard(String heading, String body) {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(title(heading));
        card.add(Box.createVerticalStrut(6));
        JLabel copy = muted(body);
        copy.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(copy);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        return card;
    }

    static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BrandTheme.regular(12f));
        l.setForeground(BrandTheme.FG_MUTED);
        return l;
    }

    static JLabel body(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BrandTheme.regular(12f));
        l.setForeground(BrandTheme.FG);
        return l;
    }

    static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        styleField(f);
        if (placeholder != null && !placeholder.isEmpty()) {
            f.putClientProperty("placeholder", placeholder);
            f.setToolTipText(placeholder);
            f.setText(placeholder);
            f.setForeground(BrandTheme.FG_MUTED);
            f.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    if (placeholder.equals(f.getText())) {
                        f.setText("");
                        f.setForeground(BrandTheme.FG);
                    }
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    if (f.getText().isBlank()) {
                        f.setText(placeholder);
                        f.setForeground(BrandTheme.FG_MUTED);
                    }
                }
            });
        }
        return f;
    }

    static JPasswordField password(String placeholder) {
        JPasswordField f = new JPasswordField();
        styleField(f);
        f.setToolTipText(placeholder);
        return f;
    }

    static void styleField(JTextField f) {
        f.setBackground(BrandTheme.INPUT);
        f.setForeground(BrandTheme.FG);
        f.setCaretColor(BrandTheme.FG);
        f.setFont(BrandTheme.regular(12f));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BrandTheme.BORDER),
                new EmptyBorder(6, 10, 6, 10)));
        f.setPreferredSize(new Dimension(180, 32));
    }

    static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setBackground(BrandTheme.INPUT);
        c.setForeground(BrandTheme.FG);
        c.setFont(BrandTheme.regular(12f));
        c.setOpaque(true);
        c.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(BrandTheme.INPUT);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▾");
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setBackground(BrandTheme.INPUT);
                arrow.setForeground(BrandTheme.FG_MUTED);
                arrow.setFocusPainted(false);
                arrow.setBorderPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setOpaque(true);
                return arrow;
            }
        });
        c.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBackground(isSelected ? BrandTheme.SECONDARY : BrandTheme.INPUT);
                label.setForeground(BrandTheme.FG);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                return label;
            }
        });
        c.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        c.setPreferredSize(new Dimension(180, 32));
        return c;
    }

    static JCheckBox check(String text) {
        JCheckBox c = new JCheckBox(text);
        c.setOpaque(false);
        c.setForeground(BrandTheme.FG);
        c.setFont(BrandTheme.regular(12f));
        c.setFocusPainted(false);
        return c;
    }

    static JSpinner spinner(int value, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        s.setFont(BrandTheme.regular(12f));
        s.setPreferredSize(new Dimension(64, 32));
        s.setBackground(BrandTheme.INPUT);
        s.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        JComponent editor = s.getEditor();
        editor.setBackground(BrandTheme.INPUT);
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().setBackground(BrandTheme.INPUT);
            de.getTextField().setForeground(BrandTheme.FG);
            de.getTextField().setCaretColor(BrandTheme.FG);
            de.getTextField().setBorder(new EmptyBorder(2, 6, 2, 6));
        }
        return s;
    }

    static JTextArea console(String placeholder) {
        JTextArea a = new JTextArea(placeholder);
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBackground(new Color(0x0B, 0x0D, 0x10));
        a.setForeground(BrandTheme.FG_MUTED);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        a.setBorder(new EmptyBorder(10, 12, 10, 12));
        return a;
    }

    static ConsoleButton button(String text) {
        return new ConsoleButton(text, ConsoleButton.Kind.SECONDARY);
    }

    static ConsoleButton primary(String text) {
        return new ConsoleButton(text, ConsoleButton.Kind.PRIMARY);
    }

    static ConsoleButton danger(String text) {
        return new ConsoleButton(text, ConsoleButton.Kind.DANGER);
    }

    static ConsoleButton success(String text) {
        return new ConsoleButton(text, ConsoleButton.Kind.SUCCESS);
    }

    static JPanel row(Component... children) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : children) {
            p.add(c);
        }
        return p;
    }

    static JPanel formRow(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel l = muted(label);
        l.setPreferredSize(new Dimension(140, 32));
        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    static JPanel kv(String[][] pairs) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 12);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < pairs.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            p.add(muted(pairs[i][0]), c);
            c.gridx = 1;
            c.weightx = 1;
            JLabel v = body(pairs[i][1]);
            if ("—".equals(pairs[i][1]) || pairs[i][1].startsWith("No ") || "N/A".equals(pairs[i][1])) {
                v.setForeground(BrandTheme.FG_MUTED);
            }
            p.add(v, c);
        }
        return p;
    }

    static DefaultTableModel emptyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(BrandTheme.CARD);
        table.setForeground(BrandTheme.FG);
        table.setGridColor(BrandTheme.BORDER);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(BrandTheme.SELECTION);
        table.setSelectionForeground(BrandTheme.FG);
        table.setFont(BrandTheme.regular(12f));
        JTableHeader header = table.getTableHeader();
        header.setBackground(BrandTheme.CARD_ALT);
        header.setForeground(BrandTheme.FG_MUTED);
        header.setFont(BrandTheme.medium(11f));
        header.setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBackground(BrandTheme.CARD);
        renderer.setForeground(BrandTheme.FG);
        renderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, renderer);
        return table;
    }

    static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        sp.getViewport().setBackground(BrandTheme.CARD);
        sp.setBackground(BrandTheme.CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setPreferredSize(new Dimension(100, 180));
        return sp;
    }

    static JPanel tableCard(String heading, JTable table, String emptyText) {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(title(heading), BorderLayout.NORTH);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(scroll(table), BorderLayout.CENTER);
        if (table.getRowCount() == 0) {
            JLabel empty = muted(emptyText);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            empty.setBorder(new EmptyBorder(18, 8, 8, 8));
            wrap.add(empty, BorderLayout.SOUTH);
        }
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    static JPanel emptyState(String title, String detail) {
        JPanel p = panel();
        p.setLayout(new GridBagLayout());
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(BrandTheme.semiBold(18f));
        t.setForeground(BrandTheme.FG);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel d = new JLabel("<html><div style='text-align:center;width:420px'>" + detail + "</div></html>");
        d.setFont(BrandTheme.regular(13f));
        d.setForeground(BrandTheme.FG_MUTED);
        d.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(t);
        inner.add(Box.createVerticalStrut(8));
        inner.add(d);
        p.add(inner);
        return p;
    }

    static JScrollPane pageScroll(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getViewport().setBackground(BrandTheme.BG);
        sp.setBackground(BrandTheme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    static void gap(JPanel stack, int h) {
        stack.add(Box.createVerticalStrut(h));
    }

    static final class ConsoleButton extends JButton {
        enum Kind { PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST }

        private final Kind kind;
        private boolean hover;

        ConsoleButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(BrandTheme.medium(12f));
            setForeground(BrandTheme.FG);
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
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width + 20, 72), 32);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color fill;
            Color text;
            Color border = BrandTheme.BORDER;
            boolean enabled = isEnabled();
            switch (kind) {
                case PRIMARY -> {
                    fill = hover && enabled ? BrandTheme.PRIMARY.brighter() : BrandTheme.PRIMARY;
                    text = Color.WHITE;
                    border = BrandTheme.PRIMARY;
                }
                case DANGER -> {
                    fill = hover && enabled ? BrandTheme.HOVER : BrandTheme.SECONDARY;
                    text = BrandTheme.CRITICAL;
                }
                case SUCCESS -> {
                    fill = hover && enabled ? new Color(0x2F, 0x8A, 0x45) : new Color(0x2E, 0x7D, 0x32);
                    text = Color.WHITE;
                    border = fill;
                }
                case GHOST -> {
                    fill = hover && enabled ? BrandTheme.HOVER : new Color(0, 0, 0, 0);
                    text = BrandTheme.FG_MUTED;
                    border = new Color(0, 0, 0, 0);
                }
                default -> {
                    fill = hover && enabled ? BrandTheme.HOVER : BrandTheme.SECONDARY;
                    text = BrandTheme.FG;
                }
            }
            if (!enabled) {
                fill = BrandTheme.SECONDARY;
                text = BrandTheme.FG_MUTED;
                border = BrandTheme.BORDER;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setFont(getFont());
            g2.setColor(text);
            var fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }
}
