package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import wordle.WordleGame;
import wordle.ai.AISolution;

import java.util.List;

public class AIController {

    @FXML
    private Slider delaySlider;
    @FXML
    private Slider gamesSlider;

    @SuppressWarnings("unused")
    private WordleController wordleController;
    
    @SuppressWarnings("unused")
    private List<WordleGame> games;

    private int delay = 0;
    private int numGames = 1;
    private int multiplier = 1;
    private boolean debug = false;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setGames(List<WordleGame> games) {
        this.games = games;
    }

    @FXML
    @SuppressWarnings("unused")
    private void onDelaySet() {
        int newDelay = (int) (delaySlider.getValue() * 1000);
        if (delay != newDelay) {
            delay = newDelay;
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void onGamesSet() {
        var newGames = (int) gamesSlider.getValue();
        if (numGames != newGames) {
            numGames = newGames;
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void runMichaelAI() {
        //runAI(new MichaelAI(wordleController, games, debug));
    }

    @FXML
    @SuppressWarnings("unused")
    private void runKarlAI() {
        // TODO runAI(...);
    }

    @SuppressWarnings("unused")
    private void runAI(AISolution solution) {
        solution.run(numGames * multiplier, delay);
    }

    @FXML
    @SuppressWarnings("unused")
    private void setMultiplier() {
        if (multiplier == 1) {
            multiplier = 10;
        } else {
            multiplier = 1;
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void setDebugMode() {
        debug = !debug;
    }
}
