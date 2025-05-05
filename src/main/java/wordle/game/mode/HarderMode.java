package wordle.game.mode;

import wordle.game.WordleGame;
import wordle.gui.ui.TileState;
import wordle.gui.ui.WordleGrid;

public class HarderMode implements GameMode{
    @Override
    public void onGuess(WordleGame game) {
        WordleGrid grid = game.getWordleGrid();
        int row = game.getGuessPos();
        for (int col = 0; col < game.getWordLength(); col++) {
            grid.getTile(row, col).setText("");
        }
        if (row >= 1) {
            for (int col = 0; col < game.getWordLength(); col++) {
                grid.setTileState(row - 1, col, TileState.INCORRECT);
            }
        }
    }

    @Override
    public boolean enableKeyboard() {
        return false;
    }

    @Override
    public String toString() {
        return "Harder";
    }
}
