/**
 * WordDatabase.java
 *
 * @author Michael Wood
 * Created: 3/3/2025
 */
package wordle.database;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class WordDatabase {

    private final List<String> allowedWords;
    private final List<String> additionalWords;
    private final List<String> excludedWords;

    private int wordLength;

    private final String DATA_FOLDER = "data/";

    public WordDatabase(String fileName) {
        allowedWords = new ArrayList<>();

        try (Scanner reader = new Scanner(new File(DATA_FOLDER + fileName))) {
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
        } catch (IOException e) {
            System.out.println("Could not read the word file");
        }

        additionalWords = DatabaseManager.getWordsTable("additional_words", wordLength);
        excludedWords = DatabaseManager.getWordsTable("excluded_words", wordLength);
    }

    private List<String> getValidWords() {
        List<String> validWords = new ArrayList<>();
        validWords.addAll(allowedWords);
        validWords.addAll(additionalWords);
        validWords.removeAll(excludedWords);
        return validWords;
    }

    /**
     * Generates a random index to retrieve a random word from the database
     * @return a word from the list
     */
    public String getNewWord(){
        List<String> validWords = getValidWords();

        Random generator = new Random();
        int index = generator.nextInt(validWords.size());
        return validWords.get(index);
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
