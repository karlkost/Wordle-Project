/**
 * AdvancedUserStatsController.java
 *
 * @author Michael Wood
 * Created: 4/14/2025
 */
package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import wordle.database.DatabaseManager;
import wordle.database.records.*;

public class AdvancedUserStatsController {

    @FXML
    private ListView<WordStat> wordsView;
    @FXML
    private ListView<LetterStat> lettersView;
    @FXML
    private ListView<GuessStat> guessesView;
    @FXML
    private TreeView<Object> gameTreeView;

    private String username;

    public void setUsername(String username) {
        this.username = username;
    }

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            loadStats();
        });
    }

    private void loadStats() {
        final int limit = 30;
        UserStats stats = DatabaseManager.getUserStats(username, limit);
        if (stats != null) {
            fillLists(stats);
            loadGameStats(stats);
        }
    }

    private void fillLists(UserStats stats) {
        wordsView.getItems().setAll(stats.getWords());
        lettersView.getItems().setAll(stats.getLetters());
        guessesView.getItems().setAll(stats.getGuesses());
    }

    private void loadGameStats(UserStats stats) { // todo duplicated code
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
}
