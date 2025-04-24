package wordle.game.mode;

import wordle.game.WordleGame;

public class TimedMode implements GameMode {

    @Override
    public void onGuess(WordleGame game) {
        // nothing on guess
    }

    @Override
    public String toString() {
        return "Timed";
    }
}
