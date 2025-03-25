package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class StatsController {
    @FXML
    private Label averageGuesses;
    @FXML
    private Label totalGuesses;

    private WordleController wordleController;
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void updateStats() {

    }

    public void resetStats() {

    }
}
