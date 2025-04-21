/**
 * LetterTile.java
 * @author Michael Wood
 * Created: 3/26/2025
 */
package wordle.gui.ui;

import javafx.scene.control.Label;

/**
 * A GUI component representing a letter tile in Wordle.
 * Each tile displays a letter and changes color based on its state.
 */
public class LetterTile extends Label {

    private TileState state;
    private String letter;

    /**
     * Constructs a LetterTile with a specified letter.
     *
     * @param letter The letter to display on the tile.
     */
    public LetterTile(String letter) {
        super(letter);
        this.state = TileState.EMPTY;
        this.letter = letter;
        setPrefSize(40, 40);
        setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px; -fx-alignment: center;");
    }

    /**
     * Constructs an empty LetterTile.
     */
    public LetterTile() {
        this("");
    }


    public void setLetter(String letter) {
        this.letter = letter;
        setText(letter);
    }

    public void setState(TileState state) {
        this.state = state;
        updateStyle();
    }

    public TileState getState() {
        return state;
    }

    /**
     * Clears the tile, resetting it to an empty state.
     */
    public void clear() {
        this.letter = "";
        this.state = TileState.EMPTY;
        setText("");
        resetStyle();
    }

    public String getLetter() {
        return letter;
    }

    /**
     * Updates the style of the tile based on its state.
     */
    private void updateStyle() {
        switch (state) {
            case CORRECT:
                setBackgroundColor("green");
                break;
            case MISPLACED:
                setBackgroundColor("yellow");
                break;
            case INCORRECT:
                setBackgroundColor("gray");
                break;
            case INVALID:
                setBackgroundColor("red");
                break;
            default:
                resetStyle();
                break;
        }
    }

    /**
     * Resets the tile to its default (empty) appearance.
     */
    private void resetStyle() {
        setBackgroundColor("white");
    }

    /**
     * Sets the background color of the tile.
     *
     * @param color The color to set as the background.
     */
    private void setBackgroundColor(String color) {
        setStyle("-fx-background-color: " + color + "; -fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px; -fx-alignment: center;");
    }
}
