package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import wordle.database.DatabaseManager;
import wordle.database.records.KeyLog;

public class KeyLogController {

    @FXML
    private ListView<KeyLog> keyListView;

    private int gameId;

    public void setGameId(int gameId) {
        this.gameId = gameId;
        Platform.runLater(() -> {
            keyListView.getItems().setAll(DatabaseManager.getKeyLogs(gameId));
        });
    }
}
