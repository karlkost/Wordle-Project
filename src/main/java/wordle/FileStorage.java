package wordle;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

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

    public static void saveStats(String username, String word, String[][] guesses, int guessCount) {
        if (username != null) {
            String userWordsDir = USER_DIR + HashUtil.hashUsername(username) + "/words/";
            // Save to user-specific directory
            saveStatsToFile(userWordsDir, word, guesses, guessCount);
        }

        String globalWordsDir = "data/words/"; // Global directory for all words
        // Save to global directory
        saveStatsToFile(globalWordsDir, word, guesses, guessCount);
    }

    private static void saveStatsToFile(String dir, String word, String[][] guesses, int guessCount) {
        List<String> data = loadPreviousUserStats(dir, word);
        File wordFile = new File(dir + word + ".txt");

        // Ensure directory exists
        new File(dir).mkdirs();

        try (PrintWriter writer = new PrintWriter(wordFile)) {
            writer.println(word);
            int gamesPlayed = 1;
            if (data != null) {
                gamesPlayed += Integer.parseInt(data.get(1));
                writer.println(gamesPlayed);
                for (int i = 2; i < data.size(); i++) {
                    writer.println(data.get(i));
                }
            } else {
                writer.println(gamesPlayed);
            }
            writer.println("Game " + gamesPlayed);
            writer.println(guessCount);
            for (int i = 0; i < guessCount; i++) {
                writer.println(String.join("", guesses[i]));
            }
        } catch (FileNotFoundException e) {
            System.out.println("There was an error saving stats for " + word);
        }
    }

    private static List<String> loadPreviousUserStats(String dir, String word) {
        List<String> data = null;
        File wordFile = new File(dir + word + ".txt");
        if (wordFile.exists()) {
            try {
                data = Files.readAllLines(wordFile.toPath());
            } catch (IOException e) {
                System.out.println("There was an error loading stats for " + word);
            }
        }
        return data;
    }


    /**
     * Load the guesses for a given word for a given user as a 2D array
     * where each entry in the outer array is an array with the guesses for that game.
     * @param username The username of whose stats are loaded
     * @param word The word with stats to load
     * @return returns a 2D array containing the guesses a user made for a given word.
     */
    public static String[][] loadGuesses(String username, String word) {
        String[][] stats = null;
        List<String> data = loadPreviousUserStats(username, word);
        if (data != null) {
            List<String[]> gameList = new ArrayList<>();
            int i = 0;

            while (i < data.size()) {
                if (data.get(i).startsWith("Game")) { // Found a new game
                    int numGuesses = Integer.parseInt(data.get(i + 1)); // Number of guesses
                    String[] guesses = new String[numGuesses];

                    // Store the guesses
                    for (int j = 0; j < numGuesses; j++) {
                        guesses[j] = data.get(i + 2 + j);
                    }

                    gameList.add(guesses);
                    i += 2 + numGuesses; // Move to next game entry
                } else {
                    i++; // Skip unrelated entries (like "paved" and "1")
                }
            }

            stats = gameList.toArray(new String[0][]);
        }
        return stats;
    }

    public static void resetStats(String username) {
        File folder = new File(USER_DIR + HashUtil.hashUsername(username) + "/words/");
        if (folder.exists()) {
            File[] files = folder.listFiles();
            if (files != null) { // Check if folder is not empty
                for (File file : files) {
                    file.delete();
                }
            }
            folder.delete(); // Delete the empty folder
        }
    }
}
