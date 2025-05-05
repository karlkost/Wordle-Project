/**
 *
 */
package wordle.gui.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
<<<<<<< HEAD
import javafx.scene.image.ImageView;
=======
import javafx.scene.control.Label;
>>>>>>> dev
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
<<<<<<< HEAD
=======
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import java.io.IOException;
import java.util.*;

import javafx.util.Duration;

>>>>>>> dev
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wordle.game.WordleGame;
import wordle.database.DatabaseManager;
import wordle.database.WordDatabase;
import wordle.game.mode.GameMode;
import wordle.game.mode.StandardMode;
import wordle.game.mode.TimedMode;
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
<<<<<<< HEAD
    ImageView trophyOne;

    private AchievementController achievementController;
    private boolean secondAchievementBoolean = false;

=======
    private Label stopWatch;
>>>>>>> dev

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

    private final List<GameMode> gameModes;

    private Timeline timeline;
    private long startTime;
    private boolean stopwatchStarted = false;
    private boolean timedMode = false;
    boolean gameOver = false;


    private final List<WordleGame> games;
    private final Queue<String> referenceWordQueue;
    private boolean queueIsEmpty;
    private boolean achievementOneFlag = false;


    public WordleController() {
        wordLength = 5;
        maxGuesses = 6;
        fileName = "wordle-official.txt";
        loggedIn = false;
        games = new ArrayList<>();
        referenceWordQueue = new LinkedList<>();
        queueIsEmpty = true;
        GameMode defaultMode = new StandardMode();
        this.gameModes = new ArrayList<>(List.of(defaultMode));
    }

    @FXML
    private void initialize() {
        gameGrid.setFocusTraversable(true);
        addWordleGame(1);
        preloadAchievementController();
    }

    public void setAchievementController(AchievementController controller) {
        this.achievementController = controller;
    }

    private void preloadAchievementController() {

        if (achievementController != null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/achievements.fxml"));
            Parent pane = loader.load();
            achievementController = loader.getController();
            System.out.println("in preload()");
            System.out.println("WordleController got controller → " + achievementController);


            Stage achievementStage = new Stage();
            achievementStage.setScene(new Scene(pane));
            achievementController.setAchievementStage(achievementStage);

            achievementController.setUsername(username);
            achievementController.setWordleController(this);
    
        } catch (IOException e) {
            System.out.println("Failed to preload AchievementController");
            e.printStackTrace();
        }
    }

    public void addWordleGame(int count) {
        if (games.size() + count < 1) {
            throw new IllegalArgumentException();
        }

        gameOver = false;

        keyBox.getChildren().clear();
        boolean enableKeyboard = true;
        for (int i = 0; enableKeyboard && i < gameModes.size(); i++) {
            if (!gameModes.get(i).enableKeyboard()) {
                enableKeyboard = false;
            }
        }
        WordleKeyboard keyboard = null;
        if (enableKeyboard) {
            keyboard = new WordleKeyboard(this::onMouseClicked, games.size() + count);
            keyBox.getChildren().add(keyboard);
        }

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

            WordleGame game = new WordleGame(maxGuesses, wordLength, referenceWord, wordDatabase, gameModes, username, keyboard);
            games.add(game);

            int row = i / 2;
            int col = i % 2;
            gameGrid.add(game.getWordleGrid(), col, row);
        }

        Platform.runLater(() -> {

            int totalCols = 1;
            if (games.size() >= 2) {
                totalCols = 2;
            }
            int totalRows = (games.size() + 1) / 2;

            int vGap = 24;
            int hGap = 24;

            double width = (40 * wordLength * totalCols) + vGap + 20;
            double height = (40 * maxGuesses * totalRows) + hGap + 30;

            gameGridContainer.setPrefSize(width, height);
            gameGrid.setPrefSize(width, height);
        });
    }

    /**
     * the key pressed method
     * @param keyEvent the key press from the user
     */
    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        if(!stopwatchStarted && timedMode && !gameOver) {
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
                if (timedMode) {
                    game.setElapsedTime(System.currentTimeMillis() - startTime);
                }
                game.enter(gameIndex);
                checkHintsRemaining();
                if (game.isGameOver()) {
                    int gamesWon = 0;

                    for (WordleGame gam : games) {
                        if(gam.isGameWon()) {
                            gamesWon++;
                            
                        }
                    }
        
                    if(gamesWon == 1 && !achievementOneFlag) {
                        if (achievementController != null) {
                            achievementController.showFirstAchievement();
                            achievementOneFlag = true;
                        } else {
                            System.out.println("AchievementController is not initialized yet.");
                        }
                    } else {
                        
                        if(gamesWon == games.size()) {
                            if (achievementController != null && !secondAchievementBoolean) {
                                secondAchievementBoolean = true;
                                System.out.println("Notification Pops!");
                                achievementController.showSecondAchievement();
                            } else {
                                System.out.println("AchievementController is not initialized yet.");
                            }
                        }
                        
                    }
                    gameFinished++;
                }
            } else if (code == KeyCode.BACK_SPACE) {
                game.backspace();
            }

            game.log(keyEvent);
        }

        // focuses the game so when you press enter it doesn't press the hint button again
        gameGrid.requestFocus();
        if (gameFinished == games.size()) {
            gameOver = true;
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
        if(!stopwatchStarted && timedMode) {
            stopwatchStarted = true;
            startTimer();
        }

        String letter = ((KeyboardTile) mouseEvent.getSource()).getLetter();
        int gameFinished = 0;
        for (int gameIndex = 0; gameIndex < games.size(); gameIndex++) {
            WordleGame game = games.get(gameIndex);
            if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
                game.addLetter(letter);
            } else if (letter.equals("ENTER")) {
                if (timedMode) {
                    game.setElapsedTime(System.currentTimeMillis() - startTime);
                }
                game.enter(gameIndex);
                checkHintsRemaining();
                if (game.isGameOver()) {
                    // if (achievementController != null) {
                    //     achievementController.showFirstAchievement();
                    // } else {
                    //     System.out.println("AchievementController is not initialized yet.");
                    // }
                    // gameFinished++;
                }
            } else if (letter.equals("BACK")) {
                game.backspace();
            }
        }

        gameGrid.requestFocus();
        if (gameFinished == games.size()) {
<<<<<<< HEAD

            int gamesWon = 0;

            for (WordleGame game : games) {
                if(game.isGameWon()) {
                    gamesWon++;
                    
                }
            }

            if(gamesWon == 1) {
                if (achievementController != null) {
                    achievementController.showFirstAchievement();
                } else {
                    System.out.println("AchievementController is not initialized yet.");
                }
            } else {

                if(gamesWon == games.size()) {
                    if (achievementController != null) {
                        achievementController.showSecondAchievement();
                    } else {
                        System.out.println("AchievementController is not initialized yet.");
                    }
                }
                
            }



=======
            gameOver = true;
            stopTimer();
>>>>>>> dev
            newGameButton.setDisable(false);
            getHintButton.setDisable(true);
            openEndGameMenu();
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

        if (achievementController != null) {
            achievementController.setUsername(username);
            achievementController.loadAchievements();
        }

        if (DatabaseManager.isAdmin(username)) {
            adminButton.setVisible(true);
        }

        addWordleGame(0);
    }

    /**
     * method for opening the login menu
     */
    @FXML
    private void openLoginMenu() {
        if (!loggedIn) {
            loginButton.setDisable(true);
            Stage loginStage = new Stage();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/login.fxml"));
                Parent pane = loader.load();
                LoginController controller = loader.getController();
                controller.setWordleController(this);
                controller.setLoginStage(loginStage);
                loginStage.setScene(new Scene(pane));
                loginStage.setTitle("Login");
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
    private void openAdminMenu() {
        Stage adminStage = new Stage();
        adminButton.setDisable(true);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/admin.fxml"));
            Parent parent = loader.load();
            AdminController controller = loader.getController();
            controller.setWordleController(this);
            controller.setWordDatabase(wordDatabase);
            controller.setGames(games);
            adminStage.setScene(new Scene(parent));
            adminStage.setResizable(false);
            adminStage.setTitle("Administrator View");
            adminStage.show();
            adminStage.setOnCloseRequest(e -> adminButton.setDisable(false));
        } catch(IOException exception) {
            System.out.println("Error Opening the admin menu");
            adminButton.setDisable(false);
        }
    }

    @FXML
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
            controller.setGameModes(gameModes);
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
    private void openStatsMenu() {
        Stage statsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/user_stats.fxml"));
            Parent pane = loader.load();
            UserStatsController controller = loader.getController();
            controller.setStatsButton(statsButton);
            controller.setStatsStage(statsStage);
            controller.setUsername(username);
            controller.setWordleController(this);
            statsStage.setScene(new Scene(pane));
            statsStage.setTitle("Statistics");
            statsStage.setResizable(false);
            statsStage.setAlwaysOnTop(true);
            statsButton.setDisable(true);
            statsStage.setOnCloseRequest(e -> statsButton.setDisable(false));
            statsStage.show();
        } catch (IOException e) {
            e.printStackTrace();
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
            controller.setGameCount(games.size());
            controller.setEndGameStage(endGameStage);
            endGameStage.setScene(new Scene(pane));
            endGameStage.setResizable(false);
            endGameStage.setAlwaysOnTop(true);
            endGameStage.show();
        } catch (IOException e) {
            System.out.println("There was an error with the End Game FXML file.");
        }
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

        checkHintsRemaining();
    }

    private void checkHintsRemaining() {
        boolean outOfHints = true;
        for (WordleGame game1 : games) {
            if (game1.getNumHints() > 0) {
                outOfHints = false;
                break;
            }
        }

        if (outOfHints) {
            getHintButton.setDisable(true);
        }
    }

    @FXML
    public void newGame() {
        addWordleGame(0);
        getHintButton.setDisable(false);
        newGameButton.setDisable(true);
        if (timedMode) {
            stopWatch.setText("00:00:00");
        }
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

<<<<<<< HEAD
    public boolean secondAchievement() {
        return secondAchievementBoolean;
        
=======
    public void addGameMode(GameMode gameMode) {
        gameModes.add(gameMode);
        addWordleGame(0);
        if (gameMode instanceof TimedMode) {
            enableTimedMode();
        }
    }

    public void removeGameMode(GameMode gameMode) {
        gameModes.remove(gameMode);
        addWordleGame(0);
        if (gameMode instanceof TimedMode) {
            timedMode = false;
            stopTimer();
            stopWatch.setText("");
        }
    }

    private void enableTimedMode() {
        stopWatch.setText("00:00:00");
        timedMode = true;
    }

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
    private void stopTimer() {
        if(timeline != null) {

            timeline.stop();
        }
        stopwatchStarted = false;
    }

    /**
     * method for formatting the time in 00:00:00
     * @param miliSecondsElapsed the time elapsed in milliseconds
     * @return formatted time in 00:00:00
     */
    private String timeFormat(long miliSecondsElapsed) {
        int minutes = (int) (miliSecondsElapsed / 60000);
        int seconds = (int) ((miliSecondsElapsed % 60000) / 1000);
        int miliseconds = (int) (miliSecondsElapsed % 1000);
        return String.format("%02d:%02d:%02d", minutes, seconds, miliseconds);
>>>>>>> dev
    }
}
