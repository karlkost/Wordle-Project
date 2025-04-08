package wordle.gui.controller;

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

    private int wordLength;
    private int guessCount;
    private int gameCount;

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setWordLength(int wordLength) {
        this.wordLength = wordLength;
        wordLengthSlider.setValue(wordLength);
        setFileChoices();
    }

    public void setGuessCount(int guessCount) {
        this.guessCount = guessCount;
        guessCountSlider.setValue(guessCount);

    }

    public void setGameCount(int gameCount) {
        this.gameCount = gameCount;
        gameCountSlider.setValue(gameCount);
    }

    private void setFileChoices() {
        String[] choices = new String[0]; // TODO FILL WORD FILES WITH REAL WORDS
        choices = switch (wordLength) {
            case 1 -> new String[]{"one-letter-words.txt"};
            case 2 -> new String[]{"two-letter-words.txt"};
            case 3 -> new String[]{"three-letter-words.txt"};
            case 4 -> new String[]{"four-letter-words.txt"};
            case 5 -> new String[]{"wordle-official.txt", "wordle-full.txt"};
            case 6 -> new String[]{"six-letter-words.txt"};
            case 7 -> new String[]{"seven-letter-words.txt"};
            case 8 -> new String[]{"eight-letter-words.txt"};
            default -> choices;
        };
        fileChoices.getItems().clear();
        fileChoices.getItems().addAll(choices);
        currentFile = choices[0];
        fileChoices.setValue(currentFile);
    }

    @FXML
    private void updateFile() {
        if (!currentFile.equals(fileChoices.getValue())) {
            currentFile = fileChoices.getValue();
            wordleController.setWordDatabase(currentFile);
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
    private void onGuessCountSet() {
        int value = (int) guessCountSlider.getValue();
        if (value != guessCount) {
            wordleController.setMaxGuesses(value);
            guessCount = value;
        }
    }

    @FXML
    private void onWordLengthSet() {
        int value = (int) wordLengthSlider.getValue();
        if (value != wordLength) {
            wordleController.setWordLength(value);
            wordLength = value;
            setFileChoices();
            wordleController.setWordDatabase(currentFile);
        }
    }

}
