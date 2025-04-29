package wordle.game.mode;

import wordle.game.WordleGame;

public class MultiMode implements GameMode {

    private int gameCount = 0;

    public MultiMode(int gameCount) {
        this.gameCount = gameCount;
    }

    @Override
    public void onGuess(WordleGame game) {
        // Does nothing extra
    }

    @Override
    public String toString() {
        return "Multi{" + gameCount + "}";
    }
}
