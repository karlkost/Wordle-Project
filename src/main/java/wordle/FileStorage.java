package wordle;

import java.io.*;

public class FileStorage {

    private static final String USER_DIR = "data/users/";

    public static boolean savePassword(String username, String password) {
        boolean saved = false;
        new File(USER_DIR).mkdir();
        if(new File(USER_DIR + HashUtil.hashUsername(username)).mkdir()) {
            String filename = USER_DIR + HashUtil.hashUsername(username) + "/p.dat";
            byte[] hashedPassword = HashUtil.hashPassword(password);
            try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filename))) {
                dos.writeInt(hashedPassword.length); // Store length first
                dos.write(hashedPassword); // Write actual hash bytes
            } catch (IOException e) {
                System.err.println("Error saving password: " + e.getMessage());
            }
            saved = true;
        }
        return saved;
    }

    public static byte[] loadPassword(String username) {
        String filename = USER_DIR + HashUtil.hashUsername(username) + "/p.dat";
        try (DataInputStream dis = new DataInputStream(new FileInputStream(filename))) {
            int length = dis.readInt(); // Read length first
            byte[] hashedPassword = new byte[length];
            dis.readFully(hashedPassword);
            return hashedPassword;
        } catch (IOException e) {
            return null;
        }
    }

    public static void saveStats(String username, String word, String[][] guesses) {
        String wordsDir = USER_DIR + HashUtil.hashUsername(username) + "/words/";
        new File(wordsDir).mkdir();
        try (PrintWriter writer = new PrintWriter(wordsDir + word + ".txt")) {
            writer.println(word);


        } catch (FileNotFoundException e) {
            System.out.println("ERROR");
        }
    }
}
