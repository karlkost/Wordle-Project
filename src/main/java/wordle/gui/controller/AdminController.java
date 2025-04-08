/**
 * AdminController.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.stage.Stage;
import wordle.database.*;
import wordle.database.records.*;


public class AdminController {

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

}
