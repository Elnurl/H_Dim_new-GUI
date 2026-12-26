package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

final class ConsoleScreens {
    enum UiState { EMPTY, LOADING, ERROR }

    private ConsoleScreens() {}

    static JPanel loading(String title) {
        JPanel page = ConsoleUi.stack();
        page.add(ConsoleUi.pageTitle(title));
        ConsoleUi.gap(page, 8);
        page.add(ConsoleUi.muted("Loading UI state. No live telemetry is requested."));
        ConsoleUi.gap(page, 16);
        for (int i = 0; i < 6; i++) {
            page.add(new SkeletonBar(i % 2 == 0 ? 0.92f : 0.68f));
            ConsoleUi.gap(page, 10);
        }
        return wrap(page);
    }

    static JPanel error(String title, Runnable retry) {
        JPanel page = ConsoleUi.stack();
        page.add(ConsoleUi.pageTitle(title));
        ConsoleUi.gap(page, 8);
        page.add(ConsoleUi.muted("Error UI state. No live telemetry is requested."));
        ConsoleUi.gap(page, 16);
        page.add(ConsoleUi.emptyCard(
                "Unable to load " + title,
                "The desktop console has no live backend, so no telemetry was fetched."));
        ConsoleUi.gap(page, 16);
        ConsoleUi.ConsoleButton retryBtn = ConsoleUi.primary("Retry");
        retryBtn.addActionListener(e -> retry.run());
        page.add(ConsoleUi.row(retryBtn));
        return wrap(page);
    }

    static JPanel fleet(UiState state, List<String> tabs, String mission, Runnable retry, Runnable addMission) {
        if (state == UiState.LOADING) {
            return loading("Fleet");
        }
        if (state == UiState.ERROR) {
            return error("Fleet", retry);
        }
        JPanel page = ConsoleUi.stack();
        boolean noMission = mission == null || mission.isBlank() || "No mission".equals(mission);

        JPanel welcome = ConsoleUi.card();
        welcome.setLayout(new BorderLayout());
        JLabel welcomeText = ConsoleUi.body(noMission
                ? "No operator session is loaded."
                : "Mission · " + mission);
        if (noMission && addMission != null) {
            welcomeText.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            welcomeText.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    addMission.run();
                }
            });
        }
        welcome.add(welcomeText, BorderLayout.WEST);
        page.add(welcome);
        ConsoleUi.gap(page, 12);

        JPanel status = ConsoleUi.card();
        status.setLayout(new GridLayout(1, 2, 24, 0));
        status.add(statusBlock("Status", "—"));
        status.add(statusBlock("Last Update", "—"));
        page.add(status);
        ConsoleUi.gap(page, 12);

        DefaultTableModel tabModel = ConsoleUi.emptyModel(
                "Tab", "Monitoring", "Health", "Watch Status", "Last File", "Models", "OBS", "Updated");
        for (String tab : tabs) {
            tabModel.addRow(new Object[] {tab, "—", "—", "—", "—", "—", "—", "—"});
        }
        JPanel overview = ConsoleUi.card();
        overview.setLayout(new BorderLayout(0, 10));
        overview.add(headingWithNote("Monitoring Tabs Overview", "(fleet status & snapshots)"), BorderLayout.NORTH);
        JPanel overviewBody = new JPanel(new BorderLayout());
        overviewBody.setOpaque(false);
        overviewBody.add(ConsoleUi.scroll(ConsoleUi.table(tabModel)), BorderLayout.CENTER);
        if (tabs.isEmpty()) {
            JLabel empty = ConsoleUi.muted("No monitoring tabs. Create a tab from Monitoring.");
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            empty.setBorder(new EmptyBorder(16, 8, 8, 8));
            overviewBody.add(empty, BorderLayout.SOUTH);
        }
        overview.add(overviewBody, BorderLayout.CENTER);
        ConsoleUi.ConsoleButton export = ConsoleUi.button("Export Fleet Mission Report");
        export.setEnabled(false);
        overview.add(ConsoleUi.row(export), BorderLayout.SOUTH);
        page.add(overview);
        ConsoleUi.gap(page, 12);

        DefaultTableModel retrain = ConsoleUi.emptyModel(
                "ID", "Tab", "Model", "Drift", "Features", "Reason", "Detected", "Action");
        JPanel retrainCard = ConsoleUi.card();
        retrainCard.setLayout(new BorderLayout(0, 10));
        JPanel retrainHead = new JPanel();
        retrainHead.setOpaque(false);
        retrainHead.setLayout(new BoxLayout(retrainHead, BoxLayout.Y_AXIS));
        retrainHead.add(ConsoleUi.title("Pending Retrain Signals"));
        retrainHead.add(Box.createVerticalStrut(4));
        retrainHead.add(ConsoleUi.muted("No models pending retrain."));
        retrainCard.add(retrainHead, BorderLayout.NORTH);
        JPanel retrainBody = new JPanel(new BorderLayout());
        retrainBody.setOpaque(false);
        retrainBody.add(ConsoleUi.scroll(ConsoleUi.table(retrain)), BorderLayout.CENTER);
        JLabel noRetrain = ConsoleUi.muted("No retrain signals.");
        noRetrain.setHorizontalAlignment(SwingConstants.CENTER);
        noRetrain.setBorder(new EmptyBorder(16, 8, 8, 8));
        retrainBody.add(noRetrain, BorderLayout.SOUTH);
        retrainCard.add(retrainBody, BorderLayout.CENTER);
        ConsoleUi.ConsoleButton refresh = ConsoleUi.button("Refresh Retrain Signals");
        refresh.setEnabled(false);
        retrainCard.add(ConsoleUi.row(refresh), BorderLayout.SOUTH);
        page.add(retrainCard);
        return wrap(page);
    }

    static JPanel monitoringEmpty(UiState state, Runnable retry, Runnable newTab) {
        if (state == UiState.LOADING) {
            return loading("Monitoring");
        }
        if (state == UiState.ERROR) {
            return error("Monitoring", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel meta = ConsoleUi.card();
        meta.setLayout(new BorderLayout());
        meta.add(ConsoleUi.muted("Monitoring inactive"), BorderLayout.WEST);
        ConsoleUi.ConsoleButton range15 = ConsoleUi.button("15 min");
        ConsoleUi.ConsoleButton range1h = ConsoleUi.button("1 hour");
        ConsoleUi.ConsoleButton range6h = ConsoleUi.button("6 hours");
        ConsoleUi.ConsoleButton pause = ConsoleUi.button("Pause");
        range15.setEnabled(false);
        range1h.setEnabled(false);
        range6h.setEnabled(false);
        pause.setEnabled(false);
        meta.add(ConsoleUi.row(range15, range1h, range6h, ConsoleUi.muted("UTC"), pause), BorderLayout.EAST);
        page.add(meta);
        ConsoleUi.gap(page, 12);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        metrics.add(metricCard("Battery voltage", "—", "No baseline"));
        metrics.add(metricCard("Solar array current", "—", "No expected range"));
        metrics.add(metricCard("Battery temperature", "—", "No limit status"));
        page.add(metrics);
        ConsoleUi.gap(page, 12);
        page.add(emptyChart("Battery voltage", "/ V"));
        ConsoleUi.gap(page, 12);
        page.add(emptyChart("Solar array current", "/ A"));
        ConsoleUi.gap(page, 12);

        JPanel timeline = ConsoleUi.card();
        timeline.setLayout(new BorderLayout(0, 10));
        JPanel timelineHead = new JPanel(new BorderLayout());
        timelineHead.setOpaque(false);
        timelineHead.add(ConsoleUi.title("Event timeline"), BorderLayout.WEST);
        timelineHead.add(ConsoleUi.muted("No events"), BorderLayout.EAST);
        timeline.add(timelineHead, BorderLayout.NORTH);
        DefaultTableModel events = ConsoleUi.emptyModel("Time (UTC)", "Event", "Severity", "Review");
        timeline.add(ConsoleUi.scroll(ConsoleUi.table(events)), BorderLayout.CENTER);
        JLabel noEvents = ConsoleUi.muted("No events in this window.");
        noEvents.setHorizontalAlignment(SwingConstants.CENTER);
        timeline.add(noEvents, BorderLayout.SOUTH);
        page.add(timeline);
        ConsoleUi.gap(page, 12);
        page.add(ConsoleUi.muted("No monitoring tab selected. Create a tab to begin."));
        ConsoleUi.gap(page, 8);
        ConsoleUi.ConsoleButton create = ConsoleUi.primary("New tab");
        create.addActionListener(e -> newTab.run());
        page.add(ConsoleUi.row(create));
        return wrap(page);
    }

    static JPanel quickActions(UiState state, String tab, String platform, Runnable retry, Runnable editConfig) {
        if (state == UiState.LOADING) {
            return loading("Quick Actions");
        }
        if (state == UiState.ERROR) {
            return error("Quick Actions", retry);
        }
        JPanel page = ConsoleUi.stack();
        page.add(section("Tab Configuration", ConsoleUi.kv(new String[][] {
                {"Tab", tab},
                {"Subsystem", "—"},
                {"Mission mode", "—"},
                {"Schedule", "—"},
                {"Input", "—"},
                {"File type", "—"},
                {"Dataset window", "—"},
                {"Data source", "—"},
                {"Models", "—"},
                {"Mission", platform}
        })));
        ConsoleUi.gap(page, 12);

        page.add(section(headingWithNote("Tab Snapshot", "(runtime status)"), ConsoleUi.kv(new String[][] {
                {"Health", "—"},
                {"Fusion score", "—"},
                {"Last file", "—"},
                {"Watch status", "—"},
                {"OBS limits", "—"},
                {"M-LLM logs", "—"}
        })));
        ConsoleUi.gap(page, 12);
        ConsoleUi.ConsoleButton export = ConsoleUi.button("Export Mission Report");
        export.setEnabled(false);
        page.add(ConsoleUi.row(export));
        ConsoleUi.gap(page, 12);

        JPanel controls = ConsoleUi.card();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(ConsoleUi.title("Monitoring Controls"));
        ConsoleUi.gap(controls, 8);
        ConsoleUi.ConsoleButton start = ConsoleUi.primary("Start Monitoring");
        ConsoleUi.ConsoleButton stop = ConsoleUi.button("Stop");
        ConsoleUi.ConsoleButton edit = ConsoleUi.button("Edit Config");
        ConsoleUi.ConsoleButton delete = ConsoleUi.danger("Delete Tab");
        start.setEnabled(false);
        stop.setEnabled(false);
        edit.setEnabled(false);
        delete.setEnabled(false);
        JPanel controlRow = new JPanel(new BorderLayout());
        controlRow.setOpaque(false);
        controlRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlRow.add(ConsoleUi.row(start, stop, edit), BorderLayout.WEST);
        controlRow.add(delete, BorderLayout.EAST);
        controls.add(controlRow);
        ConsoleUi.gap(controls, 8);
        JComboBox<String> mode = ConsoleUi.combo("nominal", "safe", "critical");
        mode.setEnabled(false);
        controls.add(ConsoleUi.row(ConsoleUi.muted("Mission mode"), mode, ConsoleUi.muted("Status: —")));
        page.add(controls);
        ConsoleUi.gap(page, 12);

        page.add(section("Monitoring Log", ConsoleUi.console("No monitoring log.")));
        ConsoleUi.gap(page, 12);

        page.add(section("Health Status", ConsoleUi.kv(new String[][] {
                {"State", "—"},
                {"Why", "N/A"},
                {"Fusion score", "N/A"},
                {"Threshold", "N/A"},
                {"Est. TTF", "N/A"},
                {"Forecast (next score)", "N/A"}
        })));
        ConsoleUi.gap(page, 12);

        page.add(section("Diagnostics", ConsoleUi.kv(new String[][] {
                {"Concept drift", "N/A"},
                {"Root cause (XAI)", "N/A"}
        })));
        ConsoleUi.gap(page, 12);

        JPanel trend = ConsoleUi.card();
        trend.setLayout(new BorderLayout());
        trend.add(ConsoleUi.title("Health Trend"), BorderLayout.NORTH);
        JLabel trendEmpty = ConsoleUi.muted("No health trend yet — start monitoring to populate");
        trendEmpty.setHorizontalAlignment(SwingConstants.CENTER);
        trendEmpty.setBorder(new EmptyBorder(48, 8, 48, 8));
        trend.add(trendEmpty, BorderLayout.CENTER);
        page.add(trend);
        ConsoleUi.gap(page, 12);

        DefaultTableModel alerts = ConsoleUi.emptyModel(
                "Time", "State", "Fusion", "Threshold", "Anomalies", "XAI");
        page.add(ConsoleUi.tableCard("Alert History", ConsoleUi.table(alerts), "No alerts yet"));
        return wrap(page);
    }

    static JPanel modelDevelopment(UiState state, String tab, String platform, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Model Development");
        }
        if (state == UiState.ERROR) {
            return error("Model Development", retry);
        }
        JPanel page = ConsoleUi.stack();
        ConsoleUi.ConsoleButton add = ConsoleUi.primary("+ Add Model");
        add.setEnabled(false);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);
        toolbar.add(add, BorderLayout.WEST);
        toolbar.add(ConsoleUi.muted(tab + " · " + platform), BorderLayout.EAST);
        page.add(toolbar);
        ConsoleUi.gap(page, 12);
        DefaultTableModel models = ConsoleUi.emptyModel("Model", "Status", "Parameters", "Select", "Remove");
        page.add(ConsoleUi.tableCard("Models", ConsoleUi.table(models), "No models added."));
        ConsoleUi.gap(page, 12);
        ConsoleUi.ConsoleButton trainSelected = ConsoleUi.primary("Train Selected");
        ConsoleUi.ConsoleButton trainAll = ConsoleUi.button("Train All");
        ConsoleUi.ConsoleButton edit = ConsoleUi.button("Edit Params");
        ConsoleUi.ConsoleButton save = ConsoleUi.button("Save");
        ConsoleUi.ConsoleButton load = ConsoleUi.button("Load");
        ConsoleUi.ConsoleButton trained = ConsoleUi.button("Trained Models");
        ConsoleUi.ConsoleButton metrics = ConsoleUi.button("Metrics");
        trainSelected.setEnabled(false);
        trainAll.setEnabled(false);
        edit.setEnabled(false);
        save.setEnabled(false);
        load.setEnabled(false);
        trained.setEnabled(false);
        metrics.setEnabled(false);
        page.add(ConsoleUi.row(trainSelected, trainAll, edit, save, load, trained, metrics));
        ConsoleUi.gap(page, 8);
        page.add(ConsoleUi.muted("Selected: —"));
        return wrap(page);
    }

    static JPanel analysisMl(UiState state, String tab, String platform, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Analysis / ML");
        }
        if (state == UiState.ERROR) {
            return error("Analysis / ML", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel monitor = ConsoleUi.card();
        monitor.setLayout(new BoxLayout(monitor, BoxLayout.Y_AXIS));
        monitor.add(ConsoleUi.title("Multi-Channel Data Monitoring"));
        ConsoleUi.gap(monitor, 10);
        monitor.add(ConsoleUi.formRow("Monitoring Mode", ConsoleUi.combo("Single Source", "Multi Source")));
        ConsoleUi.gap(monitor, 8);
        JTextField folder = ConsoleUi.field("No folder selected");
        folder.setEditable(false);
        ConsoleUi.ConsoleButton browse = ConsoleUi.button("Select Monitoring Folder...");
        browse.setEnabled(false);
        monitor.add(ConsoleUi.formRow("Monitor Folder", ConsoleUi.row(folder, browse)));
        ConsoleUi.gap(monitor, 8);
        monitor.add(ConsoleUi.row(
                ConsoleUi.check("Enable Auto Loading"),
                Box.createHorizontalGlue(),
                ConsoleUi.muted("Check Interval"),
                ConsoleUi.spinner(0, 0, 23), ConsoleUi.muted("h"),
                ConsoleUi.spinner(0, 0, 59), ConsoleUi.muted("m"),
                ConsoleUi.spinner(0, 0, 59), ConsoleUi.muted("s")));
        page.add(monitor);
        ConsoleUi.gap(page, 12);

        JPanel models = ConsoleUi.card();
        models.setLayout(new BoxLayout(models, BoxLayout.Y_AXIS));
        models.add(ConsoleUi.title("Anomaly Detection Model"));
        ConsoleUi.gap(models, 8);
        ConsoleUi.ConsoleButton selectAll = ConsoleUi.button("Select All");
        ConsoleUi.ConsoleButton clearAll = ConsoleUi.button("Clear All");
        selectAll.setEnabled(false);
        clearAll.setEnabled(false);
        models.add(ConsoleUi.row(selectAll, clearAll));
        ConsoleUi.gap(models, 8);
        String[] catalog = {
                "Isolation Forest",
                "Local Outlier Factor",
                "One-Class SVM",
                "Random Forest",
                "Incremental Isolation Forest (uses Isolation Forest)",
                "XGBoost",
                "Autoencoder"
        };
        JPanel catalogList = new JPanel();
        catalogList.setOpaque(true);
        catalogList.setBackground(BrandTheme.CARD);
        catalogList.setLayout(new BoxLayout(catalogList, BoxLayout.Y_AXIS));
        for (String name : catalog) {
            javax.swing.JCheckBox box = ConsoleUi.check(name);
            box.setEnabled(false);
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            catalogList.add(box);
        }
        JScrollPane catalogScroll = new JScrollPane(catalogList);
        catalogScroll.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        catalogScroll.getViewport().setBackground(BrandTheme.CARD);
        catalogScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        catalogScroll.setPreferredSize(new Dimension(100, 180));
        catalogScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        models.add(catalogScroll);
        ConsoleUi.gap(models, 8);
        models.add(ConsoleUi.muted("No models selected"));
        ConsoleUi.gap(models, 8);
        ConsoleUi.ConsoleButton configure = ConsoleUi.button("Configure Parameters");
        configure.setEnabled(false);
        configure.setAlignmentX(Component.LEFT_ALIGNMENT);
        configure.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        models.add(configure);
        ConsoleUi.gap(models, 8);
        ConsoleUi.ConsoleButton train = ConsoleUi.primary("Train");
        ConsoleUi.ConsoleButton save = ConsoleUi.button("Save");
        ConsoleUi.ConsoleButton load = ConsoleUi.button("Load");
        ConsoleUi.ConsoleButton recent = ConsoleUi.button("Recent...");
        train.setEnabled(false);
        save.setEnabled(false);
        load.setEnabled(false);
        recent.setEnabled(false);
        models.add(ConsoleUi.row(train, save, load, recent));
        page.add(models);
        ConsoleUi.gap(page, 12);

        JPanel prediction = ConsoleUi.card();
        prediction.setLayout(new BoxLayout(prediction, BoxLayout.Y_AXIS));
        prediction.add(ConsoleUi.title("Prediction"));
        ConsoleUi.gap(prediction, 8);
        JTextField file = ConsoleUi.field("No file selected");
        file.setEditable(false);
        ConsoleUi.ConsoleButton browseFile = ConsoleUi.button("Browse...");
        browseFile.setEnabled(false);
        prediction.add(ConsoleUi.row(ConsoleUi.muted("File"), file, browseFile));
        ConsoleUi.gap(prediction, 8);
        ConsoleUi.ConsoleButton testNew = ConsoleUi.primary("Test on New Data");
        ConsoleUi.ConsoleButton testTrain = ConsoleUi.button("Test on Training Data");
        testNew.setEnabled(false);
        testTrain.setEnabled(false);
        prediction.add(ConsoleUi.row(testNew, testTrain));
        page.add(prediction);
        ConsoleUi.gap(page, 12);

        JPanel auto = ConsoleUi.card();
        auto.setLayout(new BoxLayout(auto, BoxLayout.Y_AXIS));
        auto.add(ConsoleUi.title("Automatic Analysis"));
        ConsoleUi.gap(auto, 8);
        auto.add(ConsoleUi.row(
                ConsoleUi.check("Enable Auto Processing"),
                Box.createHorizontalGlue(),
                ConsoleUi.muted("Interval"),
                ConsoleUi.spinner(0, 0, 23), ConsoleUi.muted("h"),
                ConsoleUi.spinner(0, 0, 59), ConsoleUi.muted("m"),
                ConsoleUi.spinner(0, 0, 59), ConsoleUi.muted("s")));
        page.add(auto);
        ConsoleUi.gap(page, 12);

        JPanel training = ConsoleUi.card();
        training.setLayout(new BorderLayout(0, 8));
        training.add(ConsoleUi.title("Training Console"), BorderLayout.NORTH);
        training.add(ConsoleUi.console("Keras/training output appears here.."), BorderLayout.CENTER);
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        ConsoleUi.ConsoleButton clear = ConsoleUi.button("Clear");
        clear.setEnabled(false);
        south.add(ConsoleUi.row(clear));
        south.add(Box.createVerticalStrut(8));
        ConsoleUi.ConsoleButton metrics = ConsoleUi.primary("Model Metrics");
        ConsoleUi.ConsoleButton actionLog = ConsoleUi.button("Action Log");
        metrics.setEnabled(false);
        actionLog.setEnabled(false);
        south.add(ConsoleUi.row(metrics, actionLog));
        south.add(Box.createVerticalStrut(8));
        south.add(ConsoleUi.muted(tab + "  ·  " + platform));
        training.add(south, BorderLayout.SOUTH);
        page.add(training);
        return wrap(page);
    }

    static JPanel dataImport(UiState state, String tab, String platform, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Data Import");
        }
        if (state == UiState.ERROR) {
            return error("Data Import", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel controls = ConsoleUi.card();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(ConsoleUi.title("Monitoring Controls"));
        ConsoleUi.gap(controls, 8);
        ConsoleUi.ConsoleButton stop = ConsoleUi.button("Stop Monitoring and Exit");
        ConsoleUi.ConsoleButton clean = ConsoleUi.button("Clean Data");
        stop.setEnabled(false);
        clean.setEnabled(false);
        controls.add(ConsoleUi.row(stop, clean));
        page.add(controls);
        ConsoleUi.gap(page, 12);

        JPanel source = ConsoleUi.card();
        source.setLayout(new BoxLayout(source, BoxLayout.Y_AXIS));
        source.add(ConsoleUi.title("Data Source"));
        ConsoleUi.gap(source, 8);
        JTextField folder = ConsoleUi.field("No folder selected");
        folder.setEditable(false);
        ConsoleUi.ConsoleButton browse = ConsoleUi.button("Browse...");
        source.add(ConsoleUi.row(folder, browse));
        ConsoleUi.gap(source, 8);
        source.add(ConsoleUi.formRow("Type", ConsoleUi.combo("CSV", "Parquet", "JSON")));
        ConsoleUi.gap(source, 10);
        ConsoleUi.ConsoleButton load = ConsoleUi.primary("Load Data");
        load.setEnabled(false);
        load.setAlignmentX(Component.LEFT_ALIGNMENT);
        load.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        source.add(load);
        browse.addActionListener(e -> {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setFileSelectionMode(javax.swing.JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(page) == javax.swing.JFileChooser.APPROVE_OPTION) {
                folder.setText(chooser.getSelectedFile().getAbsolutePath());
                load.setEnabled(true);
            }
        });
        load.addActionListener(e -> javax.swing.JOptionPane.showMessageDialog(
                page,
                "Data import is a frontend placeholder. No backend is connected.",
                "H DIMENSION",
                javax.swing.JOptionPane.INFORMATION_MESSAGE));
        page.add(source);
        ConsoleUi.gap(page, 12);

        JPanel logs = ConsoleUi.card();
        logs.setLayout(new BoxLayout(logs, BoxLayout.Y_AXIS));
        logs.add(ConsoleUi.title("Mission / Event Logs"));
        ConsoleUi.gap(logs, 6);
        JLabel note = ConsoleUi.muted("Optional .log / .txt event messages (GMSEC-style). Analysis stays unavailable until a backend is connected.");
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        logs.add(note);
        ConsoleUi.gap(logs, 8);
        JTextField logFile = ConsoleUi.field("No log file selected");
        logFile.setEditable(false);
        logFile.setText("No log file selected");
        ConsoleUi.ConsoleButton browseLog = ConsoleUi.button("Browse...");
        ConsoleUi.ConsoleButton loadLogs = ConsoleUi.button("Load Logs");
        loadLogs.setEnabled(false);
        logs.add(ConsoleUi.row(ConsoleUi.muted("Log file"), logFile, browseLog, loadLogs));
        browseLog.addActionListener(e -> {
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            if (chooser.showOpenDialog(page) == javax.swing.JFileChooser.APPROVE_OPTION) {
                logFile.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        ConsoleUi.gap(logs, 8);
        DefaultTableModel logModel = ConsoleUi.emptyModel("Time", "Level", "Source", "Message");
        logs.add(ConsoleUi.scroll(ConsoleUi.table(logModel)));
        ConsoleUi.gap(logs, 6);
        logs.add(ConsoleUi.muted("Logs: none loaded"));
        page.add(logs);
        ConsoleUi.gap(page, 12);

        JPanel preview = ConsoleUi.card();
        preview.setLayout(new BorderLayout());
        preview.add(ConsoleUi.title("Data Preview"), BorderLayout.NORTH);
        JLabel noData = ConsoleUi.muted("No data loaded");
        noData.setHorizontalAlignment(SwingConstants.CENTER);
        noData.setBorder(new EmptyBorder(40, 8, 40, 8));
        preview.add(noData, BorderLayout.CENTER);
        page.add(preview);
        ConsoleUi.gap(page, 12);

        JPanel prep = ConsoleUi.card();
        prep.setLayout(new BoxLayout(prep, BoxLayout.Y_AXIS));
        prep.add(ConsoleUi.title("Advanced Preprocessing Options"));
        ConsoleUi.gap(prep, 8);
        prep.add(ConsoleUi.row(ConsoleUi.check("Normalize Data"), ConsoleUi.check("Remove Extreme Outliers")));
        ConsoleUi.gap(prep, 8);
        ConsoleUi.ConsoleButton preprocess = ConsoleUi.button("Preprocess Data");
        preprocess.setEnabled(false);
        preprocess.setAlignmentX(Component.LEFT_ALIGNMENT);
        preprocess.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        prep.add(preprocess);
        page.add(prep);
        ConsoleUi.gap(page, 12);

        JPanel basic = ConsoleUi.card();
        basic.setLayout(new BoxLayout(basic, BoxLayout.Y_AXIS));
        basic.add(ConsoleUi.title("Basic Configuration"));
        ConsoleUi.gap(basic, 8);
        JComboBox<String> ts = ConsoleUi.combo("—");
        ts.setEnabled(false);
        basic.add(ConsoleUi.formRow("Timestamp Column", ts));
        ConsoleUi.gap(basic, 8);
        basic.add(ConsoleUi.muted("Dataset Info: No data loaded  ·  " + tab + "  ·  " + platform));
        page.add(basic);
        return wrap(page);
    }

    static JPanel visualization(UiState state, String tab, String platform, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Visualization");
        }
        if (state == UiState.ERROR) {
            return error("Visualization", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel viz = ConsoleUi.card();
        viz.setLayout(new BoxLayout(viz, BoxLayout.Y_AXIS));
        viz.add(ConsoleUi.title("Data Visualization"));
        ConsoleUi.gap(viz, 10);
        JPanel controls = new JPanel(new GridLayout(1, 3, 12, 0));
        controls.setOpaque(false);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);
        controls.add(labeledCombo("Feature", "—"));
        controls.add(labeledCombo("Type", "Time Series with Anomalies", "Histogram", "Scatter"));
        controls.add(labeledCombo("Range", "All Data", "Last Hour", "Last Day"));
        viz.add(controls);
        ConsoleUi.gap(viz, 10);
        ConsoleUi.ConsoleButton generate = ConsoleUi.primary("Generate");
        ConsoleUi.ConsoleButton clear = ConsoleUi.button("Clear");
        ConsoleUi.ConsoleButton export = ConsoleUi.button("Export");
        generate.setEnabled(false);
        clear.setEnabled(false);
        export.setEnabled(false);
        javax.swing.JCheckBox highlight = ConsoleUi.check("Highlight Anomalies");
        highlight.setSelected(true);
        viz.add(ConsoleUi.row(
                highlight,
                ConsoleUi.check("Smooth Lines"),
                Box.createHorizontalGlue(),
                generate, clear, export));
        page.add(viz);
        ConsoleUi.gap(page, 12);

        JPanel compare = ConsoleUi.card();
        compare.setLayout(new BoxLayout(compare, BoxLayout.Y_AXIS));
        compare.add(ConsoleUi.title("Multi-Model Comparison"));
        ConsoleUi.gap(compare, 8);
        compare.add(ConsoleUi.muted("No models trained yet"));
        ConsoleUi.gap(compare, 8);
        ConsoleUi.ConsoleButton compareBtn = ConsoleUi.button("Compare Models");
        compareBtn.setEnabled(false);
        compare.add(ConsoleUi.row(
                ConsoleUi.muted("Comparison Type"),
                ConsoleUi.combo("Model Detection Counts", "Score Overlay", "Precision / Recall"),
                compareBtn));
        page.add(compare);
        ConsoleUi.gap(page, 12);

        JPanel canvas = ConsoleUi.card();
        canvas.setLayout(new BorderLayout(0, 8));
        canvas.add(ConsoleUi.title("Visualization"), BorderLayout.NORTH);
        JPanel plotWrap = new JPanel(new BorderLayout());
        plotWrap.setOpaque(false);
        JPanel toolbar = ConsoleUi.row(
                disabledTool("Home"),
                disabledTool("Back"),
                disabledTool("Forward"),
                disabledTool("Pan"),
                disabledTool("Zoom"),
                disabledTool("Configure"),
                disabledTool("Save"),
                ConsoleUi.muted("(t, V) = —"));
        plotWrap.add(toolbar, BorderLayout.NORTH);
        JPanel plot = new JPanel(new BorderLayout());
        plot.setBackground(BrandTheme.CARD_ALT);
        plot.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        plot.setPreferredSize(new Dimension(100, 280));
        JLabel plotEmpty = ConsoleUi.muted("No plot generated");
        plotEmpty.setHorizontalAlignment(SwingConstants.CENTER);
        plot.add(plotEmpty, BorderLayout.CENTER);
        plotWrap.add(plot, BorderLayout.CENTER);
        canvas.add(plotWrap, BorderLayout.CENTER);
        page.add(canvas);
        ConsoleUi.gap(page, 12);

        JPanel metrics = ConsoleUi.card();
        metrics.setLayout(new BoxLayout(metrics, BoxLayout.Y_AXIS));
        metrics.add(ConsoleUi.title("Model Metrics Visualization"));
        ConsoleUi.gap(metrics, 8);
        ConsoleUi.ConsoleButton plotMetrics = ConsoleUi.primary("Plot Metrics");
        plotMetrics.setEnabled(false);
        metrics.add(ConsoleUi.row(
                ConsoleUi.muted("Metric"),
                ConsoleUi.combo("Error Metrics", "Precision / Recall", "ROC"),
                ConsoleUi.muted("Plot"),
                ConsoleUi.combo("Line Plot", "Bar Chart", "Heatmap"),
                plotMetrics));
        ConsoleUi.gap(metrics, 8);
        metrics.add(ConsoleUi.muted(tab + "  ·  " + platform));
        page.add(metrics);
        return wrap(page);
    }

    static JPanel aiSatOps(UiState state, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("AI SatOps");
        }
        if (state == UiState.ERROR) {
            return error("AI SatOps", retry);
        }
        JPanel shell = ConsoleUi.panel();
        shell.setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setBackground(BrandTheme.CARD);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BrandTheme.BORDER));
        sidebar.setPreferredSize(new Dimension(240, 100));
        JPanel sideTop = new JPanel();
        sideTop.setOpaque(false);
        sideTop.setLayout(new BoxLayout(sideTop, BoxLayout.Y_AXIS));
        sideTop.setBorder(new EmptyBorder(12, 12, 8, 12));
        ConsoleUi.ConsoleButton neu = ConsoleUi.primary("New");
        neu.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField search = ConsoleUi.field("Search conversations...");
        search.setAlignmentX(Component.LEFT_ALIGNMENT);
        search.setPreferredSize(new Dimension(200, 32));
        search.setMinimumSize(new Dimension(180, 32));
        search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        sideTop.add(neu);
        sideTop.add(Box.createVerticalStrut(8));
        sideTop.add(search);
        sidebar.add(sideTop, BorderLayout.NORTH);
        JLabel noConv = ConsoleUi.muted("No conversations");
        noConv.setHorizontalAlignment(SwingConstants.CENTER);
        sidebar.add(noConv, BorderLayout.CENTER);
        ConsoleUi.ConsoleButton remove = ConsoleUi.button("Remove");
        ConsoleUi.ConsoleButton clearAll = ConsoleUi.button("Clear All");
        remove.setEnabled(false);
        clearAll.setEnabled(false);
        JPanel sideBottom = ConsoleUi.row(remove, clearAll);
        sideBottom.setBorder(new EmptyBorder(8, 12, 12, 12));
        sidebar.add(sideBottom, BorderLayout.SOUTH);

        JPanel main = ConsoleUi.panel();
        main.setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BrandTheme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BrandTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)));
        header.add(ConsoleUi.body("SatOps Agent   ·   —"), BorderLayout.WEST);
        header.add(ConsoleUi.muted("last update  —"), BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        JPanel chat = ConsoleUi.emptyState(
                "No messages yet",
                "Ask about the fleet after a backend is connected. This screen is a frontend shell only.");
        main.add(chat, BorderLayout.CENTER);

        JPanel composeWrap = new JPanel(new BorderLayout(0, 8));
        composeWrap.setBackground(BrandTheme.CARD);
        composeWrap.setBorder(new EmptyBorder(12, 16, 12, 16));
        JPanel compose = new JPanel(new BorderLayout(8, 0));
        compose.setOpaque(false);
        ConsoleUi.ConsoleButton attach = ConsoleUi.button("+");
        attach.setEnabled(false);
        JTextField ask = ConsoleUi.field("Ask about your fleet...");
        ConsoleUi.ConsoleButton send = ConsoleUi.primary("Ask");
        send.setEnabled(false);
        ask.getDocument().addDocumentListener(new SimpleDoc(() -> send.setEnabled(!ask.getText().isBlank())));
        send.addActionListener(e -> javax.swing.JOptionPane.showMessageDialog(
                shell,
                "AI SatOps is a frontend shell. No agent backend is connected.",
                "H DIMENSION",
                javax.swing.JOptionPane.INFORMATION_MESSAGE));
        compose.add(attach, BorderLayout.WEST);
        compose.add(ask, BorderLayout.CENTER);
        compose.add(send, BorderLayout.EAST);
        composeWrap.add(compose, BorderLayout.NORTH);
        ConsoleUi.ConsoleButton decisions = ConsoleUi.button("View Decisions");
        ConsoleUi.ConsoleButton analyze = ConsoleUi.button("Analyze Fleet");
        ConsoleUi.ConsoleButton rebuild = ConsoleUi.button("Rebuild Knowledge");
        decisions.setEnabled(false);
        analyze.setEnabled(false);
        rebuild.setEnabled(false);
        composeWrap.add(ConsoleUi.row(decisions, analyze, rebuild), BorderLayout.CENTER);

        DefaultTableModel drafts = ConsoleUi.emptyModel(
                "ID", "Kind", "Tab", "Severity", "Message", "Reasoning", "Created", "Action");
        JPanel draftCard = new JPanel(new BorderLayout(0, 8));
        draftCard.setOpaque(false);
        draftCard.add(ConsoleUi.scroll(ConsoleUi.table(drafts)), BorderLayout.CENTER);
        ConsoleUi.ConsoleButton refresh = ConsoleUi.button("Refresh Drafts");
        ConsoleUi.ConsoleButton approve = ConsoleUi.button("Approve All");
        ConsoleUi.ConsoleButton reject = ConsoleUi.button("Reject All");
        refresh.setEnabled(false);
        approve.setEnabled(false);
        reject.setEnabled(false);
        JPanel draftSouth = new JPanel(new BorderLayout());
        draftSouth.setOpaque(false);
        draftSouth.add(ConsoleUi.muted("No draft alerts"), BorderLayout.WEST);
        draftSouth.add(ConsoleUi.row(refresh, approve, reject), BorderLayout.EAST);
        draftCard.add(draftSouth, BorderLayout.SOUTH);
        composeWrap.add(draftCard, BorderLayout.SOUTH);
        main.add(composeWrap, BorderLayout.SOUTH);

        shell.add(sidebar, BorderLayout.WEST);
        shell.add(main, BorderLayout.CENTER);
        return shell;
    }

    static JPanel reports(UiState state, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Reports");
        }
        if (state == UiState.ERROR) {
            return error("Reports", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel toolbar = ConsoleUi.card();
        toolbar.setLayout(new BorderLayout(12, 0));
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        toolbar.add(ConsoleUi.body("reports/  ·  0 files"), BorderLayout.WEST);
        JTextField search = ConsoleUi.field("Search reports...");
        search.setPreferredSize(new Dimension(230, 32));
        ConsoleUi.ConsoleButton sort = ConsoleUi.button("Sort");
        ConsoleUi.ConsoleButton refresh = ConsoleUi.button("Refresh");
        ConsoleUi.ConsoleButton open = ConsoleUi.button("Open folder");
        open.setEnabled(false);
        sort.addActionListener(e -> {
            javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
            menu.setBackground(BrandTheme.CARD);
            menu.add("Newest first");
            menu.add("Oldest first");
            menu.addSeparator();
            menu.add("Largest first");
            menu.add("Smallest first");
            menu.addSeparator();
            menu.add("Criticals on top");
            menu.add("Criticals at bottom");
            menu.show(sort, 0, sort.getHeight());
        });
        toolbar.add(ConsoleUi.row(search, sort, refresh, open), BorderLayout.EAST);
        page.add(toolbar);
        ConsoleUi.gap(page, 8);
        page.add(ConsoleUi.muted("Newest files first — including automatically generated Auto / Fleet / Mission reports."));
        ConsoleUi.gap(page, 12);
        DefaultTableModel model = ConsoleUi.emptyModel("Name", "Kind", "Type", "Size", "Modified");
        page.add(ConsoleUi.tableCard("Reports", ConsoleUi.table(model), "No reports"));
        return wrap(page);
    }

    static JPanel activity(UiState state, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Activity and Log");
        }
        if (state == UiState.ERROR) {
            return error("Activity and Log", retry);
        }
        JPanel page = ConsoleUi.stack();
        JPanel controls = ConsoleUi.card();
        controls.setLayout(new BorderLayout(8, 0));
        controls.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        JTextField search = ConsoleUi.field("Search time, action, or details...");
        search.setPreferredSize(new Dimension(280, 32));
        JComboBox<String> levels = ConsoleUi.combo("All levels", "INFO", "WARNING", "ERROR");
        ConsoleUi.ConsoleButton refresh = ConsoleUi.button("Refresh");
        controls.add(ConsoleUi.row(search, levels, refresh), BorderLayout.EAST);
        page.add(controls);
        ConsoleUi.gap(page, 12);
        DefaultTableModel model = ConsoleUi.emptyModel("Time", "Level", "Action", "Details");
        page.add(ConsoleUi.tableCard("Activity log", ConsoleUi.table(model), "No activity yet"));
        return wrap(page);
    }

    static JPanel administration(UiState state, Runnable retry) {
        if (state == UiState.LOADING) {
            return loading("Administration");
        }
        if (state == UiState.ERROR) {
            return error("Administration", retry);
        }
        JPanel page = ConsoleUi.stack();
        DefaultTableModel users = ConsoleUi.emptyModel("#", "Username", "Role", "Email", "Actions");
        JPanel userCard = ConsoleUi.card();
        userCard.setLayout(new BorderLayout(0, 10));
        userCard.add(ConsoleUi.title("User Management"), BorderLayout.NORTH);
        JPanel userBody = new JPanel(new BorderLayout());
        userBody.setOpaque(false);
        userBody.add(ConsoleUi.scroll(ConsoleUi.table(users)), BorderLayout.CENTER);
        JLabel noUsers = ConsoleUi.muted("No users loaded.");
        noUsers.setHorizontalAlignment(SwingConstants.CENTER);
        noUsers.setBorder(new EmptyBorder(12, 8, 8, 8));
        userBody.add(noUsers, BorderLayout.SOUTH);
        userCard.add(userBody, BorderLayout.CENTER);
        ConsoleUi.ConsoleButton addUser = ConsoleUi.success("Add User");
        addUser.setEnabled(false);
        userCard.add(ConsoleUi.row(
                ConsoleUi.field("Username"),
                ConsoleUi.password("Password"),
                ConsoleUi.field("Email"),
                ConsoleUi.combo("admin", "operator", "viewer"),
                addUser), BorderLayout.SOUTH);
        page.add(userCard);
        ConsoleUi.gap(page, 12);

        JPanel security = ConsoleUi.card();
        security.setLayout(new BoxLayout(security, BoxLayout.Y_AXIS));
        security.add(ConsoleUi.title("Security Settings"));
        ConsoleUi.gap(security, 8);
        JComboBox<String> lock = ConsoleUi.combo("5 minutes", "15 minutes", "30 minutes", "1 hour");
        lock.setSelectedItem("15 minutes");
        ConsoleUi.ConsoleButton applyLock = ConsoleUi.success("Apply Lock Timer Settings");
        applyLock.setEnabled(false);
        JPanel lockRow = new JPanel(new BorderLayout());
        lockRow.setOpaque(false);
        lockRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        lockRow.add(ConsoleUi.row(ConsoleUi.muted("Set Auto-Lock"), lock), BorderLayout.WEST);
        lockRow.add(applyLock, BorderLayout.EAST);
        security.add(lockRow);
        ConsoleUi.gap(security, 8);
        security.add(ConsoleUi.muted("Note: The auto-lock timer protects your data by requiring re-authentication after inactivity."));
        page.add(security);
        ConsoleUi.gap(page, 12);

        JPanel email = ConsoleUi.card();
        email.setLayout(new BoxLayout(email, BoxLayout.Y_AXIS));
        email.add(headingWithNote("Email Configuration", "(for Alert Notifications)"));
        ConsoleUi.gap(email, 8);
        JPanel emailGrid = new JPanel(new GridLayout(2, 2, 10, 8));
        emailGrid.setOpaque(false);
        emailGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailGrid.add(ConsoleUi.field("SMTP Server"));
        emailGrid.add(ConsoleUi.field("SMTP Port"));
        emailGrid.add(ConsoleUi.field("Username"));
        emailGrid.add(ConsoleUi.password("Password"));
        email.add(emailGrid);
        ConsoleUi.gap(email, 8);
        JTextField from = ConsoleUi.field("From Email");
        from.setAlignmentX(Component.LEFT_ALIGNMENT);
        from.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        email.add(from);
        ConsoleUi.gap(email, 8);
        ConsoleUi.ConsoleButton testMail = ConsoleUi.button("Test Email Configuration");
        ConsoleUi.ConsoleButton saveMail = ConsoleUi.success("Save Email Configuration");
        testMail.setEnabled(false);
        saveMail.setEnabled(false);
        email.add(ConsoleUi.row(testMail, saveMail));
        ConsoleUi.gap(email, 6);
        email.add(ConsoleUi.muted("Note: Email alerts will be sent from custom monitoring tabs when enabled. Configure SMTP settings here."));
        page.add(email);
        return wrap(page);
    }

    static JPanel notificationsEmpty() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BrandTheme.CARD);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setPreferredSize(new Dimension(320, 180));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(ConsoleUi.title("Notifications"), BorderLayout.WEST);
        ConsoleUi.ConsoleButton mark = ConsoleUi.button("Mark all read");
        mark.setEnabled(false);
        head.add(mark, BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);
        JLabel empty = ConsoleUi.muted("No notifications");
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(empty, BorderLayout.CENTER);
        return p;
    }

    private static JPanel section(String heading, Component body) {
        return section(ConsoleUi.title(heading), body);
    }

    private static JPanel section(Component heading, Component body) {
        JPanel card = ConsoleUi.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(heading, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private static JPanel headingWithNote(String heading, String note) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);
        row.add(ConsoleUi.title(heading));
        row.add(ConsoleUi.muted(note));
        return row;
    }

    private static JPanel statusBlock(String label, String value) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.add(ConsoleUi.muted(label));
        block.add(Box.createVerticalStrut(4));
        JLabel strong = new JLabel(value);
        strong.setFont(BrandTheme.semiBold(16f));
        strong.setForeground(BrandTheme.FG_MUTED);
        block.add(strong);
        return block;
    }

    private static JPanel metricCard(String label, String value, String note) {
        JPanel card = ConsoleUi.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(ConsoleUi.muted(label));
        card.add(Box.createVerticalStrut(6));
        JLabel strong = new JLabel(value);
        strong.setFont(BrandTheme.semiBold(20f));
        strong.setForeground(BrandTheme.FG_MUTED);
        card.add(strong);
        card.add(Box.createVerticalStrut(4));
        card.add(ConsoleUi.muted(note));
        return card;
    }

    private static JPanel emptyChart(String title, String unit) {
        JPanel card = ConsoleUi.card();
        card.setLayout(new BorderLayout(0, 8));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(ConsoleUi.title(title + "  " + unit), BorderLayout.WEST);
        head.add(ConsoleUi.muted("Measured"), BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        JPanel plot = new JPanel(new BorderLayout());
        plot.setBackground(BrandTheme.CARD_ALT);
        plot.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        plot.setPreferredSize(new Dimension(100, 150));
        JLabel empty = ConsoleUi.muted("No telemetry");
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        plot.add(empty, BorderLayout.CENTER);
        card.add(plot, BorderLayout.CENTER);
        return card;
    }

    private static JPanel metric(String label, String value, Color color) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(ConsoleUi.muted(label));
        JLabel v = new JLabel(value);
        v.setFont(BrandTheme.semiBold(16f));
        v.setForeground(color);
        p.add(v);
        return p;
    }

    private static ConsoleUi.ConsoleButton disabledTool(String label) {
        ConsoleUi.ConsoleButton button = ConsoleUi.button(label);
        button.setEnabled(false);
        return button;
    }

    private static JPanel labeledCombo(String label, String... items) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(ConsoleUi.muted(label), BorderLayout.NORTH);
        JComboBox<String> combo = ConsoleUi.combo(items);
        if (items.length == 1) {
            combo.setEnabled(false);
        }
        p.add(combo, BorderLayout.CENTER);
        return p;
    }

    private static JPanel wrap(JPanel page) {
        JPanel host = ConsoleUi.panel();
        host.setLayout(new BorderLayout());
        host.add(ConsoleUi.pageScroll(page), BorderLayout.CENTER);
        return host;
    }

    private static final class SkeletonBar extends JPanel {
        private final float widthFactor;

        SkeletonBar(float widthFactor) {
            this.widthFactor = widthFactor;
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
            setPreferredSize(new Dimension(100, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BrandTheme.SECONDARY);
            int w = Math.max(40, Math.round(getWidth() * widthFactor));
            g2.fillRoundRect(0, 0, w, getHeight(), 8, 8);
            g2.dispose();
        }
    }

    private static final class SimpleDoc implements javax.swing.event.DocumentListener {
        private final Runnable onChange;

        SimpleDoc(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }
    }
}
