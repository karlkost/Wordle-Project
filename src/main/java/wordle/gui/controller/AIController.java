package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import wordle.WordleGame;
import wordle.ai.AISolution;
import wordle.ai.MichaelAI;

import java.util.List;

public class AIController {

    @FXML
    private Slider delaySlider;
    @FXML
    private Slider gamesSlider;

    private WordleController wordleController;
    private List<WordleGame> games;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setGames(List<WordleGame> games) {
        this.games = games;
    }

    private int delay = 0;
    private int numGames = 1;

    @FXML
    private void onDelaySet() {
        int newDelay = (int) (delaySlider.getValue() * 1000);
        if (delay != newDelay) {
            delay = newDelay;
        }
    }

    @FXML
    private void onGamesSet() {
        int newGames = (int) gamesSlider.getValue();
        if (numGames != newGames) {
            numGames = newGames;
        }
    }

    @FXML
    private void runMichaelAI() {
        AISolution solution = new MichaelAI(wordleController, games);
        solution.run(numGames, delay);
    }

    @FXML
    private void runKarlAI() {
        // TODO
    }
}
