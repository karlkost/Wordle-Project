package wordle.gui.controller;

import javafx.fxml.FXML;
import wordle.WordleGame;
import wordle.ai.AISolution;
import wordle.ai.MichaelAI;

import java.util.List;

public class AIController {

    private WordleController wordleController;
    private List<WordleGame> games;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setGames(List<WordleGame> games) {
        this.games = games;
    }

    @FXML
    private void runMichaelAI() {
//        int numGames = 10;
//        AISolution solution = new MichaelAI(wordleController, games);
//        solution.run(numGames);
    }

    @FXML
    private void runKarlAI() {
        // TODO
    }
}
