package wordle;

import wordle.gui.WordleGrid;
import wordle.gui.WordleTile;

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

    public WordleGame(int maxGuesses, int wordLength) {
        this.maxGuesses = maxGuesses;
        this.wordLength = wordLength;
        wordleGrid = new WordleGrid(maxGuesses, wordLength);

        wordValidator = new WordValidator();
        wordDatabase = new WordDatabase();
        String randomWord = wordDatabase.getNewWord();
        wordValidator.setReferenceWord(randomWord);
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

    public void enter() {
        if (letterPos == wordLength) {
            String word = wordleGrid.getWordFromRow(guessPos);
            if (wordDatabase.isValid(word)) {
                checkWord(word);
                guessPos++;
                letterPos = 0;
            } else {
                for (int col = 0; col < wordLength; col++) {
                    wordleGrid.setTileState(guessPos, col, WordleTile.State.INVALID);
                }
            }
            if (guessPos == maxGuesses) {
                int guessCount = guessPos;
                guessPos = maxGuesses;
                checkWord(word);
                //newGameButton.setVisible(true);
                //FileStorage.saveStats(username, wordValidator.getReferenceWord(), guesses, guessCount);
            }
        }
    }

    public void backspace() {
        if (letterPos > 0) {
            letterPos--;
            wordleGrid.setLetter(guessPos, letterPos, "");
            wordleGrid.setTileState(guessPos, letterPos, WordleTile.State.EMPTY);
        }
    }

    private void checkWord(String word) {
        String code = wordValidator.validateWord(word);
        for (int col = 0; col < wordLength; col++) {
            if (code.charAt(col) == '0') {
                wordleGrid.setTileState(guessPos, col, WordleTile.State.INCORRECT);
            } else if (code.charAt(col) == '1') {
                wordleGrid.setTileState(guessPos, col, WordleTile.State.MISPLACED);
            } else {
                wordleGrid.setTileState(guessPos, col, WordleTile.State.CORRECT);
            }
        }
    }
}
