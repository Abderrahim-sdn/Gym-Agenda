package Controller;

import Model.Event;
import Util.EventRepository;
import View.EventDialog;
import View.ListPanel;
import View.MainFrame;
import View.CalenderPanel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    private final MainFrame mainFrame;
    private final List<Event> events;
    private final ListPanel listPanel;
    private final CalenderPanel calendarPanel;
    private final String username;
    private CollaborationManager collaborationManager;

    /**
     * Constructor that accepts username
     */
    public MainController(String username) {
        this.username = username;
        events = new ArrayList<>();

        // Initialize collaboration manager
        if (username != null && !username.trim().isEmpty()) {
            collaborationManager = new CollaborationManager(username);
        }

        // Load events from file
        loadEventsFromFile();

        listPanel = new ListPanel(this);
        calendarPanel = new CalenderPanel();
        calendarPanel.setController(this);

        mainFrame = new MainFrame(this, listPanel, calendarPanel, username);

        // Refresh views with loaded events
        if (!events.isEmpty()) {
            listPanel.refreshTable(events);
            calendarPanel.refreshCalendar(events);
        }

        mainFrame.setVisible(true);

        // Add shutdown hook to save events when application closes
        addShutdownHook();
    }

    /**
     * Default constructor for backward compatibility
     */
    public MainController() {
        this(null);
    }

    /**
     * Loads events from the file using EventRepository
     */
    private void loadEventsFromFile() {
        try {
            List<Event> loadedEvents = EventRepository.loadEvents(username);
            events.addAll(loadedEvents);
        } catch (Exception e) {
            System.err.println("Error loading events: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Erreur lors du chargement des événements!",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Saves events to file using EventRepository
     */
    private void saveEventsToFile() {
        try {
            EventRepository.saveEvents(events, username);
        } catch (Exception e) {
            System.err.println("Error saving events: " + e.getMessage());
        }
    }

    /**
     * Adds a shutdown hook to save events when the application closes
     */
    private void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::saveEventsToFile));
    }

    public void openEventDialog() {
        Event newEvent = new EventDialog(mainFrame).showDialog();
        if (newEvent != null) {
            addEvent(newEvent);
        }
    }

    public void addEvent(Event event) {
        events.add(event);
        listPanel.refreshTable(events);
        calendarPanel.addEvent(event);

        // Save to file immediately after adding
        saveEventsToFile();

        // Update status bar if available
        if (mainFrame != null && mainFrame.getStatusBar() != null) {
            mainFrame.getStatusBar().setSuccessStatus("Event added: " + event.getTitle());
        }
    }

    public void updateEvent() {
        listPanel.refreshTable(events);
        calendarPanel.refreshCalendar(events);

        // Refresh monthly panel if available
        if (mainFrame != null && mainFrame.getMonthlyPanel() != null) {
            mainFrame.getMonthlyPanel().refreshCalendar(events);
        }

        // Save to file after any update
        saveEventsToFile();

        // Update status bar if available
        if (mainFrame != null && mainFrame.getStatusBar() != null) {
            mainFrame.getStatusBar().setStatus("Events updated");
        }
    }

    public List<Event> getEvents() {
        return events;
    }

    /**
     * Manually save events (can be called from UI if needed)
     */
    public void saveEvents() {
        saveEventsToFile();
    }

    /**
     * Get the collaboration manager
     */
    public CollaborationManager getCollaborationManager() {
        return collaborationManager;
    }

    /**
     * Get the username
     */
    public String getUsername() {
        return username;
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(MainController::new);
    }
}