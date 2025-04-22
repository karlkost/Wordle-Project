/**
 *
 */
package wordle.gui.controller;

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
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import java.io.IOException;
import java.util.*;
import javafx.util.Duration;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.WordleGame;
import wordle.database.DatabaseManager;
import wordle.database.WordDatabase;
import wordle.gui.ui.KeyboardTile;
import wordle.gui.ui.WordleKeyboard;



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
    private Button adminButton;

    @FXML
    private Button settingsButton;

    @FXML
    private Button getHintButton;

    @FXML
    private Button newGameButton;

    @FXML
    private Button logoutButton;

    @FXML
    private Label stopWatch;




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

    private WordDatabase wordDatabase;
    private String fileName;

    private Timeline timeline;
    private long startTime;
    private boolean stopwatchStarted = false;


    private final List<WordleGame> games;
    private final Queue<String> referenceWordQueue;
    private boolean queueIsEmpty;


    public WordleController() {
        wordLength = 5;
        maxGuesses = 6;
        fileName = "wordle-official.txt";
        loggedIn = false;
        games = new ArrayList<>();
        referenceWordQueue = new LinkedList<>();
        queueIsEmpty = true;

    }

    @FXML
    @SuppressWarnings("unused")
    private void initialize() {
        gameGrid.setFocusTraversable(true);
        addWordleGame(1);
        stopWatch.setText("00:00:00");
    }

    /**
     * method for starting the timer
     */
    @SuppressWarnings("unused")
    private void startTimer() {

        stopwatchStarted = true;

        startTime = System.currentTimeMillis();

        timeline = new Timeline(new KeyFrame(Duration.millis(50), e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            stopWatch.setText(timeFormat(elapsed));
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

    }


    /**
     * method for stopping the timer
     */
    @SuppressWarnings("unused")
    private void stopTimer() {

        if(timeline != null) {

            timeline.stop();
        }
        stopwatchStarted = false;

    }

    /**
     * method for time elapsed
     * @return in string format 00:00:00
     */
    @SuppressWarnings("unused")
    private String timeElapsed() {
        long finalElapsedTime = System.currentTimeMillis() - startTime;
        String formattedTime = timeFormat(finalElapsedTime);
        return formattedTime;
    }
    
    /**
     * method for formatting the time in 00:00:00
     * @param secondsElapsed
     * @return
     */
    @SuppressWarnings("unused")
    private String timeFormat(long miliSecondsElapsed) {
        int minutes = (int) (miliSecondsElapsed / 60000);
        int seconds = (int) ((miliSecondsElapsed % 60000) / 1000);
        int miliseconds = (int) (miliSecondsElapsed % 1000);
        return String.format("%02d:%02d:%02d", minutes, seconds, miliseconds);
    }


    public void addWordleGame(int count) {
        if (games.size() + count < 1) {
            throw new IllegalArgumentException();
        }

        keyBox.getChildren().clear();
        WordleKeyboard keyboard = new WordleKeyboard(this::onMouseClicked, games.size() + count);

        gameGrid.getChildren().clear();
        int gameCount = games.size() + count;

        if (games.size() != gameCount) {
            referenceWordQueue.clear();
        }

        games.clear();

        wordDatabase = new WordDatabase(fileName);

        // Recreate word games and add new one so they are synced
        for (int i = 0; i < gameCount; i++) {
            //default word - if left blank its random
            String referenceWord = "";

            //checks for entries of strings
            if (!referenceWordQueue.isEmpty()) {
                //adds each entry to the current game being created
                referenceWord = referenceWordQueue.poll();
            } else {
                queueIsEmpty = true;
            }

            WordleGame game = new WordleGame(maxGuesses, wordLength, referenceWord, wordDatabase, username, keyboard);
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


    /**
     * the key pressed method
     * @param keyEvent the key press from the user
     */
    @FXML
    @SuppressWarnings("unused")
    private void onKeyPressed(KeyEvent keyEvent) {

        if(!stopwatchStarted) {
            stopwatchStarted = true;
            startTimer();
        }

        KeyCode code = keyEvent.getCode();
        int gameFinished = 0;
        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            WordleGame game = games.get(gameIndex);
            if (code.isLetterKey()) {
                game.addLetter(code.toString());
            } else if (code == KeyCode.ENTER) {
                game.enter(gameIndex);

                if (game.isGameOver()) {
                    gameFinished++;
                }
            } else if (code == KeyCode.BACK_SPACE) {
                game.backspace();
            }
        }

        // focuses the game so when you press enter it doesn't press the hint button again
        gameGrid.requestFocus();
        if (gameFinished == games.size()) {
            stopTimer();
            newGameButton.setDisable(false);
            getHintButton.setDisable(true);
            openEndGameMenu();
        }
    }

    /**
     * the button method for mouse events
     * @param mouseEvent the mouse click from the user
     */
    @FXML
    private void onMouseClicked(MouseEvent mouseEvent) {
        String letter = ((KeyboardTile) mouseEvent.getSource()).getLetter();
        int gameFinished = 0;
        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            WordleGame game = games.get(gameIndex);
            if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
                game.addLetter(letter);
            } else if (letter.equals("ENTER")) {
                game.enter(gameIndex);

                if (game.isGameOver()) {
                    gameFinished++;
                }
            } else if (letter.equals("BACK")) {
                game.backspace();
            }
        }

        if (gameFinished == games.size()) {
            newGameButton.setDisable(false);
            getHintButton.setDisable(true);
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
        logoutButton.setVisible(true);

        if (DatabaseManager.isAdmin(username)) {
            adminButton.setVisible(true);
        }

        addWordleGame(0);
    }

    /**
     * method for opening the login menu
     */
    @FXML
    @SuppressWarnings("unused")
    private void openLoginMenu() {
        if (!loggedIn) {

            // disabling the login button
            loginButton.setDisable(true);

            // creating a login stage
            Stage loginStage = new Stage();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/login.fxml"));
                Parent pane = loader.load();

                // retrieving the controller class for login controller
                LoginController controller = loader.getController();

                // passes the WordleController to LoginController
                controller.setWordleController(this);

                // setting the login stage
                controller.setLoginStage(loginStage);

                // setting the scene
                loginStage.setScene(new Scene(pane));

                // setting the title of the window
                loginStage.setTitle("Login");

                // resizing, setting on top and displaying the window
                loginStage.setResizable(true);
                loginStage.setAlwaysOnTop(true);
                loginStage.show();

                loginStage.setOnCloseRequest(e -> loginButton.setDisable(false));
            } catch (IOException e) {
                System.out.println("There was an error reading the Login FXML file, please try again");
                loginButton.setDisable(false);
            }
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void onLogoutClick() {
        loggedIn = false;
        username = null;
        loginButton.setText("Login");
        statsButton.setDisable(true);
        logoutButton.setVisible(false);
        adminButton.setVisible(false);
    }

    /**
     * the operations behind the admin button
     */
    @FXML
    @SuppressWarnings("unused")
    private void openAdminMenu() {
        // creating a new stage object
        Stage adminStage = new Stage();
        adminButton.setDisable(true);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/admin.fxml"));

            // loading up the .fxml file
            Parent parent = loader.load();

            // creating an admin controller class
            AdminController controller = loader.getController();

            controller.setWordleController(this);
            controller.setWordDatabase(wordDatabase);
            controller.setGames(games);

            // setting the stage with the .fxml file
            adminStage.setScene(new Scene(parent));

            adminStage.setResizable(false);

            // setting the title of the window
            adminStage.setTitle("Administrator View");

            // displaying the administrator window
            adminStage.show();

            adminStage.setOnCloseRequest(e -> adminButton.setDisable(false));
        } catch(IOException exception) {
            System.out.println("Error Opening the admin menu");
            adminButton.setDisable(false);
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void openSettingsMenu() {
        Stage settingsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/settings.fxml"));
            Parent pane = loader.load();
            SettingsController controller = loader.getController();
            controller.setWordleController(this);
            controller.setCurrentFile(fileName);
            controller.setWordLength(this.wordLength);
            controller.setGuessCount(this.maxGuesses);
            controller.setGameCount(this.games.size());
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

    @FXML
    @SuppressWarnings("unused")
    private void openStatsMenu() {
        Stage statsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/user_stats.fxml"));
            Parent pane = loader.load();
            UserStatsController controller = loader.getController();
            controller.setStatsButton(statsButton);
            controller.setStatsStage(statsStage);
            controller.setUsername(username);
            statsStage.setScene(new Scene(pane));
            statsStage.setTitle("Statistics");
            statsStage.setResizable(false);
            statsStage.setAlwaysOnTop(true);
            statsButton.setDisable(true);
            statsStage.setOnCloseRequest(e -> statsButton.setDisable(false));
            statsStage.show();
        } catch (IOException e) {
            System.out.println("There was an error with the User Stats FXML file");
            statsButton.setDisable(false);
        }
    }

    /**
     * Displays the end game menu
     */
    private void openEndGameMenu() {
        Stage endGameStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/endscreen.fxml"));
            Parent pane = loader.load();
            EndScreenController controller = loader.getController();
            controller.setWordleController(this);
            controller.getWordleGames(games);
            endGameStage.setScene(new Scene(pane));
            controller.endGameScreen();
            endGameStage.setResizable(false);
            endGameStage.setAlwaysOnTop(true);
            endGameStage.show();
        } catch (IOException e) {
            System.out.println("There was an error with the End Game FXML file.");
        }
    }

    public void addReferenceWordQueue(String word) {
        referenceWordQueue.offer(word);
    }

    private List<String> getReferenceWords() {
        List<String> referenceWords = new ArrayList<>();
        for (WordleGame game : games) {
            referenceWords.add(game.getReferenceWord());
        }
        return referenceWords;
    }

    public List<String> getWordsForGame() {
        return getReferenceWords();
    }

    public void addReferenceWordQueue(List<String> words) {
        for (String word : words) {
            referenceWordQueue.offer(word);
        }

        if (queueIsEmpty) {
            queueIsEmpty = false;
            newGame();
        }
    }

    public void setWordDatabase(String fileName) {
        this.fileName = fileName;
        wordDatabase = new WordDatabase(fileName);
        addWordleGame(0); // Reloads the games with the new word file
    }

    public void setWordLength(int wordLength, String fileName) {
        this.wordLength = wordLength;
        referenceWordQueue.clear();
        setWordDatabase(fileName);
    }

    public void setMaxGuesses(int maxGuesses) {
        this.maxGuesses = maxGuesses;
        addWordleGame(0); // Reloads the games with the new max guesses
    }

    public void getHint() {
        // TODO hint button should be disabled once they are out of hints
        int randomGame = new Random().nextInt(games.size());
        WordleGame game = games.get(randomGame);

        //if there is multiple games, get a random game that is not already won
        while (game.isGameOver()) {
            randomGame = new Random().nextInt(games.size());
            game = games.get(randomGame);
        }

        String letterAndPosition = game.getHint(randomGame);

        //makes sure that the user has hints remaining
        if (!letterAndPosition.isEmpty()) {
            //gets the letter hint
            String letter = letterAndPosition.substring(0, letterAndPosition.length() - 1);
            //gets the location of the letter
            int position = Integer.parseInt(letterAndPosition
                    .substring(letterAndPosition.length() - 1));

            //displays the letter to all games
            for (int i = 0; i < games.size(); i++) {
                //letter will already be displayed in given game
                if (i != randomGame) {
                    game = games.get(i);
                    game.addLetterAtPosition(letter, position);
                }
            }
        }
    }

    @SuppressWarnings("unused")
    private void resetGUI() {
    }

    @FXML
    private void newGame() {
        addWordleGame(0);
        getHintButton.setDisable(false);
        newGameButton.setDisable(true);
    }

    public void toggleChallenge() {
        // TODO
    }

    public void updateStats() {
        // TODO
    }

    public int getWordLength() {
        return wordLength;
    }

    public int getGameCount() {
        return games.size();
    }

    public List<WordleGame> getGames() {
        return games;
    }
}
