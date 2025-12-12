package Util;

import Model.Event;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe de dépôt pour sauvegarder et charger des événements depuis/vers un fichier.
 * Utilise un format simple avec séparateur pour le stockage.
 */
public class EventRepository {

    private static final String EVENTS_DIR = "events";
    private static final String FILE_EXTENSION = ".data";
    private static final String SEPARATOR = "|||";

    /**
     * Sauvegarde une liste d'événements dans le fichier.
     *
     * @param events Liste des événements à sauvegarder
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return true si la sauvegarde a réussi, false sinon
     */
    public static boolean saveEvents(List<Event> events, String username) {
        try {
            // Créer le répertoire events s'il n'existe pas
            File dir = new File(EVENTS_DIR);
            if (!dir.exists()) {
                dir.mkdir();
            }

            // Déterminer le nom du fichier
            String filename = getFilename(username);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
                for (Event event : events) {
                    // Format: titre|||date|||heure|||responsable
                    String line = event.getTitle() + SEPARATOR +
                            event.getDate().toString() + SEPARATOR +
                            event.getHour() + SEPARATOR +
                            event.getResponsible();
                    writer.write(line);
                    writer.newLine();
                }
                return true;
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde des événements: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Charge les événements depuis le fichier.
     *
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return Liste des événements, ou liste vide si le fichier n'existe pas ou si une erreur se produit
     */
    public static List<Event> loadEvents(String username) {
        List<Event> events = new ArrayList<>();
        String filename = getFilename(username);
        File file = new File(filename);

        // Si le fichier n'existe pas, retourner une liste vide
        if (!file.exists()) {
            return events;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    // Parser la ligne: titre|||date|||heure|||responsable
                    String[] parts = line.split("\\|\\|\\|");

                    if (parts.length == 4) {
                        String title = parts[0];
                        LocalDate date = LocalDate.parse(parts[1]);
                        String hour = parts[2];
                        String responsible = parts[3];

                        Event event = new Event(title, date, hour, responsible);
                        events.add(event);
                    }
                } catch (Exception e) {
                    // Ignorer les lignes mal formées
                    System.err.println("Ignorer la ligne d'événement mal formée: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des événements: " + e.getMessage());
            e.printStackTrace();
        }

        return events;
    }

    /**
     * Supprime tous les événements sauvegardés (efface le fichier).
     *
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return true si la suppression a réussi, false sinon
     */
    public static boolean clearEvents(String username) {
        String filename = getFilename(username);
        File file = new File(filename);
        if (file.exists()) {
            return file.delete();
        }
        return true;
    }

    /**
     * Vérifie si le fichier d'événements existe.
     *
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return true si le fichier existe, false sinon
     */
    public static boolean eventsFileExists(String username) {
        String filename = getFilename(username);
        return new File(filename).exists();
    }

    /**
     * Obtient le nombre d'événements stockés dans le fichier.
     *
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return nombre d'événements
     */
    public static int getEventCount(String username) {
        return loadEvents(username).size();
    }

    /**
     * Détermine le nom du fichier basé sur le nom d'utilisateur.
     *
     * @param username Nom d'utilisateur (null pour fichier partagé)
     * @return Chemin du fichier
     */
    private static String getFilename(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "events.data"; // Fichier partagé par défaut
        }
        return EVENTS_DIR + File.separator + username + FILE_EXTENSION;
    }
}