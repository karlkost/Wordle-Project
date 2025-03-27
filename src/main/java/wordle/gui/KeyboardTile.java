package wordle.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class KeyboardTile extends StackPane {

    private final Label label;
    private final String letter;
    private final Rectangle[] cornerIndicators;
    private final TileState[] gameStates;

    public KeyboardTile(String letter) {
        this.letter = letter;
        this.cornerIndicators = new Rectangle[4];
        this.gameStates = new TileState[4];

        setPrefSize(40, 40);
        setAlignment(Pos.CENTER);
        setStyle("-fx-border-color: black; -fx-border-width: 2px; -fx-font-size: 25px;");

        for (int i = 0; i < 4; i++) {
            cornerIndicators[i] = new Rectangle(20, 20, Color.WHITE);
            gameStates[i] = TileState.EMPTY;
        }

        label = new Label(letter);
        positionCorners();
        getChildren().addAll(cornerIndicators[0], cornerIndicators[1], cornerIndicators[2], cornerIndicators[3], label);
    }

    private void positionCorners() {
        StackPane.setAlignment(cornerIndicators[0], Pos.TOP_LEFT);
        StackPane.setAlignment(cornerIndicators[1], Pos.TOP_RIGHT);
        StackPane.setAlignment(cornerIndicators[2], Pos.BOTTOM_LEFT);
        StackPane.setAlignment(cornerIndicators[3], Pos.BOTTOM_RIGHT);
    }

    public void setGameState(int gameIndex, TileState state) {
        if (gameIndex >= 0 && gameIndex < 4) {
            gameStates[gameIndex] = state;
            updateCornerColor(gameIndex);
        }
    }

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

    public String getLetter() {
        return letter;
    }
}