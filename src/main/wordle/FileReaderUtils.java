package main.wordle;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.Math;
import java.util.ArrayList;
import java.util.Scanner;

public class FileReaderUtils {
    ArrayList<String> words = new ArrayList<String>();
    public String getNewWord(){
        int index = (int)(Math.random() * words.size());
        return words.get(index);
    }

    public void createDatabase(File file) {
        try {
            Scanner s = new Scanner(new File("data/wordle-full.txt"));
            while (s.hasNext()) {
                words.add(s.next());
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
