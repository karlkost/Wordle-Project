package wordle.game.mode;

import wordle.game.WordleGame;

public interface GameMode {

    /**
     * Called when the game mode is activated.
     */
    //void onActivate();

    /**
     * Called when a guess is made in the game.
     * @param game The current game instance.
     */
    void onGuess(WordleGame game);

    //void onNewGame();

    default boolean saveStats() {
        return true;
    }

    default boolean enableKeyboard() {
        return true;
    }
}
