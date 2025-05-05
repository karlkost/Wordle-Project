/**
 * WordleGame.java
 * @author Michael Wood
 * Created: 3/26/2025
 */
package wordle.game;

import javafx.scene.input.KeyEvent;
import wordle.database.DatabaseManager;
import wordle.database.WordDatabase;
import wordle.game.mode.GameMode;
import wordle.gui.ui.TileState;
import wordle.gui.ui.WordleGrid;
import wordle.gui.ui.WordleKeyboard;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The main game logic class for Wordle, handling user interactions, validation,
 * and grid updates.
 */
public class WordleGame {

    private final WordleGrid wordleGrid;

    /**
     * The maximum number of guesses the user can use
     */
    private final int maxGuesses;

    /**
     * How many letters the word is
     */
    private final int wordLength;

    /**
     * The position of the letter on the screen starting at index 0 (column number)
     */
    private int letterPos = 0;

    /**
     * The position of the guess on the screen starting at index 0 (row number)
     */
    private int guessPos = 0;

    private final List<GameMode> gameModes;

    private int numHints = 3;
    private final HashMap<Integer, String> referenceWordHints;

    private final WordValidator wordValidator;
    private final WordDatabase wordDatabase;
    private final WordleKeyboard keyboard;

    private final List<Object[]> keyEvents;

    private final String username;

    private boolean gameWon = false;

    private long elapsedTime;

    private final CompletableFuture<String> definition;

    //TURN ON IF YOU WANT TO PRINT THE WORD
    private final boolean DEBUG = true;

    /**
     * Constructs a new Wordle game with a specified grid size and keyboard.
     *
     * @param maxGuesses The maximum number of guesses a player can make.
     * @param wordLength The number of letters in the target word.
     * @param referenceWord The word to be guessed (can be empty for random selection).
     * @param wordDatabase The database of words to choose from.
     * @param username The username of the player (can be null).
     * @param keyboard The keyboard used for input (can be null).
     */
    public WordleGame(int maxGuesses, int wordLength, String referenceWord, WordDatabase wordDatabase, List<GameMode> gameModes, String username, WordleKeyboard keyboard) {
        this.maxGuesses = maxGuesses;
        this.wordLength = wordLength;
        this.username = username;
        this.wordleGrid = new WordleGrid(maxGuesses, wordLength);
        this.keyboard = keyboard;
        this.wordDatabase = wordDatabase;
        this.keyEvents = new ArrayList<>();
        this.gameModes = gameModes;
        this.elapsedTime = 0;

        wordValidator = new WordValidator();
        referenceWordHints = new HashMap<>();

        if (referenceWord.isEmpty()) {
            referenceWord = wordDatabase.getNewWord();
        }
        setReferenceWord(referenceWord);

        definition = WordleDictionary.fetchDefinition(referenceWord);

        if (DEBUG) {
            System.out.println(referenceWord);
        }
    }

    /**
     * Constructs a Wordle game without a keyboard (keyboard can be set later).
     *
     * @param maxGuesses The maximum number of guesses allowed.
     * @param wordLength The length of the word.
     * @param wordDatabase The database of words to choose from.
     */
    public WordleGame(int maxGuesses, int wordLength, WordDatabase wordDatabase, List<GameMode> gameModes) {
        this(maxGuesses, wordLength, "", wordDatabase, gameModes, null, null);
    }

    public WordleGrid getWordleGrid() {
        return wordleGrid;
    }

    /**
     * Adds a letter to the current guess, updating the grid.
     * If the row is full, additional letters are ignored.
     *
     * @param letter The letter to add to the current guess.
     */
    public void addLetter(String letter) {
        if (!wordleGrid.getLetter(guessPos, letterPos).isEmpty() && letterPos <= wordLength - 1 && !gameWon) {
            //checks to see if there are any more letters already entered
            checkTypedLetters();
            //enters the next letter the user entered to not overwrite and letters from hints
            wordleGrid.setLetter(guessPos, letterPos, letter);
            //goes to next position for user
            letterPos++;
        } else if (letterPos < wordLength && guessPos < maxGuesses && !gameWon) {
            wordleGrid.setLetter(guessPos, letterPos, letter);
            letterPos++;
            checkTypedLetters();
        }
    }

    private void checkTypedLetters() {
        while (!wordleGrid.getLetter(guessPos, letterPos).isEmpty()) {
            letterPos++;
        }
    }

    /**
     * Adds a letter to the current guess at a specified position
     *
     * @param letter - letter being added
     * @param position - position of the letter being added
     */
    public void addLetterAtPosition(String letter, int position) {
        if (position < wordLength && guessPos < maxGuesses && !gameWon) {
            wordleGrid.setLetter(guessPos, position, letter);
            wordleGrid.setTileState(guessPos, position, TileState.EMPTY);

            if (position == letterPos) {
                letterPos++;
            }
        }
    }

    /**
     * Processes the entered word when the player submits a guess.
     * If the word is valid, it checks against the correct word and updates the grid and keyboard.
     *
     * @param gameIndex The index of the game (for multi-game support).
     */
    public void enter(int gameIndex) {
        if (letterPos == wordLength) {
            String word = wordleGrid.getWordFromRow(guessPos);
            if (wordDatabase.isValid(word)) {
                checkWord(word, gameIndex);

                for (GameMode gameMode : gameModes) {
                    gameMode.onGuess(this);
                }

                guessPos++;
                letterPos = 0;
            } else {
                for (int col = 0; col < wordLength; col++) {
                    wordleGrid.setTileState(guessPos, col, TileState.INVALID);
                }
            }
            if (guessPos == maxGuesses || gameWon) {
                boolean saveStats = true;
                for (int i = 0; saveStats && i < gameModes.size(); i++) {
                    if (!gameModes.get(i).saveStats()) {
                        saveStats = false;
                    }
                }
                if (saveStats) {
                    DatabaseManager.saveStats(username, wordValidator.getReferenceWord(), wordleGrid.getGuesses(), gameModes, keyEvents, elapsedTime);
                }
            }
        }
    }

    /**
     * Returns the last feedback for the current guess.
     * This includes the tile states for each letter in the guess.
     *
     * @return An array of TileState representing the feedback for the last guess.
     */
    public TileState[] getLastFeedback() {
        TileState[] feedback = new TileState[wordLength];
        for (int i = 0; i < wordLength; i++) {
            feedback[i] = wordleGrid.getTileState(guessPos - 1, i);
        }
        return feedback;
    }

    /**
     * Removes the last letter entered by the user in the current guess.
     * Updates the grid to reflect the change.
     */
    public void backspace() {
        if (letterPos > 0) {
            letterPos--;
            wordleGrid.setLetter(guessPos, letterPos, "");
            wordleGrid.setTileState(guessPos, letterPos, TileState.EMPTY);
        }
    }

    /**
     * TODO
     */
    public String getHint(int gameIndex) {
        if (numHints <= 0 || referenceWordHints.isEmpty()) {
            System.out.println("Out of hints");
            return "";
        }
        numHints--;

        int hintPosition = referenceWordHints.keySet().iterator().next();
        String hintLetter = referenceWordHints.get(hintPosition).toUpperCase();

        wordleGrid.setLetter(guessPos, hintPosition, hintLetter);
        wordleGrid.setTileState(guessPos, hintPosition, TileState.CORRECT);

        if (letterPos == hintPosition) {
            letterPos++;
        }

        if (keyboard != null) {
            keyboard.setKeyState(gameIndex, hintLetter.charAt(0), TileState.CORRECT);
        }

        referenceWordHints.remove(hintPosition);
        return hintLetter + hintPosition;
    }

    public boolean isGameOver() {
        return gameWon || guessPos == maxGuesses;
    }

    public List<String> getPossibleWords() {
        return wordDatabase.getValidWords();
    }

    public int getMaxGuesses() {
        return maxGuesses;
    }

    public int getWordLength() {
        return wordLength;
    }

    public int getGuessPos() {
        return guessPos;
    }

    /**
     * Stores the hints in a hashmap as (position, letter)
     *
     * @param word - reference word to create the hints
     */
    private void createHints(String word) {
        for (int i = 0; i < word.length(); i++) {
            String letter = word.substring(i, i + 1);
            referenceWordHints.put(i, letter);
        }
    }

    /**
     * Checks a guessed word against the correct word and updates tile states accordingly.
     * Also updates the keyboard if available.
     *
     * @param word The guessed word.
     * @param gameIndex The index of the game (for multi-game support).
     */
    private void checkWord(String word, int gameIndex) {
        TileState[] states = wordValidator.validateWord(word);
        int correctTiles = 0;
        for (int col = 0; col < wordLength; col++) {
            TileState state = states[col];

            if (state == TileState.CORRECT) {
                correctTiles++;
                referenceWordHints.remove(col);
            }

            wordleGrid.setTileState(guessPos, col, state);

            if (keyboard != null) {
                keyboard.setKeyState(gameIndex, word.charAt(col), state);
            }
        }

        if (correctTiles == wordLength) {
            gameWon = true;
        }

        if (referenceWordHints.isEmpty()) {
            numHints = 0;
        }
    }

    public String getReferenceWord() {
        return wordValidator.getReferenceWord();
    }

    public boolean isGameWon() {
        return gameWon;
    }

    /**
     * Logs a key event for debugging or tracking purposes.
     * @param event The KeyEvent to log.
     */
    public void log(KeyEvent event) {
        Object[] entry = new Object[2];
        entry[0] = event.getCode().toString();
        entry[1] = new Timestamp(System.currentTimeMillis());
        keyEvents.add(entry);
    }

    public void setReferenceWord(String referenceWord) {
        wordValidator.setReferenceWord(referenceWord);
        referenceWordHints.clear();
        createHints(referenceWord);
    }

    public void setElapsedTime(long elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    public int getNumHints() {
        return numHints;
    }

    public String getDefinition() {
        return definition.join();
    }
}
