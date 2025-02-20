package main.wordle;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.Math;
import java.util.ArrayList;
import java.util.Scanner;

public class FileReaderUtils {
    // the "database"
    ArrayList<String> words;

    /**
     * Generates a random index to retrieve a random word from the database
     * @return a word from the list
     */
    public String getNewWord(){
        int index = (int)(Math.random() * words.size());
        return words.get(index);
    }

    /**
     * adds the list of words from the text file into the arraylist
     * @param file the master file containing all of the possible words
     */
    public void createDatabase(File file) {
        words = new ArrayList();
        Scanner s = new Scanner("data/" + file);
        while (s.hasNext()) {
            words.add(s.next());
        }
    }
}
