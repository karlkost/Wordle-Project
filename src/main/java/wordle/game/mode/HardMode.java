package wordle.game.mode;

import wordle.game.WordleGame;
import wordle.gui.ui.WordleGrid;

public class HardMode implements GameMode {

    @Override
    public void onGuess(WordleGame game) {
        WordleGrid grid = game.getWordleGrid();
        int row = game.getGuessPos();
        for (int col = 0; col < game.getWordLength(); col++) {
            grid.getTile(row, col).setText("");
        }
    }

    @Override
    public boolean enableKeyboard() {
        return false;
    }

    @Override
    public String toString() {
        return "Hard";
    }
}
