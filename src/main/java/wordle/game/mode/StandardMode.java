package wordle.game.mode;

import wordle.game.WordleGame;

public class StandardMode implements GameMode {

    @Override
    public void onGuess(WordleGame game) {
        // Does nothing additional
    }

    @Override
    public String toString() {
        return "Standard";
    }
}
