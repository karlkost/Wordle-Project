package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class KeyLogController {

    @FXML
    private ListView<Object> keyListView;

    private int gameId;

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            // TODO
        });
    }
}
