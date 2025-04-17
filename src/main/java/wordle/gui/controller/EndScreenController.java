package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import wordle.WordleGame;
import wordle.gui.Dictionary;

import java.util.ArrayList;
import java.util.List;

public class EndScreenController {
    @FXML
    private GridPane gameGrid;
    private WordleController wordleController;
    private Dictionary dictionary;
    private String word;
    private String definition;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void endGameScreen() {
        dictionary = new Dictionary();
        int gameCount = wordleController.getGameCount();
        List<String> referenceWords = wordleController.getReferenceWords();
        List<Label> labels = new ArrayList<>();

        for(int i = 0; i < gameCount; i++) {
            word = referenceWords.get(i);
            Label wordLabel = new Label();
            wordLabel.setPadding(new Insets(0, 10, 0, 5));
            Label definition = new Label();
            definition.setText(dictionary.fetchDefinition(referenceWords.get(i)));
            labels.add(wordLabel);
            labels.add(definition);
            VBox vBox = new VBox(wordLabel, definition);
            // adjusts the styles of all labels
            for (Label label: labels) {
                label.setTextAlignment(TextAlignment.CENTER);
                label.setAlignment(Pos.CENTER);
                label.setWrapText(true);
            }
            int row = i / 2;
            int col = i % 2;
            gameGrid.add(vBox, col, row);
        }
        referenceWords.clear();
    }
}
