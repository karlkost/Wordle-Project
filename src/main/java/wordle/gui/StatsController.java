package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import wordle.FileStorage;

public class StatsController {
    @FXML
    private Label averageGuesses;
    @FXML
    private Label totalGuesses;
    private String username;
    private String word;


    private WordleController wordleController;
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setReferenceWord(String word) {
        this.word = word;
    }
    public void updateStats() {
        FileStorage.loadGuesses(username, word);

    }

    public void resetStats() {
        FileStorage.resetStats(username);
    }
}
