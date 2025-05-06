/**
 * AdminController.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.gui.controller;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import wordle.game.WordleGame;
import wordle.database.*;
import wordle.database.records.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class AdminController {

    @FXML
    private ListView<String> additionalWordListView;
    @FXML
    private ListView<String> excludedWordListView;
    @FXML
    private Slider statsLimitSlider;
    @FXML
    private ListView<WordStat> wordsView;
    @FXML
    private ListView<LetterStat> lettersView;
    @FXML
    private ListView<GuessStat> guessesView;
    @FXML
    private ListView<UserStat> usersView;
    @FXML
    private TreeView<Object> gameTreeView;

    private WordleController wordleController;
    private WordDatabase wordDatabase;
    private List<WordleGame> games;

    private int limit = 30;

    @FXML
    private void initialize() {
        additionalWordListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        excludedWordListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Platform.runLater(() -> {
            loadStats();
            loadWords();
        });
    }

    @FXML
    private void setStatsLimit() {
        if (statsLimitSlider.getValue() != limit) {
            limit = (int) statsLimitSlider.getValue();
            loadStats();
        }
    }

    private void loadStats() {
        AdminStats stats = DatabaseManager.getAdminStats(limit);
        if (stats != null) {
            fillLists(stats);
            loadGameStats(stats);
        }
    }

    private void loadWords() {
        List<String>[] adminWords = DatabaseManager.getAdminWords();
        additionalWordListView.getItems().setAll(adminWords[0]);
        excludedWordListView.getItems().setAll(adminWords[1]);
    }

    private void fillLists(AdminStats stats) {
        wordsView.getItems().setAll(stats.getWords());
        lettersView.getItems().setAll(stats.getLetters());
        guessesView.getItems().setAll(stats.getGuesses());
        usersView.getItems().setAll(stats.getUsers());
        // todo save that stage to list so that when admin menu gets closed you can loop through that list of stages and close them all
    }

    private void loadGameStats(AdminStats stats) {
        TreeItem<Object> rootItem = new TreeItem<>("Games");
        rootItem.setExpanded(true);
        gameTreeView.setRoot(rootItem);

        for (GameStat game : stats.getGames()) {
            TreeItem<Object> gameItem = new TreeItem<>(game);
            rootItem.getChildren().add(gameItem);

            for (GameGuessStat guess : game.getGuesses()) {
                gameItem.getChildren().add(new TreeItem<>(guess));
            }
        }
    }

    /**
     * wordleController instance to be used by adminController
     *
     * @param wordleController the wordle controller
     */
    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setWordDatabase(WordDatabase wordDatabase) {
        this.wordDatabase = wordDatabase;
    }

    public void setGames(List<WordleGame> games) {
        this.games = games;
    }

    @FXML
    private void getNewReferenceWords() {
        //getting information to process input words from controller
        int wordLength = wordleController.getWordLength();
        int gameCount = wordleController.getGameCount();
        List<TextField> textBoxes = new ArrayList<>();

        Stage wordInput = new Stage();
        VBox vBox = new VBox();
        GridPane gridPane = new GridPane();
        vBox.getChildren().add(gridPane);

        Label errorLabel = new Label("");
        Button enterBtn = getButton(textBoxes, wordLength, errorLabel);

        for (int i = 0; i < gameCount; i++) {
            Label gameLabel = new Label("Game " + (i + 1));
            gameLabel.setPadding(new Insets(0, 10, 0, 5));
            TextField wordField = new TextField();
            textBoxes.add(wordField);
            HBox hBox = new HBox(gameLabel, wordField);
            hBox.setPadding(new Insets(10, 5, 10, 0));

            int currentIndex = i;
            wordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    if (currentIndex < textBoxes.size() - 1) {
                        //set focus to the next text field
                        textBoxes.get(currentIndex + 1).requestFocus();
                    } else {
                        //press the enter button when on last text field
                        enterBtn.fire();
                    }
                }
            });


            int row = i / 2;
            int col = i % 2;
            gridPane.add(hBox, col, row);
        }

        HBox hBox = new HBox(errorLabel);
        hBox.setPadding(new Insets(5, 0, 5, 0));
        hBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(hBox);

        hBox = new HBox(enterBtn);
        hBox.setPadding(new Insets(0, 0, 10, 0));
        hBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(hBox);

        wordInput.setScene(new Scene(vBox));
        wordInput.show();
    }

    private Button getButton(List<TextField> textBoxes, int wordLength, Label errorLabel) {
        Button enterBtn = new Button("Enter Word(s)");

        enterBtn.setOnAction(event -> {
            boolean properWords = true;
            List<String> inputWords = new ArrayList<>();
            //ensures all words have the proper length
            for (int i = 0; i < textBoxes.size(); i++) {
                TextField txtField = textBoxes.get(i);
                String currentWord = txtField.getText();

                //check if currentWord is a number
                if (currentWord.matches("\\d+")) {
                    //convert it to an index
                    int index = Integer.parseInt(currentWord);

                    //check if index is less than database length
                    if (index < wordDatabase.getTotalWords()) {
                        currentWord = wordDatabase.getWordAtIndex(index);
                    } else {
                        properWords = false;
                        errorLabel.setText("Index out of bounds for Game " + (i + 1));
                        txtField.requestFocus();
                    }
                    //check if word length inputted and expected word length is same, also allows for empty strings
                } else if (currentWord.length() != wordLength && !currentWord.isEmpty()) {
                    properWords = false;
                    errorLabel.setText("Bad Word Length for Game " + (i + 1));
                    txtField.requestFocus();

                    //makes sure that the word is a valid word that the user can guess
                } else if (!wordDatabase.isValid(currentWord) && !currentWord.isEmpty()) {
                    properWords = false;
                    errorLabel.setText("Invalid Word for Game " + (i + 1));
                    txtField.requestFocus();
                }
                //adds the word to the list
                inputWords.add(currentWord);
            }
            //if all words have the proper word length for the game
            if (properWords) {
                errorLabel.setText(inputWords + " Successfully Queued");
                //add the words to the queue
                wordleController.addReferenceWordQueue(inputWords);
            }
        });
        return enterBtn;
    }

    @FXML
    private void addAdditionalWords() { // TODO error if no possible words to select
        List<String> words = loadWordsFromFile(); // todo make async because it takes forever
        DatabaseManager.insertAdminWords("additional_words", words);
        additionalWordListView.getItems().addAll(words);
        wordleController.addWordleGame(0); // todo if async possibly dont refresh game?
        wordDatabase.refresh();
    }

    @FXML
    private void addExcludedWords() { // TODO MAKE SURE DUPLICATES DON"t GET IN
        List<String> words = loadWordsFromFile();
        DatabaseManager.insertAdminWords("excluded_words", words);
        excludedWordListView.getItems().addAll(words);
        wordleController.addWordleGame(0);
        wordDatabase.refresh();
    }

    private List<String> loadWordsFromFile() {
        List<String> words = new ArrayList<>();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        File selectedFile = fileChooser.showOpenDialog(new Stage());
        if (selectedFile != null) {
            try {
                words = Files.readAllLines(selectedFile.toPath());
            } catch (IOException e) {
                System.out.println("There was an error reading the file");
            }
        }
        return words;
    }

    @FXML
    private void clearAdditionalWords() { // todo async
        if (!additionalWordListView.getItems().isEmpty()) {
            DatabaseManager.deleteAdminWords("additional_words");
            additionalWordListView.getItems().clear();
            wordleController.addWordleGame(0);
            wordDatabase.refresh();
        }
    }

    @FXML
    private void clearExcludedWords() { // todo async
        if (!excludedWordListView.getItems().isEmpty()) {
            DatabaseManager.deleteAdminWords("excluded_words");
            excludedWordListView.getItems().clear();
            wordleController.addWordleGame(0);
            wordDatabase.refresh();
        }
    }

    @FXML
    private void onListKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.DELETE) {
            if (event.getSource() == additionalWordListView) {
                ObservableList<String> selectedItems = additionalWordListView.getSelectionModel().getSelectedItems();
                DatabaseManager.deleteAdminWords("additional_words", selectedItems);
                additionalWordListView.getItems().removeAll(selectedItems);
            } else if (event.getSource() == excludedWordListView) {
                ObservableList<String> selectedItems = excludedWordListView.getSelectionModel().getSelectedItems();
                DatabaseManager.deleteAdminWords("excluded_words", selectedItems);
                excludedWordListView.getItems().removeAll(selectedItems);
            }
            wordleController.addWordleGame(0);
            wordDatabase.refresh();
        }
    }

    @FXML
    private void openAISolutionMenu() {
        Stage AIStage = new Stage();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/ai.fxml"));
            Parent pane = loader.load();
            AIController controller = loader.getController();
            controller.setWordleController(wordleController);
            controller.setGames(games);
            AIStage.setScene(new Scene(pane));
            AIStage.setTitle("AI Solution");
            AIStage.setResizable(false);
            AIStage.setAlwaysOnTop(true);
            AIStage.show();
        } catch (IOException e) {
            System.out.println("There was an error reading the AI FXML file, please try again");
        }
    }

    @FXML
    private void onUserKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            UserStat selectedUser = usersView.getSelectionModel().getSelectedItem();
            Stage statsStage = new Stage();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/user_stats.fxml"));
                Parent pane = loader.load();
                UserStatsController controller = loader.getController();
                controller.setStatsStage(statsStage);
                controller.setUsername(selectedUser.getUsername());
                statsStage.setScene(new Scene(pane));
                statsStage.setTitle("Statistics");
                statsStage.setResizable(false);
                statsStage.setAlwaysOnTop(true);
                statsStage.show();
            } catch (IOException e) {
                System.out.println("There was an error with the User Stats FXML file");
            }
        }
    }

    @FXML
    private void viewKeylogging() {
        TreeItem<Object> selectedItem = gameTreeView.getSelectionModel().getSelectedItem();
        if (selectedItem == null || !(selectedItem.getValue() instanceof GameStat)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Please Select a Game");
            alert.setContentText("Please Select a Game from the list of games below");
            alert.show();
        } else {
            GameStat selectedGame = (GameStat) selectedItem.getValue();
            int gameId = selectedGame.getGameId();

            Stage keyLogStage = new Stage();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/keylog.fxml"));
                Parent pane = loader.load();
                KeyLogController controller = loader.getController();
                controller.setGameId(gameId);
                keyLogStage.setScene(new Scene(pane));
                keyLogStage.setTitle("KeyLog GameId: " + gameId);
                keyLogStage.setResizable(false);
                keyLogStage.setAlwaysOnTop(true);
                keyLogStage.show();
            } catch (IOException e) {
                System.out.println("There was an error reading the KeyLog FXML file, please try again");
            }
        }
    }
}
