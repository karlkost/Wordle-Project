package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;
import wordle.database.LetterStat;
import wordle.database.WordStat;

public class AdminController {

    @FXML
    private ListView<WordStat> wordsView;
    @FXML
    private ListView<LetterStat> lettersView;

    private WordleController wordleController;
    private Stage adminStage;

    @FXML
    private void initialize() {
        fillLists();
    }

    private void fillLists() {
        int limit = 20;
        // TODO FIX this to be async
        wordsView.getItems().addAll(DatabaseManager.getMostCommonWords(limit));
        lettersView.getItems().addAll(DatabaseManager.getMostCommonLetters(limit));
    }

    /**
     * wordleController instance to be used by adminController
     * @param wordleController the wordle controller
     */
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    /**
     * stage for the admin to be controller to be controlled by adminController
     * @param adminStage the admin stage 
     */
    public void setAdminStage(Stage adminStage) {
        this.adminStage = adminStage;
    }
    
}
