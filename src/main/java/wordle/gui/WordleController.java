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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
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
     * How many letters the word is
     */
    private int wordLength;

    /**
     * The maximum number of guesses the user can use
     */
    private int maxGuesses;

    /**
     * Boolean value representing whether the user is logged in or not
     */
    private boolean loggedIn;

    /**
     * The username of the user who is logged in, or null if no one is logged in
     */
    private String username;

    private String wordFile;

    private final List<WordleGame> games;

    public WordleController() {
        wordLength = 5;
        maxGuesses = 6;
        wordFile = "wordle-official.txt";
        loggedIn = false;
        games = new ArrayList<>();
    }

    @FXML
    private void initialize() {
        gameGrid.setFocusTraversable(true);
        addWordleGame(1);
    }

    public void addWordleGame(int count) {
        if (games.size() + count < 1) {
            throw new IllegalArgumentException();
        }

        keyBox.getChildren().clear();
        WordleKeyboard keyboard = new WordleKeyboard(this::onMouseClicked, games.size() + count);

        gameGrid.getChildren().clear();
        int gameCount = games.size() + count;
        games.clear();

        // Recreate word games and add new one so they are synced
        for (int i = 0; i < gameCount; i++) {
            WordleGame game = new WordleGame(maxGuesses, wordLength, wordFile, keyboard);
            games.add(game);

            int row = i / 2;
            int col = i % 2;
            gameGrid.add(game.getWordleGrid(), col, row);
        }

        keyBox.getChildren().add(keyboard);

        Platform.runLater(() -> {

            int totalCols = 1;
            if (games.size() >= 2) {
                totalCols = 2;
            }
            int totalRows = (games.size() + 1) / 2;

            double width = (200 * totalCols) + 40; // TODO need to fix to dynamically get width and height
            double height = (260 * totalRows) + 10;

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
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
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
        Stage statsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/stats.fxml"));
            Parent pane = loader.load();
            StatsController controller = loader.getController();
            controller.setWordleController(this);
            controller.setUsername(username);
            controller.setReferenceWord();
            statsStage.setScene(new Scene(pane));
            statsStage.setTitle("Stats");
            statsStage.setResizable(false);
            statsStage.setAlwaysOnTop(true);
            statsButton.setDisable(true);
            statsStage.setOnCloseRequest(e -> statsButton.setDisable(false));
            controller.updateStats();
            statsStage.show();
         } catch (IOException e) {
            System.out.println("There was an error with the Stats FXML file.");
            statsButton.setDisable(false);
        }
    }

    @FXML
    private void openSettingsMenu() {
        Stage settingsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            Parent pane = loader.load();
            SettingsController controller = loader.getController();
            controller.setMainStage(gameGridContainer.getScene());
            controller.setWordleController(this);
            controller.setWordLength(this.wordLength);
            controller.setGuessCount(this.maxGuesses);
            controller.setGameCount(this.games.size());
            controller.setMainStage(gameGridContainer.getScene());
            controller.setCurrentFile(wordFile);
            controller.setKeyBox(keyBox.getScene());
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

    public void setWordDatabase(String fileName) {
        wordFile = fileName;
        addWordleGame(0); // Reloads the games with the new word file
    }

    public void setWordLength(int wordLength) {
        this.wordLength = wordLength;
        addWordleGame(0); // Reloads the games with the new word length
    }

    public void setMaxGuesses(int maxGuesses) {
        this.maxGuesses = maxGuesses;
        addWordleGame(0); // Reloads the games with the new max guesses
    }

    public void enterAdminMode(){
        // TODO
    }

    public void getHint() {
        // TODO
    }

    private void resetGUI() {
    }

    @FXML
    private void newGame() {
        for (WordleGame game : games) {
            game.resetGame();
        } // TODO make the button show up again
    }

    public void toggleChallenge() {
        // TODO
    }
}
