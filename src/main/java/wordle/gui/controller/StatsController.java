package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import wordle.database.*;

public class StatsController {

    @FXML
    private Label totalGuessesLabel;
    @FXML
    private Label averageGuessesLabel;
    @FXML
    private Label totalGamesLabel;
    @FXML
    private Label currentStreakLabel;
    @FXML
    private Label bestStreakLabel;

    @FXML
    private WordleController wordleController;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }
}
