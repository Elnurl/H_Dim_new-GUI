package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

final class NewTabDialog extends JDialog {
    private final JTextField nameField = ConsoleUi.field("Tab name");
    private String createdTitle;

    NewTabDialog(Window owner) {
        super(owner, "New monitoring tab", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BrandTheme.CARD);
        setLayout(new BorderLayout());

        JPanel body = ConsoleUi.stack();
        body.setBackground(BrandTheme.CARD);
        body.setBorder(new EmptyBorder(18, 20, 8, 20));
        JLabel title = new JLabel("New monitoring tab");
        title.setFont(BrandTheme.semiBold(16f));
        title.setForeground(BrandTheme.FG);
        body.add(title);
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.muted("Name the tab. No data source is attached yet."));
        ConsoleUi.gap(body, 14);
        nameField.setText("Tab name");
        nameField.setForeground(BrandTheme.FG_MUTED);
        nameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if ("Tab name".equals(nameField.getText())) {
                    nameField.selectAll();
                    nameField.setForeground(BrandTheme.FG);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (nameField.getText().isBlank()) {
                    nameField.setText("Tab name");
                    nameField.setForeground(BrandTheme.FG_MUTED);
                }
            }
        });
        nameField.setPreferredSize(new Dimension(280, 34));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        body.add(nameField);
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(BrandTheme.CARD);
        footer.setBorder(new EmptyBorder(8, 20, 18, 20));
        ConsoleUi.ConsoleButton cancel = ConsoleUi.button("Cancel");
        ConsoleUi.ConsoleButton create = ConsoleUi.primary("Create tab");
        create.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty() || "Tab name".equals(name)) {
                JOptionPane.showMessageDialog(this, "Enter a tab name.", "H DIMENSION", JOptionPane.WARNING_MESSAGE);
                return;
            }
            createdTitle = name;
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        footer.add(cancel);
        footer.add(create);
        add(footer, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(380, 220));
        pack();
        setLocationRelativeTo(owner);
    }

    String createdTitle() {
        return createdTitle;
    }
}
