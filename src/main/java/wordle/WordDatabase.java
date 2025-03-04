package wordle;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class WordDatabase {

    private List<String> words;

    public WordDatabase() {
        this("wordle-full.txt");
    }

    public WordDatabase(String fileName) {
        setFile(fileName);
    }

    private List<String> readFile(File file) {
        List<String> words = new ArrayList<>();
        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNext()) {
                words.add(reader.next());
            }
            System.out.println("File has been loaded.");
        } catch (FileNotFoundException e) {
            System.err.println("File was not valid");
        }
        return words;
    }

    /**
     * Generates a random index to retrieve a random word from the database
     * @return a word from the list
     */
    public String getNewWord(){
        Random generator = new Random();
        int index = generator.nextInt(words.size());
        return words.get(index);
    }

    /**
     * Determines if the word is a valid word in the dataset
     * @param word the word whose validity is being checked
     * @return true if valid, false if not
     */
    public boolean isValid(String word) {
        boolean valid = false;
        for (int i = 0; !valid && i < words.size(); i++) {
            if (words.get(i).equalsIgnoreCase(word)) {
                valid = true;
            }
        }
        return valid;
    }

    /**
     * Sets the file to be used for the database
     * @param fileName the file containing words for wordle
     */
    public void setFile(String fileName) {
        words = readFile(new File("data/" + fileName));
    }
}
