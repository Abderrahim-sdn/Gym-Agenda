package View;

import Controller.MainController;
import Model.Event;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;

public class ListPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final MainController controller;
    private final JTable table;
    private final TableRowSorter<DefaultTableModel> sorter;

    public ListPanel(MainController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        // Create table model with NON-EDITABLE cells
        tableModel = new DefaultTableModel(new Object[]{"Title", "Date", "Hour", "Coach", "Participants"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) {
                    return LocalDate.class;
                }
                return String.class;
            }
        };

        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        // Add mouse listener
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());

                if (row >= 0) {
                    table.setRowSelectionInterval(row, row);
                    int modelRow = table.convertRowIndexToModel(row);

                    if (e.getClickCount() == 1 && e.getButton() == MouseEvent.BUTTON1) {
                        if (modelRow >= 0 && modelRow < controller.getEvents().size()) {
                            openEditDialog(controller.getEvents().get(modelRow));
                        }
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                showPopupMenu(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopupMenu(e);
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createSearchPanel(), BorderLayout.NORTH);

        setupKeyboardShortcuts();
        setFocusable(true);
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel searchLabel = new JLabel("Search:");
        JTextField searchField = new JTextField(20);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }

            public void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        return searchPanel;
    }

    private void setupKeyboardShortcuts() {
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("control N"), "newEvent");
        actionMap.put("newEvent", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (controller != null) {
                    controller.openEventDialog();
                }
            }
        });

        inputMap.put(KeyStroke.getKeyStroke("DELETE"), "deleteEvent");
        actionMap.put("deleteEvent", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteSelectedEvent();
            }
        });
    }

    private void deleteSelectedEvent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        Event eventToDelete = controller.getEvents().get(modelRow);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + eventToDelete.getTitle() + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            controller.getEvents().remove(eventToDelete);
            controller.updateEvent();
        }
    }

    private void showPopupMenu(MouseEvent e) {
        if (e.isPopupTrigger()) {
            int row = table.rowAtPoint(e.getPoint());

            if (row >= 0) {
                int modelRow = table.convertRowIndexToModel(row);

                if (modelRow >= 0 && modelRow < controller.getEvents().size()) {
                    table.setRowSelectionInterval(row, row);

                    JPopupMenu popupMenu = new JPopupMenu();
                    Event event = controller.getEvents().get(modelRow);

                    JMenuItem modifyItem = new JMenuItem("Modify");
                    modifyItem.addActionListener(ae -> openEditDialog(event));

                    JMenuItem shareItem = new JMenuItem("Share");
                    shareItem.addActionListener(ae -> {
                        showShareDialog(event);
                    });

                    JMenuItem deleteItem = new JMenuItem("Delete");
                    deleteItem.addActionListener(ae -> {
                        int confirm = JOptionPane.showConfirmDialog(this,
                                "Are you sure you want to delete this event?",
                                "Confirm Delete",
                                JOptionPane.YES_NO_OPTION);

                        if (confirm == JOptionPane.YES_OPTION) {
                            controller.getEvents().remove(event);
                            controller.updateEvent();
                        }
                    });

                    popupMenu.add(modifyItem);
                    popupMenu.add(shareItem);
                    popupMenu.addSeparator();
                    popupMenu.add(deleteItem);

                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        }
    }

    private void openEditDialog(Event event) {
        if (controller == null) return;

        JDialog editDialog = new JDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Edit Event",
                true
        );
        editDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        int row = 0;

        // Title
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Title: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField titleField = new JTextField(event.getTitle());
        panel.add(titleField, gbc);
        row++;

        // Date
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Date (YYYY-MM-DD): "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField dateField = new JTextField(event.getDate().toString());
        panel.add(dateField, gbc);
        row++;

        // Hour
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Hour (h-h): "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField hourField = new JTextField(event.getHour());
        panel.add(hourField, gbc);
        row++;

        // Coach
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Coach: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField respField = new JTextField(event.getResponsible());
        panel.add(respField, gbc);
        row++;

        // Description
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Description: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        JTextArea descriptionArea = new JTextArea(event.getDescription(), 3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        panel.add(descScrollPane, gbc);
        row++;

        // Participants
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(new JLabel("Participants: "), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField participantsField = new JTextField();
        participantsField.setToolTipText("Separate names with commas (e.g., John, Mary, Bob)");
        if (!event.getParticipants().isEmpty()) {
            participantsField.setText(String.join(", ", event.getParticipants()));
        }
        panel.add(participantsField, gbc);

        editDialog.add(panel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(0xC34141));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                String hour = hourField.getText().trim();
                String resp = respField.getText().trim();
                String description = descriptionArea.getText().trim();

                // Parse participants
                String participantsText = participantsField.getText().trim();
                java.util.List<String> participants = new java.util.ArrayList<>();
                if (!participantsText.isEmpty()) {
                    String[] parts = participantsText.split(",");
                    for (String part : parts) {
                        String participant = part.trim();
                        if (!participant.isEmpty()) {
                            participants.add(participant);
                        }
                    }
                }

                if (title.isEmpty() || hour.isEmpty() || resp.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please fill in Title, Hour, and Coach fields!");
                    return;
                }

                if (!hour.matches("\\d{1,2}-\\d{1,2}")) {
                    JOptionPane.showMessageDialog(editDialog, "Hour must be like: 10-12");
                    return;
                }

                event.setTitle(title);
                event.setDate(date);
                event.setHour(hour);
                event.setResponsible(resp);
                event.setDescription(description);
                event.setParticipants(participants);

                controller.updateEvent();
                editDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog, "Invalid input! " + ex.getMessage());
            }
        });

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(200, 50, 50));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(editDialog,
                    "Are you sure you want to delete this event?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                controller.getEvents().remove(event);
                controller.updateEvent();
                editDialog.dispose();
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(deleteBtn);
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        editDialog.add(buttonPanel, BorderLayout.SOUTH);

        editDialog.setSize(450, 400);
        editDialog.setLocationRelativeTo(this);
        editDialog.setVisible(true);
    }

    public void refreshTable(List<Event> events) {
        tableModel.setRowCount(0);
        for (Event e : events) {
            String participants = e.getParticipants().isEmpty() ?
                    "-" : String.join(", ", e.getParticipants());

            tableModel.addRow(new Object[]{
                    e.getTitle(),
                    e.getDate(),
                    e.getHour(),
                    e.getResponsible(),
                    participants
            });
        }
    }

    private void showShareDialog(Event event) {
        JDialog shareDialog = new JDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                "Share Event",
                true
        );
        shareDialog.setLayout(new BorderLayout(10, 10));
        shareDialog.setSize(400, 400);
        shareDialog.setLocationRelativeTo(this);

        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        titlePanel.setBackground(new Color(0xC34141));

        JLabel titleLabel = new JLabel("Share Event: " + event.getTitle());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        shareDialog.add(titlePanel, BorderLayout.NORTH);

        // Content panel
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Event info
        JPanel eventInfoPanel = new JPanel();
        eventInfoPanel.setLayout(new BoxLayout(eventInfoPanel, BoxLayout.Y_AXIS));
        eventInfoPanel.setBorder(BorderFactory.createTitledBorder("Event Details"));

        JLabel dateLabel = new JLabel("Date: " + event.getDate());
        JLabel hourLabel = new JLabel("Time: " + event.getHour());
        JLabel coachLabel = new JLabel("Coach: " + event.getResponsible());

        eventInfoPanel.add(dateLabel);
        eventInfoPanel.add(Box.createVerticalStrut(5));
        eventInfoPanel.add(hourLabel);
        eventInfoPanel.add(Box.createVerticalStrut(5));
        eventInfoPanel.add(coachLabel);

        contentPanel.add(eventInfoPanel, BorderLayout.NORTH);

        // Users selection
        JPanel usersPanel = new JPanel(new BorderLayout(5, 5));
        usersPanel.setBorder(BorderFactory.createTitledBorder("Select Users to Share With"));

        java.util.List<String> availableUsers = new java.util.ArrayList<>();
        if (controller.getCollaborationManager() != null) {
            java.util.List<String> activeUsers = controller.getCollaborationManager().getActiveUsers();
            String currentUser = controller.getCollaborationManager().getCurrentUser();

            for (String user : activeUsers) {
                if (!user.equals(currentUser)) {
                    availableUsers.add(user);
                }
            }
        }

        if (availableUsers.isEmpty()) {
            availableUsers.add("Coach1");
            availableUsers.add("Coach2");
            availableUsers.add("Admin");
        }

        JList<String> usersList = new JList<>(availableUsers.toArray(new String[0]));
        usersList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        usersList.setVisibleRowCount(6);

        JScrollPane scrollPane = new JScrollPane(usersList);
        usersPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(usersPanel, BorderLayout.CENTER);
        shareDialog.add(contentPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton shareButton = new JButton("Share");
        shareButton.setBackground(new Color(0xC34141));
        shareButton.setForeground(Color.WHITE);
        shareButton.setFocusPainted(false);
        shareButton.addActionListener(e -> {
            java.util.List<String> selectedUsers = usersList.getSelectedValuesList();

            if (selectedUsers.isEmpty()) {
                JOptionPane.showMessageDialog(shareDialog,
                        "Please select at least one user to share with!",
                        "No Users Selected",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Share the event
            int successCount = 0;
            for (String username : selectedUsers) {
                try {
                    java.util.List<Event> userEvents = Util.EventRepository.loadEvents(username);

                    Event sharedEvent = new Event(
                            event.getTitle(),
                            event.getDate(),
                            event.getHour(),
                            event.getResponsible(),
                            event.getDescription(),
                            event.getParticipants()
                    );

                    String currentUser = controller.getUsername() != null ?
                            controller.getUsername() : "Unknown";
                    sharedEvent.setDescription(sharedEvent.getDescription() +
                            "\n[Shared by " + currentUser + "]");

                    userEvents.add(sharedEvent);
                    if (Util.EventRepository.saveEvents(userEvents, username)) {
                        successCount++;
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            JOptionPane.showMessageDialog(shareDialog,
                    "Event shared successfully with " + successCount + " user(s)",
                    "Share Result",
                    JOptionPane.INFORMATION_MESSAGE);

            shareDialog.dispose();
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> shareDialog.dispose());

        buttonPanel.add(cancelButton);
        buttonPanel.add(shareButton);

        shareDialog.add(buttonPanel, BorderLayout.SOUTH);
        shareDialog.setVisible(true);
    }
}