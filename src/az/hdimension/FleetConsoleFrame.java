package az.hdimension;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

final class FleetConsoleFrame extends JFrame {
    private static final String[] NAV = {
            "Fleet", "Monitoring", "AI SatOps", "Reports", "Activity and Log", "Administration"
    };
    private static final String[] PAGES = {
            "Quick Actions", "Model Development", "Analysis / ML", "Data Import", "Visualization"
    };

    private final List<String> missions = new ArrayList<>();
    private final List<String> tabs = new ArrayList<>();
    private String currentMission;
    private final JPanel missionControl = new JPanel(new BorderLayout());
    private String currentNav = "Fleet";
    private String currentPage = "Quick Actions";
    private String currentTab;
    private ConsoleScreens.UiState uiState = ConsoleScreens.UiState.EMPTY;

    private final JPanel workspace = ConsoleUi.panel();
    private final JPanel contentHost = ConsoleUi.panel();
    private final JPanel missionPane = new JPanel(new BorderLayout());
    private final JPanel tabList = new JPanel();
    private final JLabel statusLeft = new JLabel();
    private final JComboBox<String> uiStateSelect = ConsoleUi.combo("Empty", "Loading", "Error");

    FleetConsoleFrame() {
        super("H DIMENSION");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 760));
        setPreferredSize(new Dimension(1600, 960));
        getContentPane().setBackground(BrandTheme.BG);
        setLayout(new BorderLayout());
        try {
            var iconUrl = FleetConsoleFrame.class.getResource("/icon.png");
            if (iconUrl != null) {
                Image icon = ImageIO.read(iconUrl);
                if (icon != null) {
                    setIconImage(icon);
                }
            }
        } catch (IOException ignored) {
            // Window still opens without an icon.
        }

        add(buildTopBar(), BorderLayout.NORTH);
        workspace.setLayout(new BorderLayout(16, 0));
        workspace.setBorder(new EmptyBorder(18, 20, 18, 20));
        missionPane.setBackground(BrandTheme.CARD);
        missionPane.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        missionPane.setPreferredSize(new Dimension(220, 100));
        missionPane.add(buildMissionHeader(), BorderLayout.NORTH);
        tabList.setOpaque(false);
        tabList.setLayout(new BoxLayout(tabList, BoxLayout.Y_AXIS));
        JScrollPane tabScroll = new JScrollPane(tabList);
        tabScroll.setBorder(null);
        tabScroll.getViewport().setBackground(BrandTheme.CARD);
        missionPane.add(tabScroll, BorderLayout.CENTER);
        contentHost.setLayout(new BorderLayout());
        workspace.add(missionPane, BorderLayout.WEST);
        workspace.add(contentHost, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        refreshTabs();
        showNav("Fleet");
        pack();
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                getContentPane().requestFocusInWindow();
            }
        });
        getContentPane().setFocusable(true);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setBackground(BrandTheme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BrandTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)));
        bar.setPreferredSize(new Dimension(100, 64));

        missionControl.setOpaque(false);
        missionControl.setAlignmentY(CENTER_ALIGNMENT);
        refreshMissionControl();
        bar.add(missionControl);
        bar.add(Box.createHorizontalStrut(18));
        for (String item : NAV) {
            bar.add(new NavButton(item));
        }
        bar.add(Box.createHorizontalGlue());
        JTextField search = ConsoleUi.field("Search missions or parameters");
        search.setColumns(18);
        search.setText("Search missions or parameters");
        search.setForeground(BrandTheme.FG_MUTED);
        search.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        search.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if ("Search missions or parameters".equals(search.getText())) {
                    search.setText("");
                    search.setForeground(BrandTheme.FG);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (search.getText().isBlank()) {
                    search.setText("Search missions or parameters");
                    search.setForeground(BrandTheme.FG_MUTED);
                }
            }
        });
        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(BrandTheme.INPUT);
        searchWrap.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER));
        searchWrap.setPreferredSize(new Dimension(230, 34));
        searchWrap.setMinimumSize(new Dimension(230, 34));
        searchWrap.setMaximumSize(new Dimension(230, 34));
        searchWrap.add(search, BorderLayout.CENTER);
        bar.add(searchWrap);
        bar.add(Box.createHorizontalStrut(8));
        ConsoleUi.ConsoleButton alerts = ConsoleUi.button("Alerts");
        alerts.addActionListener(e -> showNotifications());
        bar.add(alerts);
        bar.add(Box.createHorizontalStrut(8));
        ConsoleUi.ConsoleButton profile = ConsoleUi.button("OP");
        profile.addActionListener(e -> showProfileMenu(profile));
        bar.add(profile);
        return bar;
    }

    private JPanel buildMissionHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BrandTheme.CARD);
        header.setBorder(new EmptyBorder(12, 12, 8, 12));
        ConsoleUi.ConsoleButton neu = ConsoleUi.button("New tab");
        neu.addActionListener(e -> openNewTab());
        header.add(neu, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BrandTheme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BrandTheme.BORDER),
                new EmptyBorder(8, 16, 8, 16)));
        statusLeft.setFont(BrandTheme.regular(11f));
        statusLeft.setForeground(BrandTheme.FG_MUTED);
        bar.add(statusLeft, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(ConsoleUi.muted("UI state"));
        uiStateSelect.setPreferredSize(new Dimension(110, 26));
        uiStateSelect.setMinimumSize(new Dimension(110, 26));
        uiStateSelect.setMaximumSize(new Dimension(120, 28));
        uiStateSelect.addActionListener(e -> {
            String value = String.valueOf(uiStateSelect.getSelectedItem());
            uiState = switch (value) {
                case "Loading" -> ConsoleScreens.UiState.LOADING;
                case "Error" -> ConsoleScreens.UiState.ERROR;
                default -> ConsoleScreens.UiState.EMPTY;
            };
            refreshContent();
        });
        right.add(uiStateSelect);
        right.add(ConsoleUi.muted("UTC"));
        bar.add(right, BorderLayout.EAST);
        updateStatus();
        return bar;
    }

    private void showNav(String name) {
        currentNav = name;
        boolean monitoring = "Monitoring".equals(name);
        missionPane.setVisible(monitoring);
        refreshContent();
        repaint();
    }

    private void refreshContent() {
        contentHost.removeAll();
        Runnable retry = () -> {
            uiState = ConsoleScreens.UiState.EMPTY;
            uiStateSelect.setSelectedItem("Empty");
            refreshContent();
        };
        JPanel view = switch (currentNav) {
            case "Monitoring" -> monitoringView(retry);
            case "AI SatOps" -> ConsoleScreens.aiSatOps(uiState, retry);
            case "Reports" -> ConsoleScreens.reports(uiState, retry);
            case "Activity and Log" -> ConsoleScreens.activity(uiState, retry);
            case "Administration" -> ConsoleScreens.administration(uiState, retry);
            default -> ConsoleScreens.fleet(uiState, tabs, currentMission, retry, this::addMission);
        };
        contentHost.add(view, BorderLayout.CENTER);
        contentHost.revalidate();
        contentHost.repaint();
        updateStatus();
    }

    private JPanel monitoringView(Runnable retry) {
        if (currentTab == null) {
            return ConsoleScreens.monitoringEmpty(uiState, retry, this::openNewTab);
        }
        return switch (currentPage) {
            case "Model Development" -> ConsoleScreens.modelDevelopment(uiState, currentTab, missionLabel(), retry);
            case "Analysis / ML" -> ConsoleScreens.analysisMl(uiState, currentTab, missionLabel(), retry);
            case "Data Import" -> ConsoleScreens.dataImport(uiState, currentTab, missionLabel(), retry);
            case "Visualization" -> ConsoleScreens.visualization(uiState, currentTab, missionLabel(), retry);
            default -> ConsoleScreens.quickActions(uiState, currentTab, missionLabel(), retry, this::openNewTab);
        };
    }

    private void refreshTabs() {
        tabList.removeAll();
        if (tabs.isEmpty()) {
            JLabel empty = ConsoleUi.muted("No monitoring tabs");
            empty.setBorder(new EmptyBorder(16, 12, 16, 12));
            empty.setAlignmentX(LEFT_ALIGNMENT);
            tabList.add(empty);
        } else {
            for (String tab : tabs) {
                tabList.add(tabBlock(tab));
            }
        }
        tabList.revalidate();
        tabList.repaint();
    }

    private JPanel tabBlock(String tab) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setAlignmentX(LEFT_ALIGNMENT);
        JLabel name = new JLabel(tab);
        name.setFont(BrandTheme.medium(12f));
        name.setForeground(BrandTheme.FG);
        name.setBorder(new EmptyBorder(10, 12, 6, 12));
        name.setAlignmentX(LEFT_ALIGNMENT);
        block.add(name);
        boolean selected = tab.equals(currentTab);
        if (!selected) {
            name.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            name.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    currentTab = tab;
                    currentPage = "Quick Actions";
                    showNav("Monitoring");
                    refreshTabs();
                }
            });
        }
        if (selected) {
            for (String page : PAGES) {
                JLabel pageLabel = new JLabel(page);
                boolean active = page.equals(currentPage);
                pageLabel.setFont(active ? BrandTheme.medium(12f) : BrandTheme.regular(12f));
                pageLabel.setForeground(active ? BrandTheme.FG : BrandTheme.FG_MUTED);
                pageLabel.setBorder(new EmptyBorder(6, 12, 6, 12));
                pageLabel.setAlignmentX(LEFT_ALIGNMENT);
                pageLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                pageLabel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        currentPage = page;
                        refreshContent();
                        refreshTabs();
                    }
                });
                block.add(pageLabel);
            }
        }
        return block;
    }

    private void openNewTab() {
        NewTabDialog dialog = new NewTabDialog(this);
        dialog.setVisible(true);
        String created = dialog.createdTitle();
        if (created != null && !created.isBlank()) {
            tabs.add(created);
            currentTab = created;
            currentPage = "Quick Actions";
            showNav("Monitoring");
            refreshTabs();
        }
    }

    private void refreshMissionControl() {
        missionControl.removeAll();
        if (missions.isEmpty()) {
            ConsoleUi.ConsoleButton add = ConsoleUi.button("Add mission");
            add.addActionListener(e -> addMission());
            missionControl.add(add, BorderLayout.CENTER);
            missionControl.setPreferredSize(new Dimension(128, 34));
            missionControl.setMinimumSize(new Dimension(128, 34));
            missionControl.setMaximumSize(new Dimension(160, 36));
        } else {
            MissionSwitcher switcher = new MissionSwitcher();
            missionControl.add(switcher, BorderLayout.CENTER);
            missionControl.setPreferredSize(switcher.getPreferredSize());
            missionControl.setMinimumSize(switcher.getMinimumSize());
            missionControl.setMaximumSize(switcher.getMaximumSize());
        }
        missionControl.revalidate();
        missionControl.repaint();
    }

    private void showMissionMenu() {
        if (missions.isEmpty()) {
            addMission();
            return;
        }
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(BrandTheme.CARD);
        for (String mission : missions) {
            var item = menu.add(mission);
            item.addActionListener(e -> selectMission(mission));
        }
        menu.addSeparator();
        var add = menu.add("Add+");
        add.addActionListener(e -> addMission());
        menu.show(missionControl, 0, missionControl.getHeight() + 6);
    }

    private void selectMission(String mission) {
        currentMission = mission;
        refreshMissionControl();
        updateStatus();
        refreshContent();
    }

    private void addMission() {
        String name = JOptionPane.showInputDialog(this, "Mission name", "Add mission", JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        name = name.trim();
        if (name.isEmpty()) {
            return;
        }
        if (!missions.contains(name)) {
            missions.add(name);
        }
        selectMission(name);
    }

    private String missionLabel() {
        return currentMission == null || currentMission.isBlank() ? "No mission" : currentMission;
    }

    private void showNotifications() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(BrandTheme.CARD);
        menu.add(ConsoleScreens.notificationsEmpty());
        var viewAll = menu.add("View all in Activity and Log");
        viewAll.addActionListener(e -> showNav("Activity and Log"));
        menu.show(getContentPane(), getWidth() - 380, 64);
    }

    private void showProfileMenu(ConsoleUi.ConsoleButton anchor) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(BrandTheme.CARD);
        menu.add("Missions").addActionListener(e -> showMissionMenu());
        menu.add("Account settings").addActionListener(e -> info("Account settings are unavailable until a backend is connected."));
        menu.add("Profile").addActionListener(e -> info("No operator profile is loaded."));
        menu.add("Preferences").addActionListener(e -> info("Preferences stay local to this console."));
        menu.add("Getting started").addActionListener(e -> info("Add a mission, open Monitoring, then create a tab."));
        menu.addSeparator();
        menu.add("Log out").addActionListener(e -> dispose());
        menu.show(anchor, 0, anchor.getHeight());
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "H DIMENSION", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStatus() {
        statusLeft.setText("Disconnected  ·  Backend not connected");
    }

    private final class MissionSwitcher extends JPanel {
        private boolean hover;

        MissionSwitcher() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(4, 8, 4, 8));
            String label = missionLabel();
            int width = Math.min(240, Math.max(120, 28 + label.length() * 11));
            setPreferredSize(new Dimension(width, 36));
            setMinimumSize(new Dimension(120, 36));
            setMaximumSize(new Dimension(240, 36));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showMissionMenu();
                }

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
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover) {
                g2.setColor(BrandTheme.SECONDARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.setFont(BrandTheme.semiBold(18f));
            g2.setColor(BrandTheme.FG);
            String label = missionLabel();
            var metrics = g2.getFontMetrics();
            int textY = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.drawString(label, 8, textY);
            int chevronX = 8 + metrics.stringWidth(label) + 10;
            int chevronY = getHeight() / 2 - 1;
            g2.setColor(BrandTheme.FG_MUTED);
            g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.drawLine(chevronX, chevronY - 2, chevronX + 5, chevronY + 3);
            g2.drawLine(chevronX + 5, chevronY + 3, chevronX + 10, chevronY - 2);
            g2.dispose();
        }
    }

    private final class NavButton extends JLabel {
        private final String name;
        private boolean hover;

        NavButton(String name) {
            super(name, SwingConstants.CENTER);
            this.name = name;
            setFont(BrandTheme.medium(13f));
            setForeground(BrandTheme.FG_MUTED);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 10, 8, 10));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showNav(name);
                }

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
        protected void paintComponent(Graphics g) {
            boolean active = name.equals(currentNav);
            setForeground(active || hover ? BrandTheme.FG : BrandTheme.FG_MUTED);
            super.paintComponent(g);
            if (active) {
                g.setColor(BrandTheme.PRIMARY);
                g.fillRect(8, getHeight() - 3, getWidth() - 16, 2);
            }
        }
    }
}
