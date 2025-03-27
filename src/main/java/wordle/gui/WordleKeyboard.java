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
    private final Map<Character, LetterTile> keyMap;

    public WordleKeyboard(EventHandler<MouseEvent> mouseEventHandler) {
        this.mouseEventHandler = mouseEventHandler;
        this.keyMap = new HashMap<>();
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
                LetterTile enterKey = new LetterTile("ENTER");
                enterKey.setPrefSize(80, 40);
                enterKey.setOnMouseClicked(mouseEventHandler);
                rowPane.add(enterKey, colIndex++, 0);
            }

            for (char letter : rows[row].toCharArray()) {
                LetterTile key = new LetterTile(String.valueOf(letter));
                key.setOnMouseClicked(mouseEventHandler);
                keyMap.put(letter, key);
                rowPane.add(key, colIndex++, 0);
            }

            if (row == rows.length - 1) {
                LetterTile backspaceKey = new LetterTile("BACK");
                backspaceKey.setPrefSize(80, 40);
                backspaceKey.setOnMouseClicked(mouseEventHandler);
                rowPane.add(backspaceKey, colIndex, 0);
            }

            this.getChildren().add(rowPane);
        }
    }
}
