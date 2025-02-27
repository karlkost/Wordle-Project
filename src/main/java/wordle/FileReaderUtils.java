package wordle;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.Math;
import java.net.URL;
import java.util.ArrayList;
import java.util.Scanner;

public class FileReaderUtils {
    // the "database"
    public ArrayList<String> words;

    /**
     * Generates a random index to retrieve a random word from the database
     * @return a word from the list
     */
    public String getNewWord(){
        int index = (int)(Math.random() * words.size());
        return words.get(index);
    }

    public boolean checkActualWord(String guess) {
        for (String s: words) {
            if(s.equalsIgnoreCase(guess)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds the list of words from the text file into the arraylist
     * @param file the master file containing all the possible words
     */
    public void createDatabase(File file){
        words = new ArrayList();
        try {
            Scanner s = new Scanner(file);
            if (file.exists()) {
                while (s.hasNext()) {
                    words.add(s.next());
                }
                System.out.println("File was created.");
            } else {
                throw new FileNotFoundException();
            }
        } catch (FileNotFoundException e) {
            System.err.println("File was not valid");
        }
    }

    public void createDatabase() {
        URL resourceUrl = FileReaderUtils.class.getResource("/data/wordle-full.txt");
        if (resourceUrl != null) {
            File file = new File(resourceUrl.getFile());
            createDatabase(file);
        }
    }
}
