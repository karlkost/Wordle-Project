package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import wordle.game.WordleGame;
import wordle.gui.Dictionary;

import java.util.ArrayList;
import java.util.List;

public class EndScreenController {
    @FXML
    private GridPane gameGrid;
    private Stage endGameStage;
    private WordleController wordleController;
    private Dictionary dictionary;
    private List<WordleGame> games;
    private String word;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void getWordleGames(List<WordleGame> games) {
        this.games = games;
    }

    public void setEndGameStage(Stage endGameStage) {
        this.endGameStage = endGameStage;
    }

    public void endGameScreen() {
        dictionary = new Dictionary();
        int gameCount = wordleController.getGameCount();
        List<String> referenceWords = wordleController.getWordsForGame();
        List<Label> labels = new ArrayList<>();

        for(int i = 0; i < gameCount; i++) {
            word = referenceWords.get(i);

            // Create a label for the word and its definition
            Label wordLabel = new Label();
            wordLabel.setText(word);
            wordLabel.setStyle("-fx-font-weight: bold; -fx-underline: true; -fx-font-size: 16px");
            wordLabel.setPadding(new Insets(0, 10, 0, 5));
            Label definition = new Label();
            definition.setText(dictionary.fetchDefinition(referenceWords.get(i)));
            definition.setStyle("-fx-font-size: 15px; -fx-text-fill: black;");
            labels.add(wordLabel);
            labels.add(definition);

            // VBox to display the word and its definition
            VBox vBox = new VBox(wordLabel, definition);
            vBox.setFocusTraversable(true);
            vBox.setAlignment(Pos.CENTER);
            vBox.setPrefSize(100, 100);

            // coloring of the grid for wins and losses
            // lightgreen for win, lightcoral for loss
            if (games.get(i).isGameWon()) {
                vBox.setStyle("-fx-background-color: lightgreen; -fx-border-color: black; -fx-border-width: 2px;");
            } else {
                vBox.setStyle("-fx-background-color: lightcoral; -fx-border-color: black; -fx-border-width: 2px;");
            }

            // adjusts the styles of all labels
            for (Label label: labels) {
                label.setTextAlignment(TextAlignment.CENTER);
                label.setAlignment(Pos.CENTER);
                label.setWrapText(true);
            }
            int row = i / 2;
            int col = i % 2;
            gameGrid.add(vBox, col, row);

            // Bind VBox size to ensure it scales with the window
            vBox.prefWidthProperty().bind(gameGrid.widthProperty().divide(2));
            vBox.prefHeightProperty().bind(gameGrid.heightProperty().divide(2));
        }
        referenceWords.clear();
    }

    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode keyCode = keyEvent.getCode();
        if (keyCode == KeyCode.ENTER) {
            wordleController.newGame(); // Start a new game
            endGameStage.close();
        } else {
            endGameStage.close(); // Close the end game screen
        }
    }
}
