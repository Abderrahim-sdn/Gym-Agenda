package View;

import Controller.MainController;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainFrame extends JFrame {

    private final MainController controller;
    private MonthlyPanel monthlyPanel;
    private final String username;
    private StatusBar statusBar;

    public MainFrame(MainController controller, ListPanel listPanel, CalenderPanel calendarPanel, String username) {
        this.controller = controller;
        this.username = username;
        initUI(listPanel, calendarPanel);
    }

    private void initUI(ListPanel listPanel, CalenderPanel calendarPanel) {
        // Window configuration
        setTitle("GYM Agenda - Page Principale");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ImageIcon icon = new ImageIcon(getClass().getResource("/agenda.png"));
        if (icon != null) setIconImage(icon.getImage());

        // Top panel with date
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.FRENCH);
        JLabel dateLabel = new JLabel(currentDate.format(formatter));
        dateLabel.setFont(new Font("Arial", Font.BOLD, 16));
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(dateLabel, BorderLayout.CENTER);

        // Display username with collaboration indicator
        if (username != null && !username.isEmpty()) {
            JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

            JLabel userLabel = new JLabel("User: " + username);
            userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            userLabel.setForeground(new Color(0xC34141));
            userPanel.add(userLabel);

            // Active users button
            JButton activeUsersBtn = new JButton("👥 Active Users");
            activeUsersBtn.setFont(new Font("Arial", Font.PLAIN, 11));
            activeUsersBtn.setFocusPainted(false);
            activeUsersBtn.addActionListener(e -> showActiveUsers());
            userPanel.add(activeUsersBtn);

            topPanel.add(userPanel, BorderLayout.EAST);
        }

        add(topPanel, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Liste", listPanel);
        tabs.addTab("Hebdomadaire", calendarPanel);

        // Create monthly panel with controller
        monthlyPanel = new MonthlyPanel();
        monthlyPanel.setController(controller);
        tabs.addTab("Mensuel", monthlyPanel);

        add(tabs, BorderLayout.CENTER);

        // Toolbar
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        JButton newEventBtn = new JButton("Nouvel Événement");
        newEventBtn.setBackground(new Color(0xC34141));
        newEventBtn.setForeground(Color.WHITE);
        newEventBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        newEventBtn.setFocusPainted(false);
        newEventBtn.addActionListener(e -> controller.openEventDialog());

        JButton searchBtn = new JButton("Rechercher");
        searchBtn.setBackground(new Color(70, 130, 180));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        searchBtn.setFocusPainted(false);
        searchBtn.addActionListener(e -> openSearchDialog());

        JButton activityBtn = new JButton("Recent Activity");
        activityBtn.setBackground(new Color(100, 180, 100));
        activityBtn.setForeground(Color.WHITE);
        activityBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        activityBtn.setFocusPainted(false);
        activityBtn.addActionListener(e -> {
            if (statusBar != null) {
                statusBar.showRecentActivity();
            }
        });



        toolbar.add(newEventBtn);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(searchBtn);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(activityBtn);

        JPanel southPanel = new JPanel(new BorderLayout());

        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbarPanel.add(toolbar);
        southPanel.add(toolbarPanel, BorderLayout.NORTH);

        // Add status bar
        statusBar = new StatusBar();
        southPanel.add(statusBar, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        // Setup keyboard shortcuts (still keep them, just not in menu bar)
        setupKeyboardShortcuts();
    }

    /**
     * Setup keyboard shortcuts without menu bar
     */
    private void setupKeyboardShortcuts() {
        // Get the root pane's input map
        JRootPane rootPane = getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        // Ctrl+N for new event
        inputMap.put(KeyStroke.getKeyStroke("control N"), "newEvent");
        actionMap.put("newEvent", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.openEventDialog();
            }
        });

        // Ctrl+S for save
        inputMap.put(KeyStroke.getKeyStroke("control S"), "saveEvents");
        actionMap.put("saveEvents", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.saveEvents();
                if (statusBar != null) {
                    statusBar.setSuccessStatus("Events saved successfully");
                }
            }
        });

        // Ctrl+F for search
        inputMap.put(KeyStroke.getKeyStroke("control F"), "search");
        actionMap.put("search", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                openSearchDialog();
            }
        });

        // F5 for refresh
        inputMap.put(KeyStroke.getKeyStroke("F5"), "refresh");
        actionMap.put("refresh", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                controller.updateEvent();
            }
        });

        // Ctrl+Q for quit
        inputMap.put(KeyStroke.getKeyStroke("control Q"), "quit");
        actionMap.put("quit", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this,
                        "Êtes-vous sûr de vouloir quitter?",
                        "Confirmer la sortie",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    private void showActiveUsers() {
        if (controller.getCollaborationManager() == null) return;

        java.util.List<String> activeUsers = controller.getCollaborationManager().getActiveUsers();

        JDialog dialog = new JDialog(this, "Active Users", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(300, 250);
        dialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Currently Active Users:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));

        if (activeUsers.isEmpty()) {
            JLabel noUsersLabel = new JLabel("No other users are currently active");
            noUsersLabel.setForeground(Color.GRAY);
            noUsersLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(noUsersLabel);
        } else {
            for (String user : activeUsers) {
                JLabel userLabel = new JLabel("• " + user);
                userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                if (user.equals(username)) {
                    userLabel.setText("• " + user + " (you)");
                    userLabel.setForeground(new Color(0xC34141));
                }

                contentPanel.add(userLabel);
                contentPanel.add(Box.createVerticalStrut(5));
            }
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void openSearchDialog() {
        JDialog searchDialog = new JDialog(this, "Rechercher un événement", true);
        searchDialog.setLayout(new BorderLayout(10, 10));
        searchDialog.setSize(500, 200);
        searchDialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        contentPanel.add(new JLabel("Rechercher par:"));

        String[] searchOptions = {"Titre", "Coach", "Date"};
        JComboBox<String> searchTypeCombo = new JComboBox<>(searchOptions);
        contentPanel.add(searchTypeCombo);

        contentPanel.add(new JLabel("Terme de recherche:"));
        JTextField searchField = new JTextField();
        contentPanel.add(searchField);

        searchDialog.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton searchButton = new JButton("Rechercher");
        searchButton.setBackground(new Color(0xC34141));
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> {
            String searchType = (String) searchTypeCombo.getSelectedItem();
            String searchTerm = searchField.getText().trim();

            if (searchTerm.isEmpty()) {
                JOptionPane.showMessageDialog(searchDialog, "Veuillez entrer un terme de recherche!");
                return;
            }

            performSearch(searchType, searchTerm);
            searchDialog.dispose();
        });

        JButton cancelButton = new JButton("Annuler");
        cancelButton.addActionListener(e -> searchDialog.dispose());

        buttonPanel.add(cancelButton);
        buttonPanel.add(searchButton);
        searchDialog.add(buttonPanel, BorderLayout.SOUTH);

        searchDialog.setVisible(true);
    }

    private void performSearch(String searchType, String searchTerm) {
        var results = controller.getEvents().stream()
                .filter(event -> {
                    switch (searchType) {
                        case "Titre":
                            return event.getTitle().toLowerCase().contains(searchTerm.toLowerCase());
                        case "Coach":
                            return event.getResponsible().toLowerCase().contains(searchTerm.toLowerCase());
                        case "Date":
                            return event.getDate().toString().contains(searchTerm);
                        default:
                            return false;
                    }
                })
                .toList();

        // Display results
        JDialog resultsDialog = new JDialog(this, "Résultats de recherche", false);
        resultsDialog.setLayout(new BorderLayout(10, 10));
        resultsDialog.setSize(600, 400);
        resultsDialog.setLocationRelativeTo(this);

        if (results.isEmpty()) {
            JLabel noResults = new JLabel("Aucun événement trouvé.", SwingConstants.CENTER);
            noResults.setFont(new Font("Arial", Font.PLAIN, 14));
            resultsDialog.add(noResults, BorderLayout.CENTER);
        } else {
            JPanel resultsPanel = new JPanel();
            resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
            resultsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JLabel countLabel = new JLabel(results.size() + " événement(s) trouvé(s)");
            countLabel.setFont(new Font("Arial", Font.BOLD, 14));
            countLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            resultsPanel.add(countLabel);

            for (var event : results) {
                JPanel eventPanel = new JPanel(new BorderLayout(10, 5));
                eventPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xC34141), 1),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                eventPanel.setMaximumSize(new Dimension(550, 80));
                eventPanel.setBackground(new Color(255, 250, 250));

                JLabel titleLabel = new JLabel(event.getTitle());
                titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

                JLabel detailsLabel = new JLabel(
                        "<html>Date: " + event.getDate() +
                                " | Heure: " + event.getHour() +
                                " | Coach: " + event.getResponsible() + "</html>"
                );
                detailsLabel.setFont(new Font("Arial", Font.PLAIN, 12));

                eventPanel.add(titleLabel, BorderLayout.NORTH);
                eventPanel.add(detailsLabel, BorderLayout.CENTER);

                resultsPanel.add(eventPanel);
                resultsPanel.add(Box.createVerticalStrut(5));
            }

            JScrollPane scrollPane = new JScrollPane(resultsPanel);
            resultsDialog.add(scrollPane, BorderLayout.CENTER);
        }

        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> resultsDialog.dispose());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(closeButton);
        resultsDialog.add(bottomPanel, BorderLayout.SOUTH);

        resultsDialog.setVisible(true);

        if (statusBar != null) {
            statusBar.setStatus("Search completed: " + results.size() + " results found");
        }
    }

    public MonthlyPanel getMonthlyPanel() {
        return monthlyPanel;
    }

    public StatusBar getStatusBar() {
        return statusBar;
    }
}