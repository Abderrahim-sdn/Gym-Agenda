package Util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for secure password hashing and verification.
 * Uses SHA-256 with salt for password security.
 */
public class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;

    /**
     * Hashes a password with a randomly generated salt.
     *
     * @param password The plain text password to hash
     * @return A string containing the salt and hash separated by ':'
     * @throws RuntimeException if hashing fails
     */
    public static String hashPassword(String password) {
        try {
            // Generate a random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);

            // Hash the password with the salt
            byte[] hash = hashWithSalt(password, salt);

            // Encode both salt and hash in Base64 and combine them
            String saltString = Base64.getEncoder().encodeToString(salt);
            String hashString = Base64.getEncoder().encodeToString(hash);

            // Format: salt:hash
            return saltString + ":" + hashString;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    /**
     * Verifies a password against a stored hash.
     *
     * @param password The plain text password to verify
     * @param storedHash The stored hash (format: salt:hash)
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // Split the stored hash into salt and hash components
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return false;
            }

            // Decode the salt and hash
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            // Hash the provided password with the same salt
            byte[] actualHash = hashWithSalt(password, salt);

            // Compare the hashes
            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Hashes a password with a given salt using SHA-256.
     *
     * @param password The password to hash
     * @param salt The salt to use
     * @return The hashed password
     * @throws NoSuchAlgorithmException if SHA-256 is not available
     */
    private static byte[] hashWithSalt(String password, byte[] salt)
            throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(ALGORITHM);
        md.update(salt);
        return md.digest(password.getBytes());
    }

    /**
     * Simple test method to demonstrate usage.
     */
    public static void main(String[] args) {
        // Example usage
        String password = "mySecurePassword123";

        // Hash the password
        String hashedPassword = hashPassword(password);
        System.out.println("Hashed password: " + hashedPassword);

        // Verify correct password
        boolean isValid = verifyPassword(password, hashedPassword);
        System.out.println("Correct password verification: " + isValid);

        // Verify incorrect password
        boolean isInvalid = verifyPassword("wrongPassword", hashedPassword);
        System.out.println("Wrong password verification: " + isInvalid);
    }
}