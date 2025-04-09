/**
 * AdminController.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.database.*;
import wordle.database.records.*;

import java.util.ArrayList;
import java.util.List;


public class AdminController {

    @FXML
    private ListView<String> additionalWordListView;
    @FXML
    private ListView<String> excludedWordListView;
    @FXML
    private ListView<WordStat> wordsView;
    @FXML
    private ListView<LetterStat> lettersView;
    @FXML
    private ListView<GuessStat> guessesView;
    @FXML
    private ListView<UserStat> usersView;
    @FXML
    private TreeView<Object> gameTreeView;

    private WordleController wordleController;
    private Stage adminStage;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            loadStats();
        });
    }

    private void loadStats() {
        final int limit = 30;
        AdminStats stats = DatabaseManager.getAdminStats(limit);
        if (stats != null) {
            fillLists(stats);
            loadGameStats(stats);
        }
    }

    private void fillLists(AdminStats stats) {
        wordsView.getItems().setAll(stats.getWords());
        lettersView.getItems().setAll(stats.getLetters());
        guessesView.getItems().setAll(stats.getGuesses());
        usersView.getItems().setAll(stats.getUsers()); // TODO feature to click on user in list to open their individual stats
    }

    private void loadGameStats(AdminStats stats) {
        TreeItem<Object> rootItem = new TreeItem<>("Games");
        rootItem.setExpanded(true);
        gameTreeView.setRoot(rootItem);

        for (GameStat game : stats.getGames()) {
            TreeItem<Object> gameItem = new TreeItem<>(game);
            rootItem.getChildren().add(gameItem);

            for (GameGuessStat guess : game.getGuesses()) {
                gameItem.getChildren().add(new TreeItem<>(guess));
            }
        }
    }

    /**
     * wordleController instance to be used by adminController
     *
     * @param wordleController the wordle controller
     */
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    /**
     * stage for the admin to be controller to be controlled by adminController
     *
     * @param adminStage the admin stage
     */
    public void setAdminStage(Stage adminStage) {
        this.adminStage = adminStage;
    }

    @FXML
    private void getNewReferenceWords() {
        //getting information to process input words from controller
        int wordLength = wordleController.getWordLength();
        int gameCount  = wordleController.getGameCount();
        List<TextField> textBoxes = new ArrayList<>();

        Stage wordInput = new Stage();
        VBox vBox = new VBox();
        GridPane gridPane = new GridPane();
        vBox.getChildren().add(gridPane);

        for (int i = 0; i < gameCount; i++) {
            Label gameLabel = new Label("Game " + (i + 1));
            gameLabel.setPadding(new Insets(0, 10, 0, 5));
            TextField wordField = new TextField();
            textBoxes.add(wordField);
            HBox hBox = new HBox(gameLabel, wordField);
            hBox.setPadding(new Insets(10, 5, 10, 0));

            int row = i / 2;
            int col = i % 2;
            gridPane.add(hBox, col, row);
        }

        Label errorLabel = new Label("");
        HBox hBox = new HBox(errorLabel);
        hBox.setPadding(new Insets(5, 0, 5, 0));
        hBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(hBox);

        Button enterBtn = getButton(textBoxes, wordLength, errorLabel);
        hBox = new HBox(enterBtn);
        hBox.setPadding(new Insets(0, 0, 10, 0));
        hBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(hBox);

        wordInput.setScene(new Scene(vBox));
        wordInput.show();
    }

    private Button getButton(List<TextField> textBoxes, int wordLength, Label errorLabel) {
        Button enterBtn = new Button("Enter Word(s)");

        enterBtn.setOnAction(event -> {
            boolean properWords = true;
            List<String> inputWords = new ArrayList<>();
            //ensures all words have the proper length
            for (TextField txtField : textBoxes) {
                String currentWord = txtField.getText();
                if (currentWord.length() != wordLength && !currentWord.isEmpty()) { // TODO: Check if in WordDatabase
                    properWords = false;
                }
                inputWords.add(txtField.getText());
            }
            //if all words have the proper word length for the game
            if (properWords) {
                errorLabel.setText("");
                //add the words to the queue
                wordleController.addReferenceWordQueue(inputWords);
            } else {
                //error message
                errorLabel.setText("Improper Word Inputted");
            }
        });

        return enterBtn;
    }
}
