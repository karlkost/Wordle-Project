package wordle.gui;

public enum TileState {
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
