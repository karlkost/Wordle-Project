/**
 * KeyboardTile.java
 * @author Michael Wood
 * Created: 3/26/2025
 */
package wordle.gui.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Represents a keyboard tile with four corner indicators, each corresponding to a different game.
 */
public class KeyboardTile extends StackPane {

    private final String letter;
    private final Rectangle[] cornerIndicators;
    private final TileState[] gameStates;

    /**
     * Constructs a KeyboardTile with the given letter.
     *
     * @param letter The letter displayed on the tile.
     */
    public KeyboardTile(String letter) {
        this.letter = letter;
        this.cornerIndicators = new Rectangle[4];
        this.gameStates = new TileState[4];

        setPrefSize(40, 40);
        setAlignment(Pos.CENTER);
        setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px;");

        // TODO FIX ALLIGNMENT likely something to do with the grid not just the tile
        for (int i = 0; i < 4; i++) {
            cornerIndicators[i] = new Rectangle(20, 20, Color.WHITE);
            gameStates[i] = TileState.EMPTY;
        }

        getChildren().addAll(cornerIndicators[0], cornerIndicators[1], cornerIndicators[2], cornerIndicators[3], new Label(letter));
        positionCorners();
    }

    /**
     * Positions the corner indicators in the four corners of the tile.
     */
    private void positionCorners() {
        StackPane.setAlignment(cornerIndicators[0], Pos.TOP_LEFT);
        StackPane.setAlignment(cornerIndicators[1], Pos.TOP_RIGHT);
        StackPane.setAlignment(cornerIndicators[2], Pos.BOTTOM_LEFT);
        StackPane.setAlignment(cornerIndicators[3], Pos.BOTTOM_RIGHT);
    }

    /**
     * Sets the game state for a specific game and updates the corresponding corner indicator.
     *
     * @param gameIndex The index of the game (0-3).
     * @param state     The new state of the tile for the specified game.
     */
    public void setGameState(int gameIndex, TileState state) {
        if ((gameIndex >= 0 && gameIndex < 4) && (gameStates[gameIndex] != TileState.CORRECT)) {
            gameStates[gameIndex] = state;
            updateCornerColor(gameIndex);
        }
    }

    /**
     * Updates the color of the specified corner indicator based on the game state.
     *
     * @param gameIndex The index of the game (0-3).
     */
    private void updateCornerColor(int gameIndex) {
        switch (gameStates[gameIndex]) {
            case CORRECT:
                cornerIndicators[gameIndex].setFill(Color.GREEN);
                break;
            case MISPLACED:
                cornerIndicators[gameIndex].setFill(Color.YELLOW);
                break;
            case INCORRECT:
                cornerIndicators[gameIndex].setFill(Color.GRAY);
                break;
            case INVALID:
                cornerIndicators[gameIndex].setFill(Color.RED);
                break;
            default:
                cornerIndicators[gameIndex].setFill(Color.WHITE);
                break;
        }
    }

    /**
     * Clears the tile, resetting it to an empty state.
     */
    public void clear() {
        for (int i = 0; i < gameStates.length; i++) {
            setGameState(i, TileState.EMPTY);
        }
    }

    public String getLetter() {
        return letter;
    }
}