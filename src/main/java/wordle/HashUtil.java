package wordle;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import com.kosprov.jargon2.api.Jargon2;

public class HashUtil {

    public static String hashUsername(String username) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(username.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 Algorithm not found", e);
        }
    }

    public static byte[] hashPassword(String password) {
        Jargon2.Hasher hasher = Jargon2.jargon2Hasher()
                .type(Jargon2.Type.ARGON2id)
                .memoryCost(65536) // 64MB memory
                .timeCost(3)        // 3 iterations
                .parallelism(4)     // 4 threads
                .saltLength(16)     // 16-byte salt
                .hashLength(32);    // 32-byte hash

        String encodedHash = hasher.password(password.getBytes(StandardCharsets.UTF_8)).encodedHash();
        return encodedHash.getBytes(StandardCharsets.UTF_8); // Convert hash string to bytes
    }

    /**
     * method for verfiying the password entered by the user
     * @param password the password being 
     * @param storedHashBytes the stored hash bytes
     * @return if the password is valid or not
     */
    public static boolean verifyPassword(String password, byte[] storedHashBytes) {
        
        // the valid variable set to false
        boolean valid = false;

        if (storedHashBytes != null) {
            String storedHash = new String(storedHashBytes, StandardCharsets.UTF_8);
            valid = Jargon2.jargon2Verifier()
                    .password(password.getBytes(StandardCharsets.UTF_8))
                    .hash(storedHash)
                    .verifyEncoded();
        }
        return valid;
    }

}
