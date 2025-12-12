package View;

import Controller.MainController;
import Model.Event;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalenderPanel extends JPanel {

    private static final String[] DAYS = {
            "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    };

    private JPanel[][] cells;
    private LocalTime start = LocalTime.of(8, 0);
    private int hours = 17;
    private MainController controller;
    private Event selectedEvent = null;

    // Map to track which event is in which cell
    private Map<JLabel, Event> labelToEventMap;

    public CalenderPanel() {
        setLayout(new BorderLayout());
        labelToEventMap = new HashMap<>();

        add(createDaysHeader(), BorderLayout.NORTH);
        add(createCalendarGrid(), BorderLayout.CENTER);

        // Setup keyboard shortcuts
        setupKeyboardShortcuts();

        // Make panel focusable
        setFocusable(true);
    }

    public void setController(MainController controller) {
        this.controller = controller;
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
                openNewEventDialog();
            }
        });

        // Delete key to delete selected event
        inputMap.put(KeyStroke.getKeyStroke("DELETE"), "deleteEvent");
        actionMap.put("deleteEvent", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (selectedEvent != null) {
                    deleteSelectedEvent();
                }
            }
        });
    }

    private void openNewEventDialog() {
        if (controller == null) return;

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

    private void deleteSelectedEvent() {
        if (selectedEvent == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + selectedEvent.getTitle() + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            controller.getEvents().remove(selectedEvent);
            selectedEvent = null;
            controller.updateEvent();
        }
    }

    private JPanel createDaysHeader() {
        JPanel header = new JPanel(new GridLayout(1, DAYS.length + 1));
        header.setBackground(new Color(230, 230, 230));

        header.add(new JLabel("")); // top-left corner

        LocalDate today = LocalDate.now();

        for (int i = 0; i < DAYS.length; i++) {
            // Calculate the date for this column
            LocalDate columnDate = today.plusDays(i);
            // FIX: Convert DayOfWeek to array index (Sunday=0, Monday=1, etc.)
            int dayIndex = (columnDate.getDayOfWeek().getValue() % 7);
            String dayName = DAYS[dayIndex];

            // Create label with day name only
            JLabel label = new JLabel(dayName, SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            label.setOpaque(true);

            // Highlight today (first column) with a different color
            if (i == 0) {
                label.setBackground(new Color(255, 230, 230)); // Light red for today
            } else {
                label.setBackground(new Color(245, 245, 245));
            }

            header.add(label);
        }

        return header;
    }

    private JPanel createCalendarGrid() {
        cells = new JPanel[hours][DAYS.length];

        JPanel grid = new JPanel(new GridLayout(hours, DAYS.length + 1));

        for (int i = 0; i < hours; i++) {
            LocalTime hour = start.plusHours(i);

            // Hour column
            JLabel hourLabel = new JLabel(hour.toString(), SwingConstants.CENTER);
            hourLabel.setOpaque(true);
            hourLabel.setBackground(new Color(240, 240, 240));
            hourLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            hourLabel.setFont(new Font("Arial", Font.BOLD, 13));

            grid.add(hourLabel);

            // Days
            for (int d = 0; d < DAYS.length; d++) {
                JPanel cell = new JPanel(new BorderLayout());
                cell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

                // Highlight today's column (column 0) with a special color
                if (d == 0) {
                    cell.setBackground(new Color(255, 240, 240)); // Light pink/red for today
                } else {
                    cell.setBackground(Color.WHITE);
                }

                cells[i][d] = cell;

                // Make each cell a drop target
                setupDropTarget(cell, i, d);

                grid.add(cell);
            }
        }

        return grid;
    }

    private void setupDropTarget(JPanel cell, int row, int col) {
        // First column (col=0) is always today
        Color normalColor = (col == 0) ? new Color(255, 240, 240) : Color.WHITE;

        new DropTarget(cell, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                cell.setBackground(new Color(230, 255, 230)); // Highlight on hover
                cell.repaint();
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                cell.setBackground(normalColor);
                cell.repaint();
            }

            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_MOVE);
                    Transferable transferable = dtde.getTransferable();
                    Event event = (Event) transferable.getTransferData(new DataFlavor(Event.class, "Event"));

                    // Calculate new time
                    int newHour = row + start.getHour();
                    String newHourStr = newHour + "-" + (newHour + 1);

                    // Calculate new date based on column
                    // col 0 = today, col 1 = tomorrow, etc.
                    LocalDate today = LocalDate.now();
                    LocalDate newDate = today.plusDays(col);

                    // Update event
                    event.setDate(newDate);
                    event.setHour(newHourStr);

                    // Refresh the calendar
                    controller.updateEvent();

                    cell.setBackground(normalColor);
                    dtde.dropComplete(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    dtde.dropComplete(false);
                }
            }
        });
    }

    public void addEvent(Event event) {
        if (event.getHour() == null) return;

        try {
            String[] parts = event.getHour().split("-");
            int startHour = Integer.parseInt(parts[0]);
            int endHour = Integer.parseInt(parts[1]);

            int startRow = startHour - start.getHour();
            int endRow = endHour - start.getHour();

            if (startRow < 0 || startRow >= hours) return;

            // Calculate column based on how many days from today
            LocalDate today = LocalDate.now();
            long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(today, event.getDate());

            // Only show events within the 7-day view (today + next 6 days)
            if (daysDiff < 0 || daysDiff >= DAYS.length) return;

            int col = (int) daysDiff;

            // Calculate how many rows the event spans
            int rowSpan = endRow - startRow;
            if (rowSpan <= 0) rowSpan = 1; // At least 1 row

            // Create a single label that will span multiple cells visually
            JLabel label = new JLabel(event.getTitle(), SwingUtilities.CENTER);
            label.setOpaque(true);
            label.setBackground(new Color(180, 220, 255));
            label.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
            label.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Store the mapping between label and event
            labelToEventMap.put(label, event);

            // Setup drag source
            setupDragSource(label, event);

            // Add mouse listener for double-click and right-click menu
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    // Select this event
                    selectedEvent = event;

                    // Double-click to edit
                    if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                        openEditDialog(event);
                    }
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    // Select this event
                    selectedEvent = event;
                    showPopupMenu(e, event);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    showPopupMenu(e, event);
                }
            });

            // Add the label to the start row cell
            JPanel startCell = cells[startRow][col];
            startCell.setLayout(new GridLayout(1, 1)); // Use GridLayout to fill the cell
            startCell.add(label);

            // For multi-row events, we need to make the label span visually
            // We'll add a panel that overlays multiple cells
            if (rowSpan > 1) {
                // Remove the label from the start cell
                startCell.removeAll();

                // Create a container panel that will hold all the cells
                JPanel container = new JPanel(new BorderLayout());
                container.setOpaque(false);

                // Calculate the preferred height (number of rows * approximate cell height)
                // We'll use a layered approach: add the label to start cell and markers to other cells
                startCell.setLayout(new BorderLayout());
                startCell.add(label, BorderLayout.CENTER);

                // Add visual indicators to the spanned rows
                for (int i = startRow + 1; i < endRow && i < hours; i++) {
                    JPanel spanCell = cells[i][col];
                    JLabel spanMarker = new JLabel("↑", SwingUtilities.CENTER);
                    spanMarker.setOpaque(true);
                    spanMarker.setBackground(new Color(200, 230, 255));
                    spanMarker.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));
                    spanMarker.setFont(new Font("Arial", Font.BOLD, 16));
                    spanMarker.setForeground(new Color(100, 100, 100));
                    spanCell.add(spanMarker, BorderLayout.CENTER);
                }
            }

            startCell.revalidate();
            startCell.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showPopupMenu(MouseEvent e, Event event) {
        if (e.isPopupTrigger()) {
            JPopupMenu popupMenu = new JPopupMenu();

            // Modify menu item
            JMenuItem modifyItem = new JMenuItem("Modify");
            modifyItem.addActionListener(ae -> {
                openEditDialog(event);
            });

            // Delete menu item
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
            popupMenu.addSeparator();
            popupMenu.add(deleteItem);

            popupMenu.show(e.getComponent(), e.getX(), e.getY());
        }
    }

    private void setupDragSource(JLabel label, Event event) {
        DragSource dragSource = new DragSource();

        dragSource.createDefaultDragGestureRecognizer(label, DnDConstants.ACTION_MOVE,
                new DragGestureListener() {
                    @Override
                    public void dragGestureRecognized(DragGestureEvent dge) {
                        Transferable transferable = new Transferable() {
                            @Override
                            public DataFlavor[] getTransferDataFlavors() {
                                try {
                                    return new DataFlavor[]{new DataFlavor(Event.class, "Event")};
                                } catch (Exception e) {
                                    return new DataFlavor[0];
                                }
                            }

                            @Override
                            public boolean isDataFlavorSupported(DataFlavor flavor) {
                                return flavor.getRepresentationClass() == Event.class;
                            }

                            @Override
                            public Object getTransferData(DataFlavor flavor) {
                                return event;
                            }
                        };

                        dge.startDrag(DragSource.DefaultMoveDrop, transferable, new DragSourceAdapter() {
                            @Override
                            public void dragDropEnd(DragSourceDropEvent dsde) {
                                if (dsde.getDropSuccess()) {
                                    label.setBackground(new Color(180, 220, 255));
                                }
                            }
                        });
                    }
                });
    }

    private void openEditDialog(Event event) {
        if (controller == null) return;

        // Create a dialog to edit the event
        JDialog editDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Edit Event", true);
        editDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Title: "));
        JTextField titleField = new JTextField(event.getTitle());
        panel.add(titleField);

        panel.add(new JLabel("Date (YYYY-MM-DD): "));
        JTextField dateField = new JTextField(event.getDate().toString());
        panel.add(dateField);

        panel.add(new JLabel("Hour (h-h): "));
        JTextField hourField = new JTextField(event.getHour());
        panel.add(hourField);

        panel.add(new JLabel("Coach: "));
        JTextField respField = new JTextField(event.getResponsible());
        panel.add(respField);

        editDialog.add(panel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                String hour = hourField.getText().trim();
                String resp = respField.getText().trim();

                if (title.isEmpty() || hour.isEmpty() || resp.isEmpty()) {
                    JOptionPane.showMessageDialog(editDialog, "Please fill in all fields!");
                    return;
                }

                if (!hour.matches("\\d{1,2}-\\d{1,2}")) {
                    JOptionPane.showMessageDialog(editDialog, "Hour must be like: 10-12");
                    return;
                }

                // Update the event
                event.setTitle(title);
                event.setDate(date);
                event.setHour(hour);
                event.setResponsible(resp);

                // Refresh both views
                controller.updateEvent();

                editDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(editDialog, "Invalid input!");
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

        editDialog.setSize(350, 250);
        editDialog.setLocationRelativeTo(this);
        editDialog.setVisible(true);
    }

    public void refreshCalendar(List<Event> events) {
        // Clear the mapping
        labelToEventMap.clear();

        // Clear all cells first
        for (int i = 0; i < hours; i++) {
            for (int d = 0; d < DAYS.length; d++) {
                cells[i][d].removeAll();
                cells[i][d].revalidate();
                cells[i][d].repaint();
            }
        }

        // Add events again
        for (Event e : events) {
            addEvent(e);
        }
    }
}