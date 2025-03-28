package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;

public class SettingsController {

    @FXML
    private ChoiceBox<String> fileChoices;
    @FXML
    private Slider wordLengthSlider;
    @FXML
    private Slider guessCountSlider;
    @FXML
    private Slider gameCountSlider;

    private WordleController wordleController;
    private String currentFile;
    private int gameCount;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setGameCount(int gameCount) {
        this.gameCount = gameCount;
    }

    @FXML
    private void initialize() {
        fileChoices.getItems().addAll("wordle-official.txt", "wordle-full.txt");
        fileChoices.setValue("wordle-official.txt"); // TODO needs to be updated to be set to what file is currently selected
    }

    @FXML
    private void updateFile() {
        if (currentFile == null) {
            currentFile = fileChoices.getValue();
        } else if (!currentFile.equals(fileChoices.getValue())) {
            currentFile = fileChoices.getValue();
            wordleController.updateWordDatabase(currentFile);
        }
    }

    @FXML
    private void onGameCountSet() {

    }

}
