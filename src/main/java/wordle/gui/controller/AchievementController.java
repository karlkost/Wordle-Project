package wordle.gui.controller;

import java.net.URL;

import org.controlsfx.control.Notifications;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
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

    URL url = getClass().getResource("/assets/gold_trophy.png");
    Image achievementOne = new Image(url.toExternalForm());
    ImageView achievementOneImageView = new ImageView(new Image(url.toExternalForm()));




    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setAchievementStage(Stage achievementStage) {
        this.achievementStage = achievementStage;
    }

    @FXML
    private void initialize() {
        Platform.runLater(this::loadAchievements);
    }

    public void setUsername(String username) {
        this.username = username;
    }


    /**
     * method for updating the achievements window
     */
    public void loadAchievements() {

        BasicUserStats userStats = DatabaseManager.getBasicUserStats(username);
        int totalWins = (int) Math.round(userStats.getPercentGamesWon() * userStats.getTotalGames() / 100.0);

        System.out.println(totalWins);

        if(totalWins >= 1) {
            if (url != null) {
                trophyOne.setImage(achievementOne);
            } else {
                System.out.println("Image not found");
            }
        
        }
    }

    /**
     * method to show the first win
     */
    public void showFirstAchievement() {

        achievementOneImageView.setFitHeight(48);
        achievementOneImageView.setFitWidth(48);

        Notifications.create()
            .title("Achievement 1 Unlocked")
            .text("Congratulations on your First Win!")
            .graphic(achievementOneImageView)
            .hideAfter(Duration.seconds(3))
            .position(Pos.BOTTOM_RIGHT)
            .show();
    }




    
}
