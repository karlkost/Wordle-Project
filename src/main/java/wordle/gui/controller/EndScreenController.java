package wordle.gui.controller;

import javafx.application.Platform;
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

import java.util.ArrayList;
import java.util.List;

public class EndScreenController {
    @FXML
    private GridPane gameGrid;

    private Stage endGameStage;
    private int gameCount;
    private WordleController wordleController;
    private List<WordleGame> games;

    public void setGameCount(int gameCount) {
        this.gameCount = gameCount;
    }

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void getWordleGames(List<WordleGame> games) {
        this.games = games;
    }

    public void setEndGameStage(Stage endGameStage) {
        this.endGameStage = endGameStage;
    }

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            List<Label> labels = new ArrayList<>();

            for(int gameIndex = 0; gameIndex < gameCount; gameIndex++) {
                WordleGame game = games.get(gameIndex);

                // Create a label for the word and its definition
                Label wordLabel = new Label();
                wordLabel.setText(game.getReferenceWord());
                wordLabel.setStyle("-fx-font-weight: bold; -fx-underline: true; -fx-font-size: 16px");
                wordLabel.setPadding(new Insets(0, 10, 0, 5));
                Label definition = new Label();
                definition.setText(game.getDefinition());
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
                if (game.isGameWon()) {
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
                int row = gameIndex / 2;
                int col = gameIndex % 2;
                gameGrid.add(vBox, col, row);

                // Bind VBox size to ensure it scales with the window
                vBox.prefWidthProperty().bind(gameGrid.widthProperty().divide(2));
                vBox.prefHeightProperty().bind(gameGrid.heightProperty().divide(2));
            }
        });
    }

    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode keyCode = keyEvent.getCode();
        if (keyCode == KeyCode.ENTER) {
            wordleController.newGame(); // Start a new game
        }
        endGameStage.close();
    }
}
