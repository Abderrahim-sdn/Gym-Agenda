package View;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * StatusBar component for displaying application status and recent activity
 */
public class StatusBar extends JPanel {

    private JLabel statusLabel;
    private JLabel timeLabel;
    private List<String> recentActivities;
    private static final int MAX_ACTIVITIES = 10;
    private Timer clockTimer;

    public StatusBar() {
        recentActivities = new ArrayList<>();
        initializeUI();
        startClock();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        setBackground(new Color(245, 245, 245));

        // Status label on the left
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        add(statusLabel, BorderLayout.WEST);

        // Time label on the right
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        add(timeLabel, BorderLayout.EAST);

        updateTime();
    }

    /**
     * Start the clock timer to update time every second
     */
    private void startClock() {
        clockTimer = new Timer(1000, e -> updateTime());
        clockTimer.start();
    }

    /**
     * Update the time display
     */
    private void updateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        timeLabel.setText(now.format(formatter));
    }

    /**
     * Set status message with default color
     */
    public void setStatus(String message) {
        setStatus(message, Color.BLACK);
        addActivity(message);
    }

    /**
     * Set status message with custom color
     */
    public void setStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);

        // Reset to default color after 3 seconds
        Timer resetTimer = new Timer(3000, e -> {
            if (statusLabel.getText().equals(message)) {
                statusLabel.setForeground(Color.BLACK);
            }
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }

    /**
     * Set success status message (green)
     */
    public void setSuccessStatus(String message) {
        setStatus("✓ " + message, new Color(0, 150, 0));
        addActivity("SUCCESS: " + message);
    }

    /**
     * Set error status message (red)
     */
    public void setErrorStatus(String message) {
        setStatus("✗ " + message, new Color(200, 0, 0));
        addActivity("ERROR: " + message);
    }

    /**
     * Set warning status message (orange)
     */
    public void setWarningStatus(String message) {
        setStatus("⚠ " + message, new Color(255, 140, 0));
        addActivity("WARNING: " + message);
    }

    /**
     * Add activity to recent activities list
     */
    private void addActivity(String activity) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestampedActivity = "[" + now.format(formatter) + "] " + activity;

        recentActivities.add(0, timestampedActivity);

        // Keep only the last MAX_ACTIVITIES
        if (recentActivities.size() > MAX_ACTIVITIES) {
            recentActivities.remove(recentActivities.size() - 1);
        }
    }

    /**
     * Show recent activity in a dialog
     */
    public void showRecentActivity() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Recent Activity", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title
        JLabel titleLabel = new JLabel("Recent Activity Log");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(titleLabel, BorderLayout.NORTH);

        // Activity list
        if (recentActivities.isEmpty()) {
            JLabel emptyLabel = new JLabel("No recent activity", SwingConstants.CENTER);
            emptyLabel.setForeground(Color.GRAY);
            dialog.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JPanel activityPanel = new JPanel();
            activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
            activityPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            for (String activity : recentActivities) {
                JLabel activityLabel = new JLabel(activity);
                activityLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
                activityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                activityLabel.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));

                // Color code by type
                if (activity.contains("SUCCESS")) {
                    activityLabel.setForeground(new Color(0, 120, 0));
                } else if (activity.contains("ERROR")) {
                    activityLabel.setForeground(new Color(180, 0, 0));
                } else if (activity.contains("WARNING")) {
                    activityLabel.setForeground(new Color(200, 100, 0));
                }

                activityPanel.add(activityLabel);
            }

            JScrollPane scrollPane = new JScrollPane(activityPanel);
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            dialog.add(scrollPane, BorderLayout.CENTER);
        }

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        JButton clearButton = new JButton("Clear Activity");
        clearButton.addActionListener(e -> {
            recentActivities.clear();
            dialog.dispose();
            setStatus("Activity log cleared");
        });

        buttonPanel.add(clearButton);
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    /**
     * Clear all recent activities
     */
    public void clearActivities() {
        recentActivities.clear();
    }

    /**
     * Get the list of recent activities
     */
    public List<String> getRecentActivities() {
        return new ArrayList<>(recentActivities);
    }

    /**
     * Clean up resources when the status bar is no longer needed
     */
    public void dispose() {
        if (clockTimer != null) {
            clockTimer.stop();
        }
    }
}