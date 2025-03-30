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
import java.util.HashMap;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import wordle.FileStorage;
import wordle.WordDatabase;
import wordle.WordValidator;


public class WordleController {

    @FXML
    private GridPane grid;

    @FXML
    private GridPane keyboardRow1;

    @FXML
    private GridPane keyboardRow2;

    @FXML
    private GridPane keyboardRow3;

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

    private boolean foundCorrectWord;

    private final WordValidator wordValidator;
    private final WordDatabase wordDatabase;

    private final HashMap<Character, Integer> wordToInt;

    /*
     * the constructor for the controller
     */
    public WordleController() {
        labels = new Label[maxGuesses][wordSize];
        guesses = new String[maxGuesses][wordSize];
        keys = new Label[26];
        wordToInt = new HashMap<>();

        foundCorrectWord = false;
        wordValidator = new WordValidator();
        wordDatabase = new WordDatabase();
        String randomWord = wordDatabase.getNewWord();
        wordValidator.setReferenceWord(randomWord);
        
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
        grid.setFocusTraversable(true);

        int labelIndex = 0;
        for (int i = 0; i < maxGuesses; i++) {
            for (int j = 0; j < wordSize; j++) {
                labels[i][j] = (Label) grid.getChildren().get(labelIndex);
                labelIndex++;
            }
        }

        // the row one of the keyboard
        ObservableList<Node> row1Keys = keyboardRow1.getChildren();
        int keyCount = 0;
        for (int i = 0; i < row1Keys.size(); i++) {
            Label keyboardChar = (Label) row1Keys.get(i);
            keys[keyCount++] = keyboardChar;
            wordToInt.put(keyboardChar.getText().charAt(0), keyCount);
        }

        // the row two of the keyboard
        ObservableList<Node> row2Keys = keyboardRow2.getChildren();
        for (int i = 0; i < row2Keys.size(); i++) {
            Label keyboardChar = (Label) row2Keys.get(i);
            keys[keyCount++] = keyboardChar;
            wordToInt.put(keyboardChar.getText().charAt(0), keyCount);
        }

        // the row three of the keyboard
        ObservableList<Node> row3Keys = keyboardRow3.getChildren();
        for (int i = 0; i < row3Keys.size(); i++) {
            Label keyboardChar = (Label) row3Keys.get(i);
            keys[keyCount++] = keyboardChar;
            wordToInt.put(keyboardChar.getText().charAt(0), keyCount);
        }
    }

    /**
     * the key pressed method
     * @param keyEvent the key press from the user
     */
    @FXML
    private void onKeyPressed(KeyEvent keyEvent) {
        KeyCode code = keyEvent.getCode();
        if (code.isLetterKey()) {
            onLetterClicked(code.toString());
        } else if (code == KeyCode.ENTER) {
            onEnterClicked();
        } else if (code == KeyCode.BACK_SPACE) {
            onBackspaceClicked();
        }
    }

    @FXML
    /**
     * the button method for mouse events
     * @param mouseEvent the mouse click from the user
     */
    private void onMouseClicked(MouseEvent mouseEvent) {
        String letter = ((Label) mouseEvent.getSource()).getText();
        if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
            onLetterClicked(letter);
        } else if (letter.equals("ENTER")) {
            onEnterClicked();
        } else if (letter.equals("BACK")) {
            onBackspaceClicked();
        }
    }

    /**
     * method for clicking on a letter
     * @param letter a letter the user clicks on
     */
    private void onLetterClicked(String letter) {
        if (letterPos < wordSize && guessPos < maxGuesses) {
            guesses[guessPos][letterPos] = letter;
            labels[guessPos][letterPos].setText(letter);
            letterPos++;
        }
    }

    /**
     * method for clicking on the enter button
     */
    private void onEnterClicked() {
        if (letterPos == wordSize) {
            String word = String.join("", guesses[guessPos]);
            System.out.println(word);
            if (wordDatabase.isValid(word)) {
                writeFile(word);
                guessPos++;
                letterPos = 0;
                checkUserGuess(word);
            } else {
                for (int j = 0; j < wordSize; j++) {
                    changeLabelColor(labels[guessPos][j], "red");
                }
            }
            if (guessPos == maxGuesses || foundCorrectWord) {
                int guessCount = guessPos;
                guessPos = maxGuesses;
                newGameButton.setVisible(true);
                FileStorage.saveStats(username, wordValidator.getReferenceWord(), guesses, guessCount);
            }
        }
    }

    /**
     * method for hitting on backspace
     */
    private void onBackspaceClicked() {
        if (letterPos > 0) {
            letterPos--;
            guesses[guessPos][letterPos] = "";
            labels[guessPos][letterPos].setText("");
            changeLabelColor(labels[guessPos][letterPos], "white");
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
        } else {
            loggedIn = false;
            username = null;
            loginButton.setText("Login");
            statsButton.setDisable(true);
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
    /**
     * method for when the mouse hovers over login
     */
    private void onLoginHoverEnter() {
        if (loggedIn) {
            loginButton.setText("Logout");
        }
    }

    @FXML
    /**
     * 
     */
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
                Label textLabel = (Label) grid.getChildren().get(labelIndex);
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

        foundCorrectWord = false;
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
     * method for checking the guessed word by the user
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
            foundCorrectWord = true;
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
