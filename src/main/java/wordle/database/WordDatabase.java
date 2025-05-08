/**
 * WordDatabase.java
 *
 * @author Michael Wood
 * Created: 3/3/2025
 */
package wordle.database;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class WordDatabase {

    private final List<String> allowedWords;
    private List<String> additionalWords;
    private List<String> excludedWords;

    private int wordLength;

    private final String DATA_FOLDER = "data/";

    public WordDatabase(String fileName) {
        allowedWords = new ArrayList<>();

        InputStream in = getClass().getClassLoader().getResourceAsStream(DATA_FOLDER + fileName);
        if (in == null) {
            System.out.println("Could not find resource: " + DATA_FOLDER + fileName);
        } else {
            try (Scanner reader = new Scanner(in)) {
                if (reader.hasNextLine()) {
                    String word = reader.nextLine().trim().toLowerCase();
                    wordLength = word.length();
                    allowedWords.add(word);
                }
                while (reader.hasNextLine()) {
                    String word = reader.nextLine().trim().toLowerCase();
                    if (word.length() == wordLength) {
                        allowedWords.add(word);
                    }
                }
            }
        }

        List<String>[] adminWords = DatabaseManager.getAdminWords(wordLength);
        additionalWords = adminWords[0];
        excludedWords = adminWords[1];
    }

    public void refresh() {
        List<String>[] adminWords = DatabaseManager.getAdminWords(wordLength);
        additionalWords = adminWords[0];
        excludedWords = adminWords[1];
    }

    public List<String> getValidWords() {
        List<String> validWords = new ArrayList<>();
        validWords.addAll(allowedWords);
        validWords.addAll(additionalWords);
        validWords.removeAll(excludedWords);
        return validWords;
    }

    public int getTotalWords() {
        return getValidWords().size();
    }

    /**
     * Generates a random index to retrieve a random word from the database
     * @return a word from the list
     */
    public String getNewWord() {
        List<String> validWords = getValidWords();

        Random generator = new Random();
        int index = generator.nextInt(validWords.size());
        return validWords.get(index);
    }

    /**
     * Returns a word at a given index
     *
     * @param index - location of the wanted word
     * @return a word from the list at the index
     */
    public String getWordAtIndex(int index) {
        if (index < 0 || index >= getValidWords().size()) {
            return "";
        } else {
            return getValidWords().get(index);
        }
    }

    /**
     * Determines if the word is a valid word in the dataset
     * @param word the word whose validity is being checked
     * @return true if valid, false if not
     */
    public boolean isValid(String word) {
        return getValidWords().contains(word.toLowerCase());
    }
}
