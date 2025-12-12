package View;

import Controller.MainController;
import Model.Event;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MonthlyPanel extends JPanel {

    private static final String[] DAYS_OF_WEEK = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
    private static final Color HEADER_COLOR = new Color(0xC34141);
    private static final Color TODAY_COLOR = new Color(255, 230, 230);
    private static final Color SELECTED_COLOR = new Color(230, 240, 255);
    private static final Color EVENT_COLOR = new Color(180, 220, 255);

    private MainController controller;
    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private JPanel calendarGrid;
    private JLabel monthYearLabel;
    private JPanel[][] dayCells;

    public MonthlyPanel() {
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createTopPanel(), BorderLayout.NORTH);

        calendarGrid = new JPanel();
        add(calendarGrid, BorderLayout.CENTER);

        updateCalendar();

        // Setup keyboard shortcuts
        setupKeyboardShortcuts();
    }

    public void setController(MainController controller) {
        this.controller = controller;
        updateCalendar();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Navigation buttons
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));

        JButton prevButton = new JButton("◀ Précédent");
        prevButton.setBackground(HEADER_COLOR);
        prevButton.setForeground(Color.WHITE);
        prevButton.setFocusPainted(false);
        prevButton.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });

        monthYearLabel = new JLabel();
        monthYearLabel.setFont(new Font("Arial", Font.BOLD, 24));
        monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateMonthYearLabel();

        JButton nextButton = new JButton("Suivant ▶");
        nextButton.setBackground(HEADER_COLOR);
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });

        JButton todayButton = new JButton("Aujourd'hui");
        todayButton.setBackground(new Color(100, 180, 100));
        todayButton.setForeground(Color.WHITE);
        todayButton.setFocusPainted(false);
        todayButton.addActionListener(e -> {
            currentMonth = YearMonth.now();
            selectedDate = LocalDate.now();
            updateCalendar();
        });

        navPanel.add(prevButton);
        navPanel.add(monthYearLabel);
        navPanel.add(nextButton);
        navPanel.add(todayButton);

        topPanel.add(navPanel, BorderLayout.CENTER);

        return topPanel;
    }

    private void updateMonthYearLabel() {
        String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1);
        monthYearLabel.setText(monthName + " " + currentMonth.getYear());
    }

    private void updateCalendar() {
        updateMonthYearLabel();

        calendarGrid.removeAll();
        calendarGrid.setLayout(new BorderLayout());

        // Create days of week header
        JPanel headerPanel = new JPanel(new GridLayout(1, 7));
        for (String day : DAYS_OF_WEEK) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setOpaque(true);
            label.setBackground(HEADER_COLOR);
            label.setForeground(Color.WHITE);
            label.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
            headerPanel.add(label);
        }

        // Create calendar grid
        JPanel daysPanel = new JPanel(new GridLayout(0, 7));

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
        int daysInMonth = currentMonth.lengthOfMonth();

        // Calculate rows needed
        int totalCells = firstDayOfWeek + daysInMonth;
        int rows = (int) Math.ceil(totalCells / 7.0);

        dayCells = new JPanel[rows][7];

        int dayCounter = 1;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 7; col++) {
                JPanel dayCell = new JPanel();
                dayCell.setLayout(new BorderLayout());
                dayCell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                dayCell.setBackground(Color.WHITE);

                // Check if this cell should have a day number
                int cellIndex = row * 7 + col;

                if (cellIndex >= firstDayOfWeek && dayCounter <= daysInMonth) {
                    final int day = dayCounter;
                    final LocalDate date = currentMonth.atDay(day);

                    // Day number label
                    JLabel dayLabel = new JLabel(String.valueOf(day));
                    dayLabel.setFont(new Font("Arial", Font.BOLD, 16));
                    dayLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 0));

                    // Highlight today
                    if (date.equals(LocalDate.now())) {
                        dayCell.setBackground(TODAY_COLOR);
                        dayLabel.setForeground(HEADER_COLOR);
                    }

                    // Highlight selected date
                    if (date.equals(selectedDate)) {
                        dayCell.setBackground(SELECTED_COLOR);
                        dayCell.setBorder(BorderFactory.createLineBorder(HEADER_COLOR, 2));
                    }

                    dayCell.add(dayLabel, BorderLayout.NORTH);

                    // Add events for this day
                    if (controller != null) {
                        List<Event> dayEvents = getEventsForDate(date);
                        if (!dayEvents.isEmpty()) {
                            JPanel eventsPanel = new JPanel();
                            eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
                            eventsPanel.setOpaque(false);
                            eventsPanel.setBorder(BorderFactory.createEmptyBorder(20, 2, 2, 2));

                            for (Event event : dayEvents) {
                                JLabel eventLabel = new JLabel("• " + event.getTitle());
                                eventLabel.setFont(new Font("Arial", Font.PLAIN, 10));
                                eventLabel.setOpaque(true);
                                eventLabel.setBackground(EVENT_COLOR);
                                eventLabel.setBorder(BorderFactory.createEmptyBorder(2, 3, 2, 3));
                                eventLabel.setToolTipText(
                                        event.getTitle() + " - " + event.getHour() + " - " + event.getResponsible()
                                );
                                eventsPanel.add(eventLabel);
                                eventsPanel.add(Box.createVerticalStrut(2));
                            }

                            dayCell.add(eventsPanel, BorderLayout.CENTER);
                        }
                    }

                    // Add click listener
                    dayCell.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    dayCell.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            selectedDate = date;
                            updateCalendar();

                            if (e.getClickCount() == 2) {
                                // Double-click to show day details
                                showDayDetails(date);
                            }
                        }

                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (!date.equals(selectedDate)) {
                                dayCell.setBackground(new Color(245, 245, 245));
                            }
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            if (!date.equals(selectedDate)) {
                                if (date.equals(LocalDate.now())) {
                                    dayCell.setBackground(TODAY_COLOR);
                                } else {
                                    dayCell.setBackground(Color.WHITE);
                                }
                            }
                        }
                    });

                    dayCounter++;
                }

                dayCells[row][col] = dayCell;
                daysPanel.add(dayCell);
            }
        }

        JPanel calendarPanel = new JPanel(new BorderLayout());
        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        calendarPanel.add(daysPanel, BorderLayout.CENTER);

        calendarGrid.add(calendarPanel, BorderLayout.CENTER);

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private List<Event> getEventsForDate(LocalDate date) {
        List<Event> dayEvents = new ArrayList<>();
        if (controller != null) {
            for (Event event : controller.getEvents()) {
                if (event.getDate().equals(date)) {
                    dayEvents.add(event);
                }
            }
        }
        return dayEvents;
    }

    private void showDayDetails(LocalDate date) {
        List<Event> dayEvents = getEventsForDate(date);

        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Événements - " + date.toString(), true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        // Title
        JLabel titleLabel = new JLabel("Événements du " + date.toString());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(titleLabel, BorderLayout.NORTH);

        if (dayEvents.isEmpty()) {
            JLabel noEventsLabel = new JLabel("Aucun événement pour cette date", SwingConstants.CENTER);
            noEventsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            noEventsLabel.setForeground(Color.GRAY);
            dialog.add(noEventsLabel, BorderLayout.CENTER);
        } else {
            // Events list
            JPanel eventsPanel = new JPanel();
            eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
            eventsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            for (Event event : dayEvents) {
                JPanel eventPanel = new JPanel(new BorderLayout(10, 5));
                eventPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(EVENT_COLOR, 2),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                ));
                eventPanel.setBackground(new Color(245, 250, 255));
                eventPanel.setMaximumSize(new Dimension(450, 100));

                JLabel eventTitle = new JLabel(event.getTitle());
                eventTitle.setFont(new Font("Arial", Font.BOLD, 16));

                JLabel eventDetails = new JLabel(
                        "<html>Heure: " + event.getHour() +
                                "<br>Coach: " + event.getResponsible() + "</html>"
                );
                eventDetails.setFont(new Font("Arial", Font.PLAIN, 12));

                eventPanel.add(eventTitle, BorderLayout.NORTH);
                eventPanel.add(eventDetails, BorderLayout.CENTER);

                // Edit and delete buttons
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
                buttonPanel.setOpaque(false);

                JButton editButton = new JButton("Modifier");
                editButton.setFont(new Font("Arial", Font.PLAIN, 11));
                editButton.addActionListener(e -> {
                    dialog.dispose();
                    openEditDialog(event);
                });

                JButton deleteButton = new JButton("Supprimer");
                deleteButton.setFont(new Font("Arial", Font.PLAIN, 11));
                deleteButton.setBackground(new Color(200, 50, 50));
                deleteButton.setForeground(Color.WHITE);
                deleteButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(dialog,
                            "Voulez-vous vraiment supprimer cet événement?",
                            "Confirmer la suppression",
                            JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        controller.getEvents().remove(event);
                        controller.updateEvent();
                        dialog.dispose();
                    }
                });

                buttonPanel.add(editButton);
                buttonPanel.add(deleteButton);
                eventPanel.add(buttonPanel, BorderLayout.SOUTH);

                eventsPanel.add(eventPanel);
                eventsPanel.add(Box.createVerticalStrut(10));
            }

            JScrollPane scrollPane = new JScrollPane(eventsPanel);
            scrollPane.setBorder(null);
            dialog.add(scrollPane, BorderLayout.CENTER);
        }

        // Close button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> dialog.dispose());
        bottomPanel.add(closeButton);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void openEditDialog(Event event) {
        if (controller == null) return;

        JDialog editDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Modifier l'événement", true);
        editDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Titre: "));
        JTextField titleField = new JTextField(event.getTitle());
        panel.add(titleField);

        panel.add(new JLabel("Date (YYYY-MM-DD): "));
        JTextField dateField = new JTextField(event.getDate().toString());
        panel.add(dateField);

        panel.add(new JLabel("Heure (h-h): "));
        JTextField hourField = new JTextField(event.getHour());
        panel.add(hourField);

        panel.add(new JLabel("Coach: "));
        JTextField respField = new JTextField(event.getResponsible());
        panel.add(respField);

        editDialog.add(panel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        JButton saveBtn = new JButton("Sauvegarder");
        saveBtn.setBackground(HEADER_COLOR);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                String hour = hourField.getText().trim();
                String resp = respField.getText().trim();

                if (title.isEmpty() || hour.isEmpty() || resp.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog,
                            "Veuillez remplir tous les champs!");
                    return;
                }

                event.setTitle(title);
                event.setDate(date);
                event.setHour(hour);
                event.setResponsible(resp);

                controller.updateEvent();
                editDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog, "Entrée invalide!");
            }
        });

        JButton cancelBtn = new JButton("Annuler");
        cancelBtn.addActionListener(e -> editDialog.dispose());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        editDialog.add(buttonPanel, BorderLayout.SOUTH);

        editDialog.setSize(350, 250);
        editDialog.setLocationRelativeTo(this);
        editDialog.setVisible(true);
    }

    private void setupKeyboardShortcuts() {
        // Get the input map for when the component has focus
        InputMap inputMap = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        // Ctrl+N for new event
        inputMap.put(KeyStroke.getKeyStroke("control N"), "newEvent");
        actionMap.put("newEvent", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (controller != null) {
                    openNewEventDialog();
                }
            }
        });

    }

    private void openNewEventDialog() {
        JDialog newDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "New Event", true);
        newDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Title: "));
        JTextField titleField = new JTextField();
        panel.add(titleField);

        panel.add(new JLabel("Date (YYYY-MM-DD): "));
        JTextField dateField = new JTextField(LocalDate.now().toString());
        panel.add(dateField);

        panel.add(new JLabel("Hour (h-h): "));
        JTextField hourField = new JTextField();
        panel.add(hourField);

        panel.add(new JLabel("Coach: "));
        JTextField respField = new JTextField();
        panel.add(respField);

        newDialog.add(panel, BorderLayout.CENTER);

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

                if (title.isEmpty() || hour.isEmpty() || resp.isEmpty()) {
                    JOptionPane.showMessageDialog(newDialog, "Please fill in all fields!");
                    return;
                }

                if (!hour.matches("\\d{1,2}-\\d{1,2}")) {
                    JOptionPane.showMessageDialog(newDialog, "Hour must be like: 10-12");
                    return;
                }

                // Create new event
                Event newEvent = new Event(title, date, hour, resp);
                controller.getEvents().add(newEvent);
                controller.updateEvent();

                newDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(newDialog, "Invalid input!");
            }
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> newDialog.dispose());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        newDialog.add(buttonPanel, BorderLayout.SOUTH);

        newDialog.setSize(350, 250);
        newDialog.setLocationRelativeTo(this);
        newDialog.setVisible(true);
    }


    public void refreshCalendar(List<Event> events) {
        updateCalendar();
    }
}