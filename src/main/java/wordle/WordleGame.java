package wordle;

import wordle.gui.TileState;
import wordle.gui.WordleGrid;
import wordle.gui.WordleKeyboard;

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

    private final WordValidator wordValidator;
    private final WordDatabase wordDatabase;
    private WordleKeyboard keyboard;

    public WordleGame(int maxGuesses, int wordLength, WordleKeyboard keyboard) {
        this.maxGuesses = maxGuesses;
        this.wordLength = wordLength;
        wordleGrid = new WordleGrid(maxGuesses, wordLength);
        this.keyboard = keyboard;

        wordValidator = new WordValidator();
        wordDatabase = new WordDatabase();
        String randomWord = wordDatabase.getNewWord();
        wordValidator.setReferenceWord(randomWord);
    }

    public WordleGame(int maxGuesses, int wordLength) {
        this(maxGuesses, wordLength, null);
    }

    public void setKeyboard(WordleKeyboard keyboard) {
        this.keyboard = keyboard;
    }

    public WordleGrid getWordleGrid() {
        return wordleGrid;
    }

    public void addLetter(String letter) {
        if (letterPos < wordLength && guessPos < maxGuesses) {
            wordleGrid.setLetter(guessPos, letterPos, letter);
            letterPos++;
        }
    }

    public void enter(int gameIndex) {
        if (letterPos == wordLength) {
            String word = wordleGrid.getWordFromRow(guessPos);
            if (wordDatabase.isValid(word)) {
                checkWord(word, gameIndex);
                guessPos++;
                letterPos = 0;
            } else {
                for (int col = 0; col < wordLength; col++) {
                    wordleGrid.setTileState(guessPos, col, TileState.INVALID);
                }
            }
            if (guessPos == maxGuesses) {
                int guessCount = guessPos;
                guessPos = maxGuesses;
                checkWord(word, gameIndex);
                //newGameButton.setVisible(true);
                //FileStorage.saveStats(username, wordValidator.getReferenceWord(), guesses, guessCount);
            }
        }
    }

    public void backspace() {
        if (letterPos > 0) {
            letterPos--;
            wordleGrid.setLetter(guessPos, letterPos, "");
            wordleGrid.setTileState(guessPos, letterPos, TileState.EMPTY);
        }
    }

    private void checkWord(String word, int gameIndex) {
        String code = wordValidator.validateWord(word);
        for (int col = 0; col < wordLength; col++) {

            TileState state;
            if (code.charAt(col) == '0') {
                state = TileState.INCORRECT;
            } else if (code.charAt(col) == '1') {
                state = TileState.MISPLACED;
            } else {
                state = TileState.CORRECT;
            }
            wordleGrid.setTileState(guessPos, col, state);

            if (keyboard != null) {
                keyboard.setKeyState(gameIndex, word.charAt(col), state);
            }
        }

    }
}
