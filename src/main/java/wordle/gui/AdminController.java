/**
 * AdminController.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.gui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import wordle.database.*;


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

}
