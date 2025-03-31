package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import wordle.FileStorage;
import wordle.WordValidator;

public class StatsController {
    @FXML
    private Label averageGuesses;
    @FXML
    private Label totalGuesses;
    private int totalGuessesInt;
    private String username;
    private String word;

    private WordleController wordleController;
    private WordValidator wordValidator;
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setWordValidator(WordValidator wordValidator){
        this.wordValidator = wordValidator;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setReferenceWord() {
        this.word = wordValidator.getReferenceWord();
    }

    /**
     * Updates the user's stats
     */
    @FXML
    public void updateStats() {
        String[][] loadGuesses = FileStorage.loadGuesses(username, word);
        totalGuessesInt += loadGuesses[0].length;
        totalGuesses.setText(String.valueOf(totalGuessesInt));
        averageGuesses.setText(String.valueOf(loadGuesses[0].length / totalGuessesInt));
    }

    /**
     * Clears the stats of the user
     */
    public void resetStats() {
        FileStorage.resetStats(username);
    }
}
