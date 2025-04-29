/**
 * WordleGrid.java
 * @author Michael Wood
 * Created: 3/26/2025
 */
package wordle.gui.ui;

import javafx.scene.layout.GridPane;

/**
 * A GUI component representing the Wordle game grid.
 * It manages the layout and state of all letter tiles used in the game.
 */
public class WordleGrid extends GridPane {

    /**
     * The number of rows in the grid -- The maximum number of guesses in the game
     */
    private final int rows;

    /**
     * The number of columns in the grid -- The length of the word
     */
    private final int cols;

    private final LetterTile[][] tiles;

    /**
     * Constructs a WordleGrid with the specified number of rows and columns.
     *
     * @param rows The number of rows (maximum guesses).
     * @param cols The number of columns (word length).
     */
    public WordleGrid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        tiles = new LetterTile[rows][cols];

        setHgap(3);
        setVgap(3);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                LetterTile tile = new LetterTile();
                add(tile, col, row);
                tiles[row][col] = tile;
            }
        }

        this.setWidth(cols * 40 + (cols - 1) * 3);
        this.setHeight(rows * 40 + (rows - 1) * 3);
    }

    /**
     * Sets a letter at a specific position in the grid.
     *
     * @param row    The row index of the tile.
     * @param col    The column index of the tile.
     * @param letter The letter to set.
     */
    public void setLetter(int row, int col, String letter) {
        if (isValidPosition(row, col)) {
            tiles[row][col].setLetter(letter);
        }
    }

    public String getLetter(int row, int col) {
        if (isValidPosition(row, col)) {
            return tiles[row][col].getLetter();
        } else {
            return "";
        }
    }

    /**
     * Sets the state of a tile at a specific position in the grid.
     * The state determines the color of the tile (e.g., correct, misplaced, incorrect).
     *
     * @param row   The row index of the tile.
     * @param col   The column index of the tile.
     * @param state The new state to apply.
     */
    public void setTileState(int row, int col, TileState state) {
        if (isValidPosition(row, col)) {
            tiles[row][col].setState(state);
        }
    }

    public TileState getTileState(int row, int col) {
        if (isValidPosition(row, col)) {
            return tiles[row][col].getState();
        }
        return null;
    }

    /**
     * Clears all tiles in the grid, resetting them to an empty state.
     */
    public void clearGrid() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                tiles[i][j].clear();
            }
        }
    }

    /**
     * Retrieves the word formed by the letters in a specific row.
     *
     * @param row The row index.
     * @return The word formed by the letters in the row.
     */
    public String getWordFromRow(int row) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < cols; col++) {
            sb.append(tiles[row][col].getLetter());
        }
        return sb.toString();
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    /**
     * Retrieves all guesses made in the grid.
     *
     * @return An array of strings representing the guesses.
     */
    public String[] getGuesses() {
        String[] guesses = new String[rows];
        for (int row = 0; row < rows; row++) {
            guesses[row] = getWordFromRow(row).toLowerCase();
        }
        return guesses;
    }

    public LetterTile getTile(int row, int col) {
        if (isValidPosition(row, col)) {
            return tiles[row][col];
        }
        return null;
    }
}
