package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtil {

    // Δημιουργεί ένα νέο τυχαίο salt σε μορφή hex string
    public static String getSalt() {
        SecureRandom sr = new SecureRandom();
        byte[] salt = new byte[8]; // 8 bytes = 64 bits
        sr.nextBytes(salt);
        StringBuilder sb = new StringBuilder();
        for (byte b : salt) {
            sb.append(String.format("%02x", b)); // Μετατροπή byte σε hex
        }
        return sb.toString();
    }

    // Δημιουργεί το hash με MD5 του salt + password
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            String saltedPassword = salt + password; // salt μπροστά
            byte[] hash = md.digest(saltedPassword.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b)); // Μετατροπή byte σε hex
            }

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Σφάλμα κατά τη δημιουργία hash", e);
        }
    }
}
