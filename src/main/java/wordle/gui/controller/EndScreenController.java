package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.WordleGame;

import java.util.List;

public class EndScreenController {
    @FXML
    private GridPane gameGrid;
    private WordleGame wordleGame;
    private WordleController wordleController;
    private String word;
    public void setWordleGame(WordleGame wordleGame) {
        this.wordleGame = wordleGame;
    }

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    private void setReferenceWordForGame() {
        word = wordleGame.getReferenceWord();
    }

    public void placeHolder() {
        int gameCount = wordleController.getGameCount();
        for(int i = 0; i < gameCount; i++) {
            Label wordLabel = new Label();
            Label definition = new Label();
            int row = i / 2;
            int col = i % 2;
            gameGrid.add(vBox, col, row);
        }
    }
}
