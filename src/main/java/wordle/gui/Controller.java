/**
 *
 */
package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;

public class Controller {

    @FXML
    private GridPane grid;

    private final Label[][] labels;
    private final int wordSize = 5;
    private final int maxGuesses = 6;
    private int letterPos = 0;
    private int guessPos = 0;

    public Controller() {
        labels = new Label[maxGuesses][wordSize];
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
            labels[guessPos][letterPos].setText(code.toString());
            letterPos++;
        }
        if (code == KeyCode.ENTER) {
            if (letterPos + 1 == maxGuesses) {
                guessPos++;
                letterPos = 0;
            }
        }
    }

    public void enterAdminMode(){
        // TODO
    }
    public void getHint() {
        // TODO
    }

    public void newGame() {
        // TODO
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
    public void validateWord() {
        // TODO
    }
}
