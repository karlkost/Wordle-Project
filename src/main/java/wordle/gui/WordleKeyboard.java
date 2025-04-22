/**
 * WordleKeyboard.java
 * @author Michael Wood
 * Created: 3/26/2025
 */
package wordle.gui;

import java.util.HashMap;
import java.util.Map;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * A graphical representation of a keyboard for Wordle, allowing user interaction
 * and updating the state of keys based on game results.
 */
public class WordleKeyboard extends VBox {

    private final EventHandler<MouseEvent> mouseEventHandler;
    private final Map<Character, KeyboardTile> keyMap;
    private final int gameCount;
    private final int MAX_GAMES = 4;

    /**
     * Constructs a Wordle keyboard with the given mouse event handler and game count.
     *
     * @param mouseEventHandler The event handler for key clicks.
     * @param gameCount The number of active games (must not exceed {@code MAX_GAMES}).
     * @throws IllegalArgumentException if {@code gameCount} exceeds {@code MAX_GAMES}.
     */
    @SuppressWarnings("exports")
    public WordleKeyboard(EventHandler<MouseEvent> mouseEventHandler, int gameCount) {
        if (gameCount > MAX_GAMES) {
            throw new IllegalArgumentException("Game count cannot exceed " + MAX_GAMES);
        }
        this.mouseEventHandler = mouseEventHandler;
        this.keyMap = new HashMap<>();
        this.gameCount = gameCount;
        setSpacing(3);
        setAlignment(Pos.CENTER);
        initializeKeyboard();
    }

    /**
     * Initializes the keyboard layout using a standard QWERTY arrangement.
     * Special keys ("ENTER" and "BACK") are included on the bottom row.
     */
    private void initializeKeyboard() {
        // Define keyboard layout
        String[] rows = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};

        for (int row = 0; row < rows.length; row++) {
            GridPane rowPane = new GridPane();
            rowPane.setHgap(3);
            rowPane.setAlignment(Pos.CENTER);
            int colIndex = 0;

            if (row == rows.length - 1) {
                KeyboardTile enterKey = new KeyboardTile("ENTER");
                enterKey.setPrefSize(80, 40);
                enterKey.setOnMouseClicked(mouseEventHandler);
                rowPane.add(enterKey, colIndex++, 0);
            }

            for (char letter : rows[row].toCharArray()) {
                KeyboardTile key = new KeyboardTile(String.valueOf(letter));
                key.setOnMouseClicked(mouseEventHandler);
                keyMap.put(letter, key);
                rowPane.add(key, colIndex++, 0);
            }

            if (row == rows.length - 1) {
                KeyboardTile backspaceKey = new KeyboardTile("BACK");
                backspaceKey.setPrefSize(80, 40);
                backspaceKey.setOnMouseClicked(mouseEventHandler);
                rowPane.add(backspaceKey, colIndex, 0);
            }

            this.getChildren().add(rowPane);
        }
    }

    /**
     * Updates the visual state of a specific key based on the game index.
     * This method ensures that the key reflects the results of the corresponding game(s).
     *
     * @param gameIndex The index of the game (0-based).
     * @param key The character key to update.
     * @param state The new state to apply.
     * @throws IllegalArgumentException if {@code gameIndex} exceeds {@code gameCount - 1}.
     */
    public void setKeyState(int gameIndex, char key, TileState state) {
        if (gameIndex > gameCount - 1) {
            throw new IllegalArgumentException();
        }

        KeyboardTile tile = keyMap.get(key);

        switch (gameCount) {
            case 1 -> {
                for (int i = 0; i < MAX_GAMES; i++) {
                    tile.setGameState(i, state);
                }
            }
            case 2 -> {
                if (gameIndex == 0) {
                    tile.setGameState(0, state);
                    tile.setGameState(2, state);
                } else {
                    tile.setGameState(1, state);
                    tile.setGameState(3, state);
                }
            }
            case 3 -> {
                if (gameIndex == 2) {
                    for (int i = MAX_GAMES / 2; i < MAX_GAMES; i++) {
                        tile.setGameState(i, state);
                    }
                } else {
                    tile.setGameState(gameIndex, state);
                }
            }
            default -> tile.setGameState(gameIndex, state);
        }
    }

    /**
     * Clears the keyboard by resetting all keys to their default state.
     */
    public void clearKeyboard() {
        for (KeyboardTile tile : keyMap.values()) {
            tile.clear();
        }
    }
}
