package wordle.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class SettingsController {

    @FXML
    private ChoiceBox<String> fileChoices;
    @FXML
    private Slider wordLengthSlider;
    @FXML
    private Slider guessCountSlider;
    @FXML
    private Slider gameCountSlider;
    @FXML
    private CheckBox darkMode;

    private WordleController wordleController;
    private HBox mainStage;
    private VBox keyBox;
    private String currentFile;
    private int gameCount;
    private boolean isDarkMode;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setCurrentFile(String currentFile) {
        this.currentFile = currentFile;
        fileChoices.setValue(currentFile);
    }

    public void setGameCount(int gameCount) {
        this.gameCount = gameCount;
        gameCountSlider.setValue(gameCount);
    }
    public void setMainStage(HBox mainStage) {
        this.mainStage = mainStage;
    }
    public void setKeyBox(VBox keyBox) {
        this.keyBox = keyBox;
    }
    @FXML
    private void initialize() {
        fileChoices.getItems().addAll("wordle-official.txt", "wordle-full.txt");
    }

    @FXML
    private void updateFile() {
        if (!currentFile.equals(fileChoices.getValue())) {
            currentFile = fileChoices.getValue();
            wordleController.updateWordDatabase(currentFile);
        }
    }

    @FXML
    private void onGameCountSet() {
        int value = (int) gameCountSlider.getValue();
        if (value != gameCount) {
            int amount = value - gameCount;
            wordleController.addWordleGame(amount);
            gameCount += amount;
        }
    }

    @FXML
    private void toggleDarkMode() {
        String darkCSS = this.getClass().getResource("/css/dark-mode.css").toExternalForm();
        String lightCSS = this.getClass().getResource("/css/light-mode.css").toExternalForm();
        isDarkMode = darkMode.isSelected();
        try {
            if (isDarkMode) {
                mainStage.getStylesheets().add(darkCSS);
                keyBox.getStylesheets().add(darkCSS);
            } else {
                mainStage.getStylesheets().add(lightCSS);
                keyBox.getStylesheets().add(lightCSS);
            }
        } catch (NullPointerException e) {
            System.err.println("There was an error loading the CSS files.");
        }
    }
}