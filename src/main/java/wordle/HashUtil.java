package wordle;

import com.kosprov.jargon2.api.Jargon2;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {

    public static String hashUsername(String username) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(username.getBytes(StandardCharsets.UTF_8));

            // Convert bytes to a hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString(); // Return the hashed username
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("❌ SHA-256 Algorithm not found!", e);
        }
    }

    public static String hashPassword(String password) {
        Jargon2.Hasher hasher = Jargon2.jargon2Hasher()
                .type(Jargon2.Type.ARGON2id) // Use Argon2id (best for passwords)
                .memoryCost(65536)  // Memory usage (64MB)
                .timeCost(3)        // Number of iterations (3 is a good balance)
                .parallelism(4)     // Parallel threads (match CPU cores)
                .saltLength(16)     // 16-byte salt for security
                .hashLength(32);    // 32-byte output hash

        return hasher.password(password.getBytes()).encodedHash();
    }

    public static boolean verifyPassword(String password, String hashedPassword) {
        return Jargon2.jargon2Verifier()
                .password(password.getBytes())
                .hash(hashedPassword)
                .verifyEncoded();
    }
}
