/**
 * SingleGameAISolution.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.ai;

import wordle.WordleGame;
import wordle.gui.controller.WordleController;
import wordle.gui.ui.TileState;

import java.util.List;

/**
 * Abstract class representing a single-game AI solution for Wordle.
 * This class extends the AISolution class and provides a framework for generating guesses
 * and processing feedback for a single game instance.
 */
public abstract class SingleGameAISolution extends AISolution {

    public SingleGameAISolution(WordleController wordleController, List<WordleGame> wordleGames) {
        super(wordleController, wordleGames);
    }

    @Override
    protected String generateGuess(int gameIndex) {
        return generateGuess();
    }

    /**
     * Generate a guess for the current game.
     * @return the generated guess string
     */
    protected abstract String generateGuess();

    @Override
    protected void processFeedback(int gameIndex, TileState[] feedback) {
        processFeedback(feedback);
    }

    /**
     * Process the feedback received from the game.
     * @param feedback the feedback array containing tile states
     */
    protected abstract void processFeedback(TileState[] feedback);
}
