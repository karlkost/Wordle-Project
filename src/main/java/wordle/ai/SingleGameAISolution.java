/**
 * SingleGameAISolution.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.ai;

import wordle.game.WordleGame;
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
        if (wordleGames.size() != 1) {
            throw new IllegalArgumentException("SingleGameAISolution only supports one game at a time.");
        }
    }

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
