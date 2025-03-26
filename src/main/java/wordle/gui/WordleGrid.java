package wordle.gui;

import javafx.scene.layout.GridPane;

public class WordleGrid extends GridPane {

    /**
     * The number of rows in the grid -- The maximum number of guesses in the game
     */
    private final int rows;

    /**
     * The number of columns in the grid -- The length of the word
     */
    private final int cols;

    private final WordleTile[][] tiles;

    public WordleGrid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        tiles = new WordleTile[rows][cols];

        setHgap(2);
        setVgap(2);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                WordleTile tile = new WordleTile();
                add(tile, col, row);
                tiles[row][col] = tile;
            }
        }
    }
}
