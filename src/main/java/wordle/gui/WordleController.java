/**
 *
 */
package wordle.gui;

// all the required imports
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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

    @FXML
    private Button logoutButton;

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

    Random rand;
    public WordleController() {
        wordLength = 5;
        maxGuesses = 6;
        wordFile = "wordle-official.txt";
        loggedIn = false;
        games = new ArrayList<>();

        rand = new Random();
    }

    /**
     * method for checking the existence of a file
     * @param fileName name of the file
     */
    public final boolean checkFileExistence(String fileName) {

        // creating a path object
        Path path = Paths.get(fileName);

        // checking if the file exists
        if(Files.exists(path)) {
            System.out.println("The File Exists!");
            return true;
        } else {
            System.out.println("File Doesn't Exist");
        }

        return false;

    }

    /**
     * method to create a new file that stores the user's guesses
     */
    private void createFile() {

        // a try-catch statement for creating a new text file
        try {

            // creating a file object with a specified file location
            File file = new File("C:\\GitHub\\s25-pez-wordle-group1\\data\\guesses.txt");

            // checking for existence of the file
            if(file.createNewFile()) {
                System.out.println("File created: " + file.getName());
            } else {
                System.out.println("File Exists!");
            }

          // catching any possible exceptions for debugging
        } catch (IOException exception) {
            System.out.println("An Error Occurred!");
        }
    }

    /**
     * method for writing to a file with the user's guess
     * @param guess guess made by the user
     */
    private void writeFile(String guess) {

        // setting up the file path
        String directoryPath = "C:\\GitHub\\s25-pez-wordle-group1\\data";
        String fileName = "guesses.txt";
        String filePath = directoryPath + File.separator + fileName;

        // mechanism for writing to the file
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(guess);
            writer.newLine();
            System.out.println(guess + " is written to " + filePath);
        } catch (IOException error) {
            System.err.println("An error ocurred: " + error.getMessage());
        }

    }

    /**
     * used to initialize the the application
     */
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

    /**
     * the key pressed method
     * @param keyEvent the key press from the user
     */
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

        gameGrid.requestFocus();
    }

    @FXML
    /**
     * the button method for mouse events
     * @param mouseEvent the mouse click from the user
     */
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
        logoutButton.setVisible(true);
    }

    /**
     * method for opening the login menu
     */
    @FXML
    private void openLoginMenu() {

        if (!loggedIn) {

            // disabling the login button
            loginButton.setDisable(true);

            // creating a login stage
            Stage loginStage = new Stage();
            try {

                // using the FXML loader to access the .fxml file
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/wordle/gui/login.fxml"));

                // setting up the pane which loads the .fxml file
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

                // creating the guesses.txt file
                boolean filePresence = checkFileExistence("guesses.txt");
                if(filePresence == false) {
                    createFile();
                }

                loginStage.setOnCloseRequest(e -> loginButton.setDisable(false));
            } catch (IOException e) {
                System.out.println("There was an error reading the Login FXML file, please try again");
                loginButton.setDisable(false);
            }
        }
    }

    /**
     * the operations behind the admin button
     */
    @FXML
    private void openAdminMenu() throws IOException {

        // creating a new stage object
        Stage adminStage = new Stage();

        try {
            // loading up the .fxml file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/wordle/gui/admin.fxml"));

            // loaidng up the .fxml file
            Parent parent = loader.load();


            // creating a admin controller class
            AdminController controller = loader.getController();

            System.out.println("Controller instance: " + controller);


            // Passing the WordleController reference to AdminController (if needed)
            controller.setWordleController(this);

            // Passing the newly created stage to AdminController
            controller.setAdminStage(adminStage);

            // setting the stage with the .fxml file
            adminStage.setScene(new Scene(parent));

            // setting the title of the window
            adminStage.setTitle("Administrator View");

            // displaying the administrator window
            adminStage.show();
            
        } catch(IOException exception) {

            // printing out an error message in case things go wrong
            System.out.println("Error Opening the Window!");
            exception.printStackTrace();
        }

    }

    
    @FXML
    private void onLogoutClick() {
        loggedIn = false;
        username = null;
        loginButton.setText("Login");
        statsButton.setDisable(true);
        logoutButton.setVisible(false);
        
    }


    @FXML
    private void openStatsMenu() {
        // TODO
    }

    @FXML
    private void openSettingsMenu() {
        Stage settingsStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/wordle/gui/settings.fxml"));
            Parent pane = loader.load();
            SettingsController controller = loader.getController();
            controller.setWordleController(this);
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
        int randomGame = rand.nextInt(games.size());
        WordleGame game = games.get(randomGame);
        String letterAndPosition = game.getHint(randomGame);

        if (!letterAndPosition.isEmpty()) {
            String letter = letterAndPosition.substring(0, letterAndPosition.length() - 1);
            int position = Integer.parseInt(letterAndPosition
                    .substring(letterAndPosition.length() - 1));

            for (int i = 0; i < games.size(); i++) {
                if (i != randomGame) {
                    game = games.get(i);
                    game.addLetterAtPosition(letter, position);
                }
            }
        }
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

    public void updateStats() {
        // TODO
    }
}
