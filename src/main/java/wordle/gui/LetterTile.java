package wordle.gui;

import javafx.scene.control.Label;

public class LetterTile extends Label {

    public enum State {
        /**
         * A tile which is unused
         */
        EMPTY,
        /**
         * A tile which has been correctly placed
         */
        CORRECT,
        /**
         * A tile which has been placed but not in the word
         */
        INCORRECT,
        /**
         * A tile which has been placed but is not in the correct position
         */
        MISPLACED,
        /**
         * A tile which causes an error (invalid entry)
         */
        INVALID
    }

    private State state;
    private String letter;

    public LetterTile(String letter) {
        super(letter);
        this.state = State.EMPTY;
        this.letter = letter;
        setPrefSize(40, 40);
        setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px; -fx-alignment: center;");
    }

    public LetterTile() {
        this("");
    }

    public void setLetter(String letter) {
        this.letter = letter;
        setText(letter);
    }

    public void setState(State state) {
        this.state = state;
        updateStyle();
    }

    public void clear() {
        this.letter = "";
        this.state = State.EMPTY;
        setText("");
        resetStyle();
    }

    public String getLetter() {
        return letter;
    }

    public State getState() {
        return state;
    }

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

    private void resetStyle() {
        setBackgroundColor("white");
    }

    private void setBackgroundColor(String color) {
        setStyle("-fx-background-color: " + color + "; -fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px; -fx-alignment: center;");
    }
}
