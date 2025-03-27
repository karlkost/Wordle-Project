/**
 *
 */
package wordle.gui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.WordDatabase;
import wordle.WordValidator;
import wordle.WordleGame;


public class WordleController {

    @FXML
    private HBox gameGridContainer;
    @FXML
    private GridPane gameGrid;
    @FXML
    private VBox keyBox;
    @FXML
    private Button loginButton;
    @FXML
    private Button statsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button newGameButton;


    /**
     * 2D array of labels containing the on-screen guesses
     */
    private final Label[][] labels;

    /**
     * Arrays of Labels containing the alphabetic keys of the on-screen keyboard
     */
    private final Label[] keys;

    /**
     * 2D array of Strings to store the user's guesses
     */
    private final String[][] guesses;

    /**
     * How many letters the word is
     */
    private final int wordSize = 5;

    /**
     * The maximum number of guesses the user can use
     */
    private final int maxGuesses = 6;

    /**
     * The position of the letter on the screen starting at index 0 (column number)
     */
    private int letterPos = 0;

    /**
     * The position of the guess on the screen starting at index 0 (row number)
     */
    private int guessPos = 0;

    /**
     * Boolean value representing whether the user is logged in or not
     */
    private boolean loggedIn = false;

    /**
     * The username of the user who is logged in, or null if no one is logged in
     */
    private String username;

    private final WordValidator wordValidator;
    private final WordDatabase wordDatabase;

    private final HashMap<Character, Integer> wordToInt;

    private final List<WordleGame> games;

    public WordleController() {
        labels = new Label[maxGuesses][wordSize];
        guesses = new String[maxGuesses][wordSize];
        keys = new Label[26];
        wordToInt = new HashMap<>();

        wordValidator = new WordValidator();
        wordDatabase = new WordDatabase();
        String randomWord = wordDatabase.getNewWord();
        wordValidator.setReferenceWord(randomWord);

        games = new ArrayList<>();
    }

    @FXML
    private void initialize() {
        gameGrid.setFocusTraversable(true);
        addWordleGame();
    }

    public void addWordleGame() {
        keyBox.getChildren().clear();
        WordleKeyboard keyboard = new WordleKeyboard(this::onMouseClicked, games.size() + 1);

        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            games.get(gameIndex).setKeyboard(keyboard);
        }

        keyBox.getChildren().add(keyboard);
        WordleGame game = new WordleGame(maxGuesses, wordSize, keyboard);

        int row = games.size() / 2;
        int col = games.size() % 2;

        games.add(game);

        WordleGrid wordleGrid = game.getWordleGrid();

        double cellWidth = wordleGrid.getWidth();
        double cellHeight = wordleGrid.getHeight();

        gameGrid.add(wordleGrid, col, row);

        Platform.runLater(() -> {

            int totalCols = 1;
            if (games.size() >= 2) {
                totalCols = 2;
            }
            int totalRows = (games.size() + 1) / 2;

            double width = (cellWidth * totalCols);
            double height = (cellHeight * totalRows) + 10;

            gameGridContainer.setPrefSize(width, height);
            gameGrid.setPrefSize(width, height);
        });
    }

    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            WordleGame game = games.get(gameIndex);
            if (code.isLetterKey()) {
                game.addLetter(code.toString());
            } else if (code == KeyCode.ENTER) {
                game.enter(gameIndex);
            } else if (code == KeyCode.BACK_SPACE) {
                game.backspace();
            }
        }
    }

    @FXML
    private void onMouseClicked(MouseEvent mouseEvent) {
        String letter = ((KeyboardTile) mouseEvent.getSource()).getLetter();
        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            WordleGame game = games.get(gameIndex);
            if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
                game.addLetter(letter);
            } else if (letter.equals("ENTER")) {
                game.enter(gameIndex);
            } else if (letter.equals("BACK")) {
                game.backspace();
            }
        }
    }

    /**
     * Logs the user in with the given username
     * @param username the username of who is logged in
     */
    public void login(String username) {
        this.username = username;
        loggedIn = true;
        loginButton.setText(username);
        loginButton.setDisable(false);
        statsButton.setDisable(false);
    }

    @FXML
    private void openLoginMenu() {
        if (!loggedIn) {
            loginButton.setDisable(true);
            Stage loginStage = new Stage();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
                Parent pane = loader.load();
                LoginController controller = loader.getController();
                controller.setWordleController(this);
                controller.setLoginStage(loginStage);
                loginStage.setScene(new Scene(pane));
                loginStage.setTitle("Login");
                loginStage.setResizable(false);
                loginStage.setAlwaysOnTop(true);
                loginStage.show();
                loginStage.setOnCloseRequest(e -> loginButton.setDisable(false));
            } catch (IOException e) {
                System.out.println("There was an error reading the Login FXML file, please try again");
                loginButton.setDisable(false);
            }
        } else {
            loggedIn = false;
            username = null;
            loginButton.setText("Login");
            statsButton.setDisable(true);
        }
    }

    @FXML
    private void onLoginHoverEnter() {
        if (loggedIn) {
            loginButton.setText("Logout");
        }
    }

    @FXML
    private void onLoginHoverExit() {
        if (loggedIn) {
            loginButton.setText(this.username);
        }
    }

    @FXML
    private void openStatsMenu() {
        // TODO
    }

    @FXML
    private void openSettingsMenu() {
        Stage settingsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/settings.fxml"));
            Parent pane = loader.load();
            SettingsController controller = loader.getController();
            controller.setWordleController(this);
            settingsStage.setScene(new Scene(pane));
            settingsStage.setTitle("Settings");
            settingsStage.setResizable(false);
            settingsStage.setAlwaysOnTop(true);
            settingsButton.setDisable(true);
            settingsStage.setOnCloseRequest(e -> settingsButton.setDisable(false));
            settingsStage.show();
        } catch (IOException e) {
            System.out.println("There was an error with the Settings FXML file.");
            settingsButton.setDisable(false);
        }
    }

    public void updateWordDatabase(String fileName) {
        wordDatabase.setFile(fileName);
        newGame();
    }

    public void enterAdminMode(){
        // TODO
    }

    public void getHint() {
        // TODO
    }

    /**
     *
     */
    private void resetGUI() {
        //Set position to 0,0
        letterPos = 0;
        guessPos = 0;

        //Reset keyboard colors to white
        for (Label key : keys) {
            changeLabelColor(key, "white");
        }

        //Reset user input labels
        int labelIndex = 0;
        for (int i = 0; i < maxGuesses; i++) {
            for (int j = 0; j < wordSize; j++) {
                Label textLabel = (Label) gameGrid.getChildren().get(labelIndex);
                changeLabelColor(textLabel, "white");
                textLabel.setText("");
                labels[i][j] = textLabel;
                labelIndex++;
            }
        }

        newGameButton.setVisible(false);
    }

    /**
     *
     */
    @FXML
    private void newGame() {
        resetGUI();
        String randomWord = wordDatabase.getNewWord();
        wordValidator.setReferenceWord(randomWord);
    }

    public void toggleChallenge() {
        // TODO
    }

    public void updateStats() {
        // TODO
    }

    /**
     *
     * @param guessedWord
     */
    private void checkUserGuess(String guessedWord) {
        String wordCode = wordValidator.validateWord(guessedWord);
        int correctCharacterCounter = 0;
        for (int i = 0; i < guessedWord.length(); i++) {
            char numCode = wordCode.charAt(i);
            char ch = guessedWord.charAt(i);

            Label wordBox = labels[guessPos-1][i];
            Label keyboardBox = keys[wordToInt.get(ch)-1];

            if (numCode == '2') {
                //correct letter at correct position
                changeLabelColor(wordBox, "green");
                //keyboard color change
                changeLabelColor(keyboardBox, "green");
                correctCharacterCounter++;
            } else if (numCode == '1') {
                //correct letter at wrong position
                changeLabelColor(wordBox, "yellow");

                //keyboard color change
                if (!keyboardBox.getStyle().contains("green")) {
                    changeLabelColor(keyboardBox, "yellow");
                }
            } else {
                //wrong letter
                changeLabelColor(wordBox, "grey");
                //keyboard color change
                changeLabelColor(keyboardBox, "grey");
            }
        }

        if (correctCharacterCounter == wordSize) {
            //foundCorrectWord = true;
        }
    }

    /**
     *
     * @param currentLabel
     * @param color
     */
    private void changeLabelColor(Label currentLabel, String color) {
        currentLabel.setStyle("-fx-background-color: " + color + "; -fx-border-color: black; -fx-border-width: 2px;");
    }
}
