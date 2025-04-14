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
import javafx.scene.control.TreeView;

public class AdvancedUserStatsController {

    @FXML
    private ListView<String> wordsView;
    @FXML
    private ListView<String> lettersView;
    @FXML
    private ListView<String> guessesView;
    @FXML
    private TreeView<String> gameTreeView;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {

        });
    }
}
