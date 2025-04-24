package wordle.gui.controller;

import java.io.IOException;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;
import wordle.database.records.BasicUserStats;

public class UserStatsController {

    @FXML
    private Label totalGuessesLabel;
    @FXML
    private Label averageGuessesLabel;
    @FXML
    private Label totalGamesLabel;
    @FXML
    private Label currentStreakLabel;
    @FXML
    private Label bestStreakLabel;
    @FXML
    private Label gamesWonLabel;
    @FXML
    private Arc progressArc;
    @FXML
    private Circle baseCircle;
    @FXML
    private AnchorPane arcPane;

    private WordleController wordleController;


    private Button statsButton;
    private Stage statsStage;
    private String username;
    private AchievementController achievementController;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            loadStats();
        });
    }

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    private void loadStats() {
        BasicUserStats userStats = DatabaseManager.getBasicUserStats(username);
        totalGuessesLabel.setText(String.valueOf(userStats.getTotalGuesses()));
        averageGuessesLabel.setText(String.format("%.2f", userStats.getAverageGuesses()));
        totalGamesLabel.setText(String.valueOf(userStats.getTotalGames()));
        currentStreakLabel.setText(String.valueOf(userStats.getCurrentStreak()));
        bestStreakLabel.setText(String.valueOf(userStats.getBestStreak()));

        // aligns the circle and the arc to the center
        baseCircle.centerXProperty().bind(arcPane.widthProperty().divide(2));
        baseCircle.centerYProperty().bind(arcPane.heightProperty().divide(2));
        progressArc.centerXProperty().bind(arcPane.widthProperty().divide(2));
        progressArc.centerYProperty().bind(arcPane.heightProperty().divide(2));

        // calculates the position of the label, so it is centered in the circle
        gamesWonLabel.layoutXProperty().unbind();
        gamesWonLabel.layoutYProperty().unbind();
        gamesWonLabel.setLayoutX(arcPane.getWidth() / 2 - gamesWonLabel.getWidth() / 2);
        gamesWonLabel.setLayoutY(arcPane.getHeight() / 2 - gamesWonLabel.getHeight() / 2);

        double winPercentage = userStats.getPercentGamesWon();
        gamesWonLabel.setText(String.format("%.2f%%", winPercentage));
        progressArc.setLength(360 * (winPercentage / 100.0));
        gamesWonLabel.setText(String.format("%.2f%%", userStats.getPercentGamesWon()));
    }

    public void setStatsButton(Button statsButton) {
        this.statsButton = statsButton;
    }

    public void setStatsStage(Stage statsStage) {
        this.statsStage = statsStage;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @FXML
    private void openAdvancedStats() {
        Stage advancedStatsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/advanced_user_stats.fxml"));
            Parent pane = loader.load();
            AdvancedUserStatsController controller = loader.getController();
            controller.setUsername(username);
            advancedStatsStage.setScene(new Scene(pane));
            advancedStatsStage.setTitle("Advanced Stats");
            advancedStatsStage.setResizable(false);
            advancedStatsStage.setAlwaysOnTop(true);
            statsStage.close();
            if (statsButton != null) {
                statsButton.setDisable(true);
                advancedStatsStage.setOnCloseRequest(e -> statsButton.setDisable(false));
            }
            advancedStatsStage.show();
        } catch (IOException e) {
            System.out.println("There was an error reading the Advanced User Stats FXML file, please try again");
        }
    }

    /**
     * method for opening the achievements
     */
    @FXML
    private void openAchievementsMenu() {

        // creating a achievement stage
        Stage achievementStage = new Stage();

        try {
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/achievements.fxml"));
            Parent pane = loader.load();

            AchievementController controller = loader.getController();
            this.achievementController = controller;
            controller.setAchievementStage(achievementStage);
            controller.setUsername(username);


            if (wordleController != null) {
                controller.setWordleController(wordleController);
                wordleController.setAchievementController(controller);
            }
            
            controller.setWordleController(wordleController);
            wordleController.setAchievementController(controller);

            achievementStage.setScene(new Scene(pane));
            achievementStage.setTitle("Achievements!");
            achievementStage.setResizable(false);
            achievementStage.setAlwaysOnTop(true);
            achievementStage.show();

        } catch (Exception e) {
            System.out.println("There was an error reading the Achievements FXML file, please try again");
        }

    }

    @FXML
    private void resetStats() {
        //todo
        // determine if we want to secret reset stats so data is maintained but user
        // will appear like their stats have been reset
    }
}
