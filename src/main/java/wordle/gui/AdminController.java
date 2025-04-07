package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class AdminController {

    @FXML
    private ListView<String> wordsView;
    @FXML
    private ListView<String> lettersView;

    private WordleController wordleController;
    private Stage adminStage;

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
