/**
 * AdminController.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.database.*;
import wordle.database.records.*;

import java.util.ArrayList;
import java.util.List;


public class AdminController {

    @FXML
    private ListView<WordStat> wordsView;
    @FXML
    private ListView<LetterStat> lettersView;
    @FXML
    private ListView<GuessStat> guessesView;
    @FXML
    private ListView<UserStat> usersView;

    private WordleController wordleController;
    private Stage adminStage;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            fillLists();
        });
    }

    private void fillLists() {
        final int limit = 30;
        AdminStats stats = DatabaseManager.getAdminStats(limit);
        if (stats != null) {
            wordsView.getItems().setAll(stats.getWords());
            lettersView.getItems().setAll(stats.getLetters());
            guessesView.getItems().setAll(stats.getGuesses());
            usersView.getItems().setAll(stats.getUsers());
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
    public void getNewReferenceWords() {
        //getting information to process input words from controller
        int wordLength = wordleController.getWordLength();
        int gameCount  = wordleController.getGameCount();
        List<TextArea> textBoxes = new ArrayList<>();

        Stage wordInput = new Stage();
        VBox vBox = new VBox();

        for (int i = 0; i < gameCount; i++) {
            Label boxLabel = new Label("Game " + (i + 1));
            TextArea textArea = new TextArea();
            textBoxes.add(textArea);

            vBox.getChildren().addAll(new HBox(boxLabel, textArea));
        }
        Label errorLabel = new Label("");
        vBox.getChildren().add(new HBox(errorLabel));

        wordInput.setScene(new Scene(vBox, 300, 300));
        wordInput.show();


    }

}
