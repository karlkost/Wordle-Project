package wordle.gui;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;


/**
 * the admin controller class
 */
public class AdminController {


    // the WordleController and Stage variables
    private WordleController wordleController;    
    private Stage adminStage;

    /*
     * the most commonly guessed word label
     */
    @FXML
    private Label mostCommon;

    /**
     * the least commonly guessed word label
     */
    @FXML
    private Label leastCommon;

    /**
     * the most commonly guessed letter label
     */
    @FXML
    private Label mostCommonLetter;

    /**
     * the least commonly guessed letter label
     */
    @FXML
    private Label leastCommonLetter;


    /**
     * the root pane of the window
     */
    @FXML
    private Pane rootPane;

    /**
     * method for intiializing the JavaFX window
     */
    public void initialize() {

        // reading all the guesses from the user
        List<String> userGuesses = readTextFileString("C:\\GitHub\\s25-pez-wordle-group1\\data\\guesses.txt");
        List<Character> characterList = readTextFileLetter("C:\\GitHub\\s25-pez-wordle-group1\\data\\guesses.txt");

        // checking if mostCommon and leastCommon is null or not
        if(mostCommon != null && leastCommon != null) {
            mostCommon.setText("Not Available");
            leastCommon.setText("Not Available");
        }

        if(mostCommonLetter != null && leastCommonLetter != null) {
            mostCommonLetter.setText("Not Available");
            leastCommonLetter.setText("Not Available");
        }
        
        // setting the most commonly guessed word
        String mostCommonWord = mostGuessedWord(userGuesses);
        mostCommon.setText(mostCommonWord);

        // setting the least commonly guessed word
        String leastCommonWord = leastGuessedWord(userGuesses);
        leastCommon.setText(leastCommonWord);

        // setting the most commonly guessed character
        Character mostCommonCharacter = mostGuessedCharacter(characterList);
        mostCommonLetter.setText(mostCommonCharacter.toString());

        // setting the least commonly guessed character
        Character leastCommonCharacter = leastGuessedLetter(characterList);
        leastCommonLetter.setText(leastCommonCharacter.toString());


    }


    /**
     * method that reads a text file of guesses
     * @param fileName
     * @return list of guesses
     */
    public List<String> readTextFileString(String fileName) {

        // an array list to store all the strings
        List<String> guesses = new ArrayList<>();

        // reading all the lines in the text file of guesses
        try(BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String fileLine;
            while((fileLine = br.readLine()) != null) {
                guesses.add(fileLine);
            }

        } catch(IOException exception) {
            System.out.println("File Not Found!");
        }

        // returning the list of guesses
        return guesses;

    }

    /**
     * method for reading a text file and returning a list of letters
     * @param fileName the name of the file
     * @return a list of characters
     */
    public List<Character> readTextFileLetter(String fileName) {

        // an array list to store all the characters
        List<Character> guessCharacters = new ArrayList<>();

        // reading all the guesses from the user
        List<String> userGuesses = readTextFileString("C:\\GitHub\\s25-pez-wordle-group1\\data\\guesses.txt");

        // for looping through the guesses
        for(int i = 0; i < userGuesses.size(); i++) {
            char[] letters = userGuesses.get(i).toCharArray();
            for(int j = 0; j < letters.length; j++) {
                guessCharacters.add(letters[j]);
            }

        }

        // returning the list of characters
        return guessCharacters;

    }

    /**
     * method for returning most guessed word
     * @param guesses the list of guesses
     * @return the most guessed word
     */
    public String mostGuessedWord(List<String> guesses) {

        // handling if the guesses is null or not
        if(guesses == null || guesses.isEmpty()) {
            return null;
        }

        Map<String, Integer> frequencyMap = new HashMap<String, Integer>();
        for(int i = 0; i < guesses.size(); i++) {
            if(frequencyMap.containsKey(guesses.get(i))) {
                frequencyMap.put(guesses.get(i), frequencyMap.get(guesses.get(i)) + 1);
            } else {
                frequencyMap.put(guesses.get(i), 1);
            }
        }

        // the most guessed string
        String mostGuessed = null;
        int maxCount = 0;

        // for looping through the entries
        for(Map.Entry<String, Integer> entry : frequencyMap.entrySet()) {
            if(entry.getValue() > maxCount) {
                mostGuessed = entry.getKey();
                maxCount = entry.getValue();
            }
        }

        // returning the most guessed word
        return mostGuessed;

    }


    /**
     * method for finding the most guessed character
     * @param guesses the list of guesses
     * @return the character
     */
    public Character mostGuessedCharacter(List<Character> guesses) {
        
        // handling if the guesses is null or not
        if(guesses == null || guesses.isEmpty()) {
            return null;
        }

        Map<Character, Integer> frequencyMap = new HashMap<Character, Integer>();
        for(int i = 0; i < guesses.size(); i++) {
            if(frequencyMap.containsKey(guesses.get(i))) {
                frequencyMap.put(guesses.get(i), frequencyMap.get(guesses.get(i)) + 1);
            } else {
                frequencyMap.put(guesses.get(i), 1);
            }
        }

        // the most guessed string
        Character mostGuessedCharacter = null;
        int maxCount = 0;

        // for looping through the entries
        for(Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            if(entry.getValue() > maxCount) {
                mostGuessedCharacter = entry.getKey();
                maxCount = entry.getValue();
            }
        }

        // returning the most guessed word
        return mostGuessedCharacter;

    }

    /**
     * method for returning least guessed word
     * @param guesses the list of guesses
     * @return the least guessed word
     */
    public String leastGuessedWord(List<String> guesses) {
        // handling if the guesses is null or not
        if(guesses == null || guesses.isEmpty()) {
            return null;
        }

        Map<String, Integer> frequencyMap = new HashMap<String, Integer>();
        for(int i = 0; i < guesses.size(); i++) {
            if(frequencyMap.containsKey(guesses.get(i))) {
                frequencyMap.put(guesses.get(i), frequencyMap.get(guesses.get(i)) + 1);
            } else {
                frequencyMap.put(guesses.get(i), 1);
            }
        }

        // the most guessed string
        String mostGuessed = null;
        int minCount = Integer.MAX_VALUE;

        // for looping through the entries
        for(Map.Entry<String, Integer> entry : frequencyMap.entrySet()) {
            if(entry.getValue() <  minCount) {
                mostGuessed = entry.getKey();
                minCount = entry.getValue();
            }
        }

        // returning the most guessed word
        return mostGuessed;
    }

    /**
     * method for least guessed letter
     * @param guesses the list of guesses
     * @return the least guessed character
     */
    public Character leastGuessedLetter(List<Character> guesses) {

        // handling if the guesses is null or not
        if(guesses == null || guesses.isEmpty()) {
            return null;
        }

        Map<Character, Integer> frequencyMap = new HashMap<Character, Integer>();
        for(int i = 0; i < guesses.size(); i++) {
            if(frequencyMap.containsKey(guesses.get(i))) {
                frequencyMap.put(guesses.get(i), frequencyMap.get(guesses.get(i)) + 1);
            } else {
                frequencyMap.put(guesses.get(i), 1);
            }
        }

        // the most guessed string
        Character leastGuessedCharacter = null;
        int minCount = Integer.MAX_VALUE;

        // for looping through the entries
        for(Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            if(entry.getValue() < minCount) {
                leastGuessedCharacter = entry.getKey();
                minCount = entry.getValue();
            }
        }

        // returning the most guessed word
        return leastGuessedCharacter;
    }

    /**
     * wordleController instance to be used by adminController
     * @param wordleController the wordle controller
     */
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    /**
     * stage for the admin to be controller to be controlled by adminController
     * @param adminStage the admin stage 
     */
    public void setAdminStage(Stage adminStage) {
        this.adminStage = adminStage;
    }

    /**
     * method for closing the administrator window
     */
    public void closeAdminWindow() {
        if(adminStage != null) {
            adminStage.close();
        }
    }
    
}
