package Controller;

import java.util.ArrayList;
import java.util.List;

/**
 * CollaborationManager handles tracking of active users in the system.
 * In a real collaborative application, this would connect to a server
 * to synchronize user presence and event changes across multiple clients.
 */
public class CollaborationManager {

    private final String currentUser;
    private final List<String> activeUsers;

    /**
     * Create a new CollaborationManager for the given user
     * @param username The current user's username
     */
    public CollaborationManager(String username) {
        this.currentUser = username;
        this.activeUsers = new ArrayList<>();

        // Add current user to active users list
        if (username != null && !username.trim().isEmpty()) {
            this.activeUsers.add(username);
        }

        // In a real application, this would:
        // 1. Connect to a server/database
        // 2. Register the user as active
        // 3. Fetch the list of other active users
        // 4. Set up listeners for real-time updates
    }

    /**
     * Get list of active users
     * @return List of usernames currently active
     */
    public List<String> getActiveUsers() {
        // In a real application, this would query a server
        // For now, just return the current user
        return new ArrayList<>(activeUsers);
    }

    /**
     * Add a user to the active users list
     * @param username Username to add
     */
    public void addActiveUser(String username) {
        if (username != null && !username.trim().isEmpty() && !activeUsers.contains(username)) {
            activeUsers.add(username);
        }
    }

    /**
     * Remove a user from the active users list
     * @param username Username to remove
     */
    public void removeActiveUser(String username) {
        activeUsers.remove(username);
    }

    /**
     * Get the current user's username
     * @return Current username
     */
    public String getCurrentUser() {
        return currentUser;
    }

    /**
     * Check if a user is currently active
     * @param username Username to check
     * @return true if user is active
     */
    public boolean isUserActive(String username) {
        return activeUsers.contains(username);
    }

    /**
     * Get the number of active users
     * @return Number of active users
     */
    public int getActiveUserCount() {
        return activeUsers.size();
    }

    /**
     * Simulate adding multiple users (for testing)
     * In a real app, this would come from server updates
     */
    public void simulateActiveUsers(String... usernames) {
        for (String username : usernames) {
            addActiveUser(username);
        }
    }

    /**
     * Clean up when the user disconnects
     */
    public void disconnect() {
        activeUsers.clear();
    }
}