package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;
import wordle.database.records.BasicUserStats;

public class AchievementController {

    @FXML
    ImageView trophyOne;

    @FXML
    ImageView trophyTwo;

    @FXML
    ImageView trophyThree;

    private String username;

    
    private Stage achievementStage;
    private WordleController wordleController;


    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setAchievementStage(Stage achievementStage) {
        this.achievementStage = achievementStage;
    }

    public void random() {
        BasicUserStats userStats = DatabaseManager.getBasicUserStats(username);
        

    }


    
}
