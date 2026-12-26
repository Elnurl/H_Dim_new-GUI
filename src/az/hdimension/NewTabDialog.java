package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

final class NewTabDialog extends JDialog {
    private static final String[] MODELS = {
            "Isolation Forest",
            "Local Outlier Factor",
            "One-Class SVM",
            "Random Forest",
            "Incremental Isolation Forest  (uses Isolation Forest)",
            "XGBoost",
            "Autoencoder",
            "LSTM",
            "GRU",
            "LSTM-AE  (uses LSTM)",
            "TCN-AE  (uses Autoencoder)",
            "Transformer-AE  (uses Autoencoder)",
            "VAE  (uses Autoencoder)",
            "GDN  (uses Autoencoder)",
            "MTAD-GAT  (uses Autoencoder)",
            "Deep SVDD  (uses One-Class SVM)",
            "CNN  (uses Autoencoder)",
            "ARIMA  (uses Prophet)",
            "SARIMA  (uses Prophet)",
            "Prophet",
            "IQR (Interquartile Range)",
            "Z-Score",
            "Weibull RUL  (uses Prophet)",
            "Cox PH RUL  (uses XGBoost)",
            "XGBoost RUL  (uses XGBoost)",
            "Random Forest RUL  (uses Random Forest)",
            "TFT  (uses Prophet)",
            "N-BEATS  (uses Prophet)",
            "N-HiTS  (uses Prophet)",
            "Bidirectional LSTM + MC Dropout  (uses LSTM)",
            "PINNs  (uses Prophet)",
            "DeepHit  (uses XGBoost)",
            "DRSA  (uses XGBoost)",
            "Mamba  (uses LSTM)",
            "TS2Vec  (uses Isolation Forest)",
            "SimMTM  (uses Isolation Forest)",
            "TNC  (uses Isolation Forest)",
            "CoST  (uses Isolation Forest)",
            "DevNet  (uses Isolation Forest)",
            "REPEN  (uses Isolation Forest)",
            "TimesFM  (uses Prophet)",
            "Moirai  (uses Prophet)",
            "Lag-Llama  (uses Prophet)",
            "Federated Learning  (uses Isolation Forest)"
    };

    private final JTextField nameField = ConsoleUi.field("e.g., EPS Data Monitoring and Health");
    private final JTextField folderField = ConsoleUi.field("Select a folder…");
    private final JLabel featureHint = ConsoleUi.muted("Select a data folder to list features.");
    private final JLabel recipients = ConsoleUi.muted("No recipient selected");
    private final List<JCheckBox> modelBoxes = new ArrayList<>();
    private String createdTitle;

    NewTabDialog(Window owner) {
        super(owner, "Configure Monitoring Tab", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BrandTheme.CARD);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BrandTheme.CARD);
        header.setBorder(new EmptyBorder(16, 20, 12, 16));
        JLabel title = new JLabel("Configure Monitoring Tab");
        title.setFont(BrandTheme.semiBold(16f));
        title.setForeground(BrandTheme.FG);
        header.add(title, BorderLayout.WEST);
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        headerActions.setOpaque(false);
        ConsoleUi.ConsoleButton help = ConsoleUi.button("?");
        help.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Configure a new monitoring tab: data source, models, schedule, and alerts.",
                "Configure Monitoring Tab",
                JOptionPane.INFORMATION_MESSAGE));
        ConsoleUi.ConsoleButton close = ConsoleUi.button("×");
        close.addActionListener(e -> dispose());
        headerActions.add(help);
        headerActions.add(close);
        header.add(headerActions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = ConsoleUi.stack();
        body.setBackground(BrandTheme.CARD);
        body.setBorder(new EmptyBorder(4, 20, 8, 20));

        body.add(sectionTitle("Tab Information"));
        body.add(ConsoleUi.formRow("Tab Title:", nameField));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Data Source"));
        folderField.setEditable(false);
        ConsoleUi.ConsoleButton browse = ConsoleUi.button("Browse...");
        browse.addActionListener(e -> browseFolder());
        body.add(ConsoleUi.formRow("Data Folder:", ConsoleUi.row(folderField, browse)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("File Type:", ConsoleUi.combo("CSV", "JSON")));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Dataset Window:", ConsoleUi.combo("Full Latest File", "Daily", "Weekly", "Monthly")));
        ConsoleUi.gap(body, 6);
        featureHint.setAlignmentX(LEFT_ALIGNMENT);
        body.add(featureHint);
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Input Mode"));
        JCheckBox activeDevice = ConsoleUi.check("Active Device Monitoring (Serial ingestion)");
        activeDevice.setAlignmentX(LEFT_ALIGNMENT);
        body.add(activeDevice);
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Source Type:", ConsoleUi.combo("CSV Polling", "MQTT Stream", "OPC-UA Stream")));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Subsystem Grouping (Optional)"));
        body.add(ConsoleUi.formRow("Subsystem Name:", ConsoleUi.field("e.g., EPS, Power System, Thermal Control")));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Model Configuration"));
        ConsoleUi.ConsoleButton selectAll = ConsoleUi.button("Select All");
        ConsoleUi.ConsoleButton clear = ConsoleUi.button("Clear");
        selectAll.addActionListener(e -> modelBoxes.forEach(box -> box.setSelected(true)));
        clear.addActionListener(e -> modelBoxes.forEach(box -> box.setSelected(false)));
        body.add(ConsoleUi.row(selectAll, clear));
        ConsoleUi.gap(body, 8);
        JPanel models = new JPanel();
        models.setOpaque(false);
        models.setLayout(new BoxLayout(models, BoxLayout.Y_AXIS));
        for (String model : MODELS) {
            JCheckBox box = ConsoleUi.check(model);
            box.setAlignmentX(LEFT_ALIGNMENT);
            modelBoxes.add(box);
            models.add(box);
        }
        JScrollPane modelScroll = new JScrollPane(models);
        modelScroll.setBorder(javax.swing.BorderFactory.createLineBorder(BrandTheme.BORDER));
        modelScroll.getViewport().setBackground(BrandTheme.INPUT);
        modelScroll.setPreferredSize(new Dimension(640, 160));
        modelScroll.setAlignmentX(LEFT_ALIGNMENT);
        modelScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        body.add(modelScroll);
        ConsoleUi.gap(body, 8);
        body.add(ConsoleUi.formRow("Primary Model:", ConsoleUi.combo(
                "Isolation Forest", "Local Outlier Factor", "One-Class SVM", "Random Forest",
                "XGBoost", "Autoencoder", "LSTM", "Prophet", "Z-Score")));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Number of Estimators:", spinner(100, 10, 1000, 10)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Contamination:", decimalSpinner(0.10, 0.01, 0.50, 0.01)));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Monitoring Schedule"));
        body.add(ConsoleUi.formRow("Schedule Type:", ConsoleUi.combo("Continuous", "On-Demand", "Scheduled")));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Check Interval:", ConsoleUi.row(
                ConsoleUi.spinner(0, 0, 23), ConsoleUi.muted("h"),
                ConsoleUi.spinner(5, 0, 59), ConsoleUi.muted("m"),
                ConsoleUi.spinner(0, 0, 59), ConsoleUi.muted("s"))));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Operational Settings"));
        body.add(ConsoleUi.formRow("Max rows for training:", spinner(80000, 1000, 2000000, 1000)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Monitoring window (latest rows):", spinner(4950, 50, 500000, 50)));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Mission Modes"));
        body.add(ConsoleUi.formRow("Nominal: threshold_scale", decimalSpinner(1.00, 0.1, 5, 0.1)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Eclipse: threshold_scale", decimalSpinner(1.50, 0.1, 5, 0.1)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Maneuver: threshold_scale", decimalSpinner(2.00, 0.1, 5, 0.1)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Safe_Mode: threshold_scale", decimalSpinner(0.50, 0.1, 5, 0.1)));
        ConsoleUi.gap(body, 6);
        body.add(ConsoleUi.formRow("Current mode:", ConsoleUi.combo("nominal", "eclipse", "maneuver", "safe_mode")));
        ConsoleUi.gap(body, 14);

        body.add(sectionTitle("Email Alert Configuration"));
        JCheckBox email = ConsoleUi.check("Enable Email Alerts for This Tab");
        email.setAlignmentX(LEFT_ALIGNMENT);
        body.add(email);
        ConsoleUi.gap(body, 6);
        JLabel note = ConsoleUi.muted("Note: enabling email alerts can send telemetry summaries off this PC (SMTP egress).");
        note.setAlignmentX(LEFT_ALIGNMENT);
        body.add(note);
        ConsoleUi.gap(body, 6);
        ConsoleUi.ConsoleButton selectRecipients = ConsoleUi.button("Select Recipients");
        selectRecipients.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Recipient selection stays unavailable until a backend is connected.",
                "Configure Monitoring Tab",
                JOptionPane.INFORMATION_MESSAGE));
        body.add(ConsoleUi.formRow("Alert Recipient Emails:", ConsoleUi.row(selectRecipients, recipients)));

        JScrollPane scroll = ConsoleUi.pageScroll(body);
        scroll.getViewport().setBackground(BrandTheme.CARD);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(BrandTheme.CARD);
        footer.setBorder(new EmptyBorder(8, 20, 16, 20));
        ConsoleUi.ConsoleButton cancel = ConsoleUi.button("Cancel");
        ConsoleUi.ConsoleButton ok = ConsoleUi.success("OK");
        cancel.addActionListener(e -> dispose());
        ok.addActionListener(e -> confirm());
        footer.add(ok);
        footer.add(cancel);
        add(footer, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(760, 720));
        pack();
        setLocationRelativeTo(owner);
    }

    private void browseFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            folderField.setText(chooser.getSelectedFile().getAbsolutePath());
            folderField.setForeground(BrandTheme.FG);
            featureHint.setText("No features listed. Folder contents are read after a backend is connected.");
        }
    }

    private void confirm() {
        String name = nameField.getText().trim();
        if (name.isEmpty() || "e.g., EPS Data Monitoring and Health".equals(name)) {
            JOptionPane.showMessageDialog(this, "Enter a tab title.", "Configure Monitoring Tab", JOptionPane.WARNING_MESSAGE);
            return;
        }
        createdTitle = name;
        dispose();
    }

    private static JLabel sectionTitle(String text) {
        JLabel label = ConsoleUi.title(text);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static JSpinner spinner(int value, int min, int max, int step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        spinner.setPreferredSize(new Dimension(110, 32));
        return spinner;
    }

    private static JSpinner decimalSpinner(double value, double min, double max, double step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        spinner.setPreferredSize(new Dimension(110, 32));
        return spinner;
    }

    String createdTitle() {
        return createdTitle;
    }
}
