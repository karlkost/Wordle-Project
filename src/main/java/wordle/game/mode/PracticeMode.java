package wordle.game.mode;

import wordle.game.WordleGame;

public class PracticeMode implements GameMode {

    @Override
    public void onGuess(WordleGame game) {
        // Does nothing on guess
    }

    @Override
    public boolean saveStats() {
        return false; // Do not save stats in practice mode
    }
}
