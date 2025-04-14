package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import wordle.WordleGame;
import wordle.gui.Dictionary;

import java.util.List;

public class EndScreenController {
    @FXML
    private GridPane gameGrid;
    private WordleGame wordleGame;
    private WordleController wordleController;
    private Dictionary dictionary;
    private String word;
    private String definition;
    public void setWordleGame(WordleGame wordleGame) {
        this.wordleGame = wordleGame;
    }

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void endGameScreen() {
        dictionary = new Dictionary();
        int gameCount = wordleController.getGameCount();
        List<String> referenceWords = wordleController.getReferenceWords();
        for(int i = 0; i < gameCount; i++) {
            word = referenceWords.get(i);
            definition =
            Label wordLabel = new Label();
            Label definition = new Label();
            wordLabel.setText(word);
            definition.setText(definition);
            int row = i / 2;
            int col = i % 2;
            gameGrid.add(gameGrid, col, row);
        }

        referenceWords.clear();
    }
}
