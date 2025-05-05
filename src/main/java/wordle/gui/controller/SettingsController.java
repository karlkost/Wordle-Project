package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Slider;
import wordle.game.mode.*;

import java.util.List;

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
    private CheckBox timedModeBox;
    @FXML
    private CheckBox hardModeBox;
    @FXML
    private CheckBox harderModeBox;
    @FXML
    private CheckBox rankedModeBox;
    @FXML
    private CheckBox evilWordleBox;
    @FXML
    private CheckBox practiceModeBox;

    private WordleController wordleController;
    private String currentFile;
    private List<GameMode> gameModes;

    private int wordLength;
    private int guessCount;
    private int gameCount;

    private boolean shouldCall = true;

    public void setGameModes(List<GameMode> gameModes) {
        this.gameModes = gameModes;
        for (GameMode mode : gameModes) {
            if (mode instanceof PracticeMode) {
                practiceModeBox.setSelected(true);
            } else if (mode instanceof HardMode) {
                hardModeBox.setSelected(true);
            } else if (mode instanceof TimedMode) {
                timedModeBox.setSelected(true);
            } else if (mode instanceof HarderMode) {
                harderModeBox.setSelected(true);
            }
        }
    }

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setCurrentFile(String currentFile) {
        this.currentFile = currentFile;
        fileChoices.setValue(currentFile);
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

    private String setFileChoices() {
        String[] choices = new String[0];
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
        return choices[0];
    }

    @FXML
    private void updateFile() {
        if (!currentFile.equals(fileChoices.getValue()) && shouldCall) {
            currentFile = fileChoices.getValue();
            wordleController.setWordDatabase(currentFile);
        }
    }

    @FXML
    private void onGameCountSet() {
        int value = (int) gameCountSlider.getValue();
        if (gameCount != value) {
            int amount = value - gameCount;
            wordleController.addWordleGame(amount);
            gameCount += amount;

            if (gameCount == 1) {
                gameModes.removeIf(gameMode -> gameMode instanceof MultiMode);
                if (gameModes.isEmpty()) {
                    gameModes.add(new StandardMode());
                }
            } else {
                gameModes.removeIf(gameMode -> gameMode instanceof MultiMode);
                gameModes.removeIf(gameMode -> gameMode instanceof StandardMode);
                gameModes.add(new MultiMode(gameCount));
            }
            wordleController.setGameModes(gameModes);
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
            wordLength = value;
            shouldCall = false;
            currentFile = setFileChoices();
            fileChoices.setValue(currentFile);
            wordleController.setWordLength(value, currentFile);
            shouldCall = true;
        }
    }

    @FXML
    private void setPracticeMode() {
        if (practiceModeBox.isSelected()) {
            gameModes.removeIf(gameMode -> gameMode instanceof StandardMode);
            gameModes.add(new PracticeMode());
        } else {
            gameModes.removeIf(gameMode -> gameMode instanceof PracticeMode);
            if (gameModes.isEmpty()) {
                gameModes.add(new StandardMode());
            }
        }
        wordleController.setGameModes(gameModes);
    }

    @FXML
    private void setHardMode() {
        if (hardModeBox.isSelected()) {
            gameModes.removeIf(gameMode -> gameMode instanceof StandardMode);
            gameModes.removeIf(gameMode -> gameMode instanceof HarderMode);
            harderModeBox.setSelected(false);
            gameModes.add(new HardMode());
        } else {
            gameModes.removeIf(gameMode -> gameMode instanceof HardMode);
            if (gameModes.isEmpty()) {
                gameModes.add(new StandardMode());
            }
        }
        wordleController.setGameModes(gameModes);
    }

    @FXML
    private void setHarderMode() {
        if (harderModeBox.isSelected()) {
            gameModes.removeIf(gameMode -> gameMode instanceof StandardMode);
            gameModes.removeIf(gameMode -> gameMode instanceof HardMode);
            hardModeBox.setSelected(false);
            gameModes.add(new HarderMode());
        } else {
            gameModes.removeIf(gameMode -> gameMode instanceof HarderMode);
            if (gameModes.isEmpty()) {
                gameModes.add(new StandardMode());
            }
        }
        wordleController.setGameModes(gameModes);
    }

    @FXML
    private void setTimedMode() {
        if (timedModeBox.isSelected()) {
            gameModes.removeIf(gameMode -> gameMode instanceof StandardMode);
            gameModes.add(new TimedMode());
        } else {
            gameModes.removeIf(gameMode -> gameMode instanceof TimedMode);
            if (gameModes.isEmpty()) {
                gameModes.add(new StandardMode());
            }
        }
        wordleController.setGameModes(gameModes);
    }
}
