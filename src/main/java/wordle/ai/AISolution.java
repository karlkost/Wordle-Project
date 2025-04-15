/**
 * AISolution.java
 *
 * @author Michael Wood
 * Created: 4/11/2025
 */
package wordle.ai;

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
     *
     * @param numGames the number of games to run
     */
    public final void run(int numGames) {
        for (int gameNumber = 0; gameNumber < numGames; gameNumber++) {
            while (runningGames > 0) {
                for (int gameIndex = 0; gameIndex < wordleGames.size(); gameIndex++) {
                    WordleGame game = wordleGames.get(gameIndex);
                    if (!game.isGameOver()) {
                        String guess = generateGuess(gameIndex); // TODO might need to add some delay here to actually see the guesses
                        submitGuess(guess, gameIndex);
                        TileState[] feedback = game.getLastFeedback();
                        processFeedback(gameIndex, feedback);
                    } else {
                        runningGames--;
                    }
                }
            }
            // Adding new game(s) and reinitializing
            wordleController.addWordleGame(0);
            wordleGames = wordleController.getGames();
            runningGames = wordleGames.size();

            // Reset internal AI state IF NEEDED
            resetGameState(wordleGames);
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
    protected abstract String generateGuess(int gameIndex);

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
