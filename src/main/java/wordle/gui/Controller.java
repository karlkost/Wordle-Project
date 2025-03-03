/**
 *
 */
package wordle.gui;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.classfile.instruction.BranchInstruction;
import java.nio.file.Files;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import wordle.WordValidator;

/**
 * the controller class
 */
public class Controller {

    // the FXML tags
    @FXML
    private GridPane grid;

    @FXML
    private GridPane keyboardRow1;

    @FXML
    private GridPane keyboardRow2;

    @FXML
    private GridPane keyboardRow3;


    // 2D array of labels to display the user's guesses
    private final Label[][] labels;

 
    // Arrays of Labels to display the keyboard
    private final Label[] keys;

    // 2D array of Strings to store the user's guesses
    private final String[][] guesses;

    // How many letters the word is
    private final int wordSize = 5;
    
    // The maximum number of guesses the user can use
    private final int maxGuesses = 6;

    // The position of the letter on the screen starting at index 0 (column number)
    private int letterPos = 0;
    
    // The position of the guess on the screen starting at index 0 (row number)
    private int guessPos = 0;

    // the word validator object
    private WordValidator wordValidator;

    /**
     * the controller class
     */
    public Controller() {
        labels = new Label[maxGuesses][wordSize];
        guesses = new String[maxGuesses][wordSize];
        keys = new Label[26];

        // calling the method that creates a file
        createFile();

        newGame();
    }

    /**
     * method to create a new file that stores the user's guesses
     */
    private void createFile() {

        // a try-catch statement for creating a new text file
        try {

            // creating a file object with a specified file location
            File file = new File("C:\\GitHub\\s25-pez-wordle-group1\\data\\guesses.txt");

            // checking for existence of the file
            if(file.createNewFile()) {
                System.out.println("File created: " + file.getName());
            } else {
                System.out.println("File Exists!");
            }

          // catching any possible exceptions for debugging
        } catch (IOException exception) {
            System.out.println("An Error Occurred!");
        }
    }

    /**
     * method for writing to a file with the user's guess
     * @param guess guess made by the user
     */
    private void writeFile(String guess) {

        // setting up the file path
        String directoryPath = "C:\\GitHub\\s25-pez-wordle-group1\\data";
        String fileName = "guesses.txt";
        String filePath = directoryPath + File.separator + fileName;

        // mechanism for writing to the file
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(guess);
            writer.newLine();
            System.out.println(guess + " is written to " + filePath);
        } catch (IOException error) {
            System.err.println("An error ocurred: " + error.getMessage());
        }

    }
    

    @FXML
    private void initialize() {

        // printing out the 2D array of guesses
        System.out.println(guesses);


        grid.setFocusTraversable(true);

        int labelIndex = 0;
        for (int i = 0; i < maxGuesses; i++) {
            for (int j = 0; j < wordSize; j++) {
                labels[i][j] = (Label) grid.getChildren().get(labelIndex);
                labelIndex++;
            }
        }

        ObservableList<Node> row1Keys = keyboardRow1.getChildren();
        int keyCount = 0;
        for (int i = 0; i < row1Keys.size(); i++) {
            keys[keyCount++] = (Label) row1Keys.get(i);
        }
        ObservableList<Node> row2Keys = keyboardRow2.getChildren();
        for (int i = 0; i < row2Keys.size(); i++) {
            keys[keyCount++] = (Label) row2Keys.get(i);
        }
        ObservableList<Node> row3Keys = keyboardRow3.getChildren();
        for (int i = 0; i < row3Keys.size(); i++) {
            keys[keyCount++] = (Label) row3Keys.get(i);
        }
    }

    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if (code.isLetterKey()) {
            if (letterPos < wordSize && guessPos < maxGuesses) {
                guesses[guessPos][letterPos] = code.toString();
                labels[guessPos][letterPos].setText(code.toString());
                letterPos++;
            }
        } else if (code == KeyCode.ENTER) {
            if (letterPos + 1 == maxGuesses) {
                String word = String.join("", guesses[guessPos]);
                // if word is valid, increment below otherwise don't
                guessPos++;
                letterPos = 0;

                System.out.println(word);

                // calling the writeFile() method with guess passed in
                writeFile(word);

                validateUserWord(word);
            }
        } else if (code == KeyCode.BACK_SPACE) {
            if (letterPos > 0) {
                letterPos--;
                guesses[guessPos][letterPos] = "";
                labels[guessPos][letterPos].setText("");
            }
        }
    }

    @FXML
    private void onMouseClicked(MouseEvent mouseEvent) {
        String letter = ((Label) mouseEvent.getSource()).getText();
        if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
            if (letterPos < wordSize && guessPos < maxGuesses) {
                guesses[guessPos][letterPos] = letter;
                labels[guessPos][letterPos].setText(letter);
                letterPos++;
            }
        } else if (letter.equals("ENTER")) {
            if (letterPos + 1 == maxGuesses) {
                String word = String.join("", guesses[guessPos]);
                // if word is valid, increment below otherwise don't
                guessPos++;
                letterPos = 0;

                System.out.println(word);

                // calling thr writeFile() method wtih guess passed on
                writeFile(word);
                validateUserWord(word);
            }
        } else if (letter.equals("BACK")) {
            if (letterPos > 0) {
                letterPos--;
                guesses[guessPos][letterPos] = "";
                labels[guessPos][letterPos].setText("");
            }
        }
    }

    private void addLetter(String letter) {

    }

    public void enterAdminMode(){
        // TODO
    }
    public void getHint() {
        // TODO
    }

    private void newGame() {
        wordValidator = new WordValidator();
        // TODO set to random word on new game
        wordValidator.setReferenceWord("apple");
    }
    public void toggleChallenge() {
        // TODO
    }
    public void updateFile() {
        // TODO
    }
    public void updateStats() {
        // TODO
    }

    private void validateUserWord(String guessedWord) {
        // TODO
        //if user word is confirmed a 'real word'
        checkUserGuess(guessedWord);
    }

    private void checkUserGuess(String guessedWord) {
        String wordCode = wordValidator.validateWord(guessedWord);
        for (int i = 0; i < guessedWord.length(); i++) {
            Label wordBox = labels[guessPos-1][i];
            if (wordCode.charAt(i) == '2') {
                //correct letter at correct position
                changeLabelColor(wordBox, "green");
            } else if (wordCode.charAt(i) == '1') {
                //correct letter at wrong position
                changeLabelColor(wordBox, "yellow");
            } else {
                //wrong letter
                changeLabelColor(wordBox, "grey");
            }
        }
    }

    private void changeLabelColor(Label currentLabel, String color) {
        currentLabel.setStyle("-fx-background-color: " + color + "; -fx-border-color: black; -fx-border-width: 2px;");
    } 
}
