package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import wordle.WordDatabase;

import java.io.File;

public class FileController {

    @FXML
    public ChoiceBox<String> fileChoices = new ChoiceBox<>();

    private Button changeFileButton;
    private WordleController wordleController;
    private WordDatabase wordDatabase;

    private Stage changeFileStage;
    private String mode = "Change File";

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setChangeFileStage(Stage changeFileStage) {
        this.changeFileStage = changeFileStage;
    }

    public void setWordDatabase(WordDatabase wordDatabase) {
        this.wordDatabase = wordDatabase;
    }

    /**
     * Loads the text file choices into the dropbox menu
     */
    @FXML
    private void initialize() {
        fileChoices.getItems().addAll("wordle-full.txt", "wordle-test.txt", "wordle-test2.txt");
    }

    @FXML
    private void switchMode(MouseEvent mouseEvent) {
        String mode = ((Label) mouseEvent.getSource()).getText();
        if (!mode.equals(this.mode)) {
            this.mode = mode;
            changeFileButton.setText(mode);
            changeFileStage.setTitle(mode);
        }
    }

    @FXML
    public String getFileName() {
        return fileChoices.getValue();
    }

    @FXML
    private void onChangeFileClicked() {
        setWordDatabase(new WordDatabase(new File("data/" + getFileName())));
        wordleController.updateFile();
    }
}
