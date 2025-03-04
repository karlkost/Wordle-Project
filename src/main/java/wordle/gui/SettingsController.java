package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;

public class SettingsController {

    @FXML
    private ChoiceBox<String> fileChoices;

    private WordleController wordleController;
    private String currentFile;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    @FXML
    private void initialize() {
        fileChoices.getItems().addAll("wordle-full.txt", "wordle-test.txt", "wordle-test2.txt");
        fileChoices.setValue("wordle-full.txt");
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

}
