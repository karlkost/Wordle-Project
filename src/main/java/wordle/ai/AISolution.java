/**
 * AISolution.java
 *
 * @author Michael Wood
 * Created: 4/11/2025
 */
package wordle.ai;

import javafx.animation.PauseTransition;
import javafx.util.Duration;
import wordle.WordleGame;
import wordle.gui.controller.WordleController;
import wordle.gui.ui.TileState;

import java.util.List;

public abstract class AISolution {

    private List<WordleGame> wordleGames;
    private final WordleController wordleController;
    private int runningGames;

    public AISolution(WordleController wordleController, List<WordleGame> wordleGames) {
        this.wordleController = wordleController;
        this.wordleGames = wordleGames;
        runningGames = wordleGames.size();
    }

    /**
     * Starts the AI solution for the specified number of games.
     * The AI will run until all games are over.
     * @param numGames the number of games to run
     * @param delay pause duration in milliseconds between guesses
     */
    public final void run(int numGames, int delay) {
        runGames(0, numGames, delay);
    }

    private void runGames(int currentGame, int totalGames, int delay) {
        if (currentGame < totalGames) {
            // Reset runningGames for the current set of games.
            runningGames = wordleGames.size();
            processGuesses(delay, () -> {
                if (currentGame != totalGames - 1) {
                    // Adding new game(s) and reinitializing
                    wordleController.addWordleGame(0);
                    wordleGames = wordleController.getGames();
                    runningGames = wordleGames.size();
                    resetGameState(wordleGames);
                }
                runGames(currentGame + 1, totalGames, delay);
            });
        }
    }

    @SuppressWarnings("unused")
    private void processGuesses(int delay, Runnable onComplete) {
        if (runningGames <= 0) {
            // All games are over for this round: move to next game.
            onComplete.run();
        } else {
            String guess = generateGuess();
            for (int gameIndex = 0; gameIndex < wordleGames.size(); gameIndex++) {
                WordleGame game = wordleGames.get(gameIndex);
                if (!game.isGameOver()) {
                    submitGuess(guess, gameIndex);
                    TileState[] feedback = game.getLastFeedback();
                    processFeedback(gameIndex, feedback);
                } else {
                    runningGames--;
                }
            }
            PauseTransition pause = new PauseTransition(Duration.millis(delay));
            pause.setOnFinished(e -> processGuesses(delay, onComplete));
            pause.play();
        }
    }

    private void submitGuess(String guess, int gameIndex) {
        WordleGame game = wordleGames.get(gameIndex);
        for (int i = 0; i < guess.length(); i++) {
            game.addLetter(String.valueOf(guess.charAt(i)).toUpperCase());
        }
        game.enter(gameIndex);
    }

    /**
     * Must be implemented by competitors to generate their next guess.
     * @return the next guessed word
     */
    protected abstract String generateGuess();

    /**
     * Process the feedback from the submitted guess.
     * Competitors can update AI strategy based on the feedback.
     * @param feedback the feedback string from the game
     */
    protected abstract void processFeedback(int gameIndex, TileState[] feedback);

    /**
     * Reset any internal state that should be restarted for new games.
     */
    protected abstract void resetGameState(List<WordleGame> wordleGames);
}
