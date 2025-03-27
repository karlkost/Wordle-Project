package wordle.gui;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

public class WordleKeyboard extends VBox {

    private final EventHandler<MouseEvent> mouseEventHandler;
    private final Map<Character, KeyboardTile> keyMap;
    private final int gameCount;
    private final int MAX_GAMES = 4;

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

    public void setKeyState(int gameIndex, char key, TileState state) {
        if (gameIndex > gameCount - 1) {
            throw new IllegalArgumentException();
        }

        KeyboardTile tile = keyMap.get(key);

        if (gameCount == 1) {
            for (int i = 0; i < MAX_GAMES; i++) {
                tile.setGameState(i, state);
            }
        } else if (gameCount == 2) {
            if (gameIndex == 0) {
                tile.setGameState(0, state);
                tile.setGameState(2, state);
            } else {
                tile.setGameState(1, state);
                tile.setGameState(3, state);
            }
        } else if (gameCount == 3) {
            if (gameIndex == 2) {
                for (int i = MAX_GAMES / 2; i < MAX_GAMES; i++) {
                    tile.setGameState(i, state);
                }
            } else {
                tile.setGameState(gameIndex, state);
            }
        } else {
            tile.setGameState(gameIndex, state);
        }
    }
}
