/**
 *
 */
package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;

import wordle.WordValidator;

public class Controller {

    @FXML
    private GridPane grid;

    private final Label[][] labels;
    private final String[][] guesses;
    private final int wordSize = 5;
    private final int maxGuesses = 6;
    private int letterPos = 0;
    private int guessPos = 0;

    private WordValidator wordValidator;

    public Controller() {
        labels = new Label[maxGuesses][wordSize];
        guesses = new String[maxGuesses][wordSize];

        newGame();
    }

    @FXML
    private void initialize() {
        grid.setFocusTraversable(true);

        int labelIndex = 0;
        for (int i = 0; i < maxGuesses; i++) {
            for (int j = 0; j < wordSize; j++) {
                labels[i][j] = (Label) grid.getChildren().get(labelIndex);
                labelIndex++;
            }
        }
    }

    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if (code.isLetterKey()) {
            if (letterPos < wordSize) {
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
            if (letterPos < wordSize) {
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
                // TODO VALIDATE WORD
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
                changeLabelColor(wordBox, "-fx-background-color: green;");
            } else if (wordCode.charAt(i) == '1') {
                //correct letter at wrong position
                changeLabelColor(wordBox, "-fx-background-color: yellow;");
            } else {
                //wrong letter
                changeLabelColor(wordBox, "-fx-background-color: grey;");
            }
        }
    }

    private void changeLabelColor(Label currentLabel, String color) {
        currentLabel.setStyle(color + "-fx-border-color: black; -fx-border-width: 2px;");
    }
}
