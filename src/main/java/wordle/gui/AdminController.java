package wordle.gui;

import javafx.stage.Stage;

/**
 * the admin controller class
 */
public class AdminController {


    private WordleController wordleController;
    private Stage adminStage;



    // wordleController instance to be used by adminController
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    // stage for the admin to be controller to be controlled by adminController
    public void setAdminStage(Stage adminStage) {
        this.adminStage = adminStage;
    }


    
}
