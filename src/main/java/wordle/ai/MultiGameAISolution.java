/**
 * MultiGameAISolution.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.ai;

import wordle.game.WordleGame;
import wordle.gui.controller.WordleController;

import java.util.List;

/**
 * Abstract class for AI solutions that can handle multiple games.
 * Acts as a marker class for AI solutions that can handle multiple games.
 */
public abstract class MultiGameAISolution extends AISolution {

    public MultiGameAISolution(WordleController wordleController, List<WordleGame> wordleGames) {
        super(wordleController, wordleGames);
    }
}
