package wordle.gui;

import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;
import wordle.game.WordleDictionary;


public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        try {
            Parent pane = FXMLLoader.load(Launcher.class.getResource("/gui/main_layout.fxml"));
            stage.setScene(new Scene(pane));
            stage.setTitle("Wordle");
            stage.setResizable(false);
            stage.setOnCloseRequest(e -> {
                WordleDictionary.shutdown();
                DatabaseManager.shutdown(); // Close the database connection
                Platform.exit(); // Exit all windows and application
            });
            stage.show();
        } catch (IOException e) {
            System.out.println("There was an error reading the FXML file, please try again");
        }
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
