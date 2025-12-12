package Util;

import java.io.*;
import java.util.Properties;

/**
 * Repository class for saving and loading user profile data.
 * Uses Properties format for simple storage.
 */
public class UserRepository {

    private static final String USERS_DIR = "profiles";
    private static final String FILE_EXTENSION = ".profile";

    /**
     * Saves user profile data to a file.
     *
     * @param username The username
     * @param phone Phone number
     * @param nom Last name
     * @param prenom First name
     * @param age Age
     * @param poids Weight
     * @param taille Height
     * @param sexe Gender (Male/Female)
     * @return true if save was successful, false otherwise
     */
    public static boolean saveProfile(String username, String phone, String nom,
                                      String prenom, String age, String poids,
                                      String taille, String sexe) {
        try {
            // Create profiles directory if it doesn't exist
            File dir = new File(USERS_DIR);
            if (!dir.exists()) {
                dir.mkdir();
            }

            File file = new File(USERS_DIR + File.separator + username + FILE_EXTENSION);
            Properties props = new Properties();

            props.setProperty("username", username);
            props.setProperty("phone", phone);
            props.setProperty("nom", nom);
            props.setProperty("prenom", prenom);
            props.setProperty("age", age);
            props.setProperty("poids", poids);
            props.setProperty("taille", taille);
            props.setProperty("sexe", sexe);

            try (FileOutputStream out = new FileOutputStream(file)) {
                props.store(out, "User Profile Data");
            }

            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde du profil: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Loads user profile data from a file.
     *
     * @param username The username
     * @return Properties object containing profile data, or null if not found
     */
    public static Properties loadProfile(String username) {
        try {
            File file = new File(USERS_DIR + File.separator + username + FILE_EXTENSION);

            if (!file.exists()) {
                return null;
            }

            Properties props = new Properties();
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            }

            return props;
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement du profil: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Checks if a profile exists for the given username.
     *
     * @param username The username
     * @return true if profile exists, false otherwise
     */
    public static boolean profileExists(String username) {
        File file = new File(USERS_DIR + File.separator + username + FILE_EXTENSION);
        return file.exists();
    }

    /**
     * Deletes a user profile.
     *
     * @param username The username
     * @return true if deletion was successful, false otherwise
     */
    public static boolean deleteProfile(String username) {
        File file = new File(USERS_DIR + File.separator + username + FILE_EXTENSION);
        if (file.exists()) {
            return file.delete();
        }
        return true;
    }
}