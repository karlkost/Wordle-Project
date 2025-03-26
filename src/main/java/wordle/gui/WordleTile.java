package wordle.gui;

import javafx.scene.control.Label;

public class WordleTile extends Label {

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

    public WordleTile() {
        super("");
        this.state = State.EMPTY;
        this.letter = "";
        setPrefSize(40, 40);
        setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px; -fx-alignment: center;");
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
                setStyle("-fx-background-color: green;");
                break;
            case MISPLACED:
                setStyle("-fx-background-color: yellow;");
                break;
            case INCORRECT:
                setStyle("-fx-background-color: gray;");
                break;
            case INVALID:
                setStyle("-fx-background-color: red;");
                break;
            default:
                resetStyle();
                break;
        }
    }

    private void resetStyle() {
        setStyle("-fx-background-color: white;");
    }
}
