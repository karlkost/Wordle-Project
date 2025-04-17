package wordle.gui.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;
import wordle.database.records.BasicUserStats;

import java.io.IOException;

public class UserStatsController {

    @FXML
    private Label totalGuessesLabel;
    @FXML
    private Label averageGuessesLabel;
    @FXML
    private Label totalGamesLabel;
    @FXML
    private Label currentStreakLabel; // todo
    @FXML
    private Label bestStreakLabel; // todo
    @FXML
    private Label gamesWonLabel;

    private Button statsButton;
    private Stage statsStage;
    private String username;

    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            loadStats();
        });
    }

    private void loadStats() {
        BasicUserStats userStats = DatabaseManager.getBasicUserStats(username);
        totalGuessesLabel.setText(String.valueOf(userStats.getTotalGuesses()));
        averageGuessesLabel.setText(String.format("%.2f", userStats.getAverageGuesses()));
        totalGamesLabel.setText(String.valueOf(userStats.getTotalGames()));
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

    @FXML
    private void resetStats() {
        //todo
        // determine if we want to secret reset stats so data is maintained but user
        // will appear like their stats have been reset
    }
}
