package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import wordle.ai.BadAI;
import wordle.ai.MichaelAI;
import wordle.game.WordleGame;
import wordle.ai.AISolution;

import java.util.List;

public class AIController {

    @FXML
    private Slider delaySlider;
    @FXML
    private Slider gamesSlider;

    private WordleController wordleController;
    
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
    private void onDelaySet() {
        int newDelay = (int) (delaySlider.getValue() * 1000);
        if (delay != newDelay) {
            delay = newDelay;
        }
    }

    @FXML
    private void onGamesSet() {
        var newGames = (int) gamesSlider.getValue();
        if (numGames != newGames) {
            numGames = newGames;
        }
    }

    @FXML
    private void runMichaelAI() {
        runAI(new MichaelAI(wordleController, games, debug));
    }

    @FXML
    private void runKarlAI() {
        //runAI(new BadAI(wordleController, games));
    }

    private void runAI(AISolution solution) {
        solution.run(numGames * multiplier, delay);
    }

    @FXML
    private void setMultiplier() {
        if (multiplier == 1) {
            multiplier = 10;
        } else {
            multiplier = 1;
        }
    }

    @FXML
    private void setDebugMode() {
        debug = !debug;
    }
}
