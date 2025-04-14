/**
 * Launcher.java
 *
 * @author Michael Wood
 * Created: 2/18/2025
 */
package wordle.gui;

import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;


public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        try {
            Parent pane = FXMLLoader.load(Launcher.class.getResource("/wordle/gui/main_layout.fxml"));
            stage.setScene(new Scene(pane));
            stage.setTitle("Wordle");
            stage.setResizable(false);
            stage.setOnCloseRequest(e -> {
                DatabaseManager.shutdown(); // Close the database connection
                Platform.exit(); // Exit all windows and application
            });
            stage.show();
            new Dictionary().fetchDefinition();
        } catch (IOException e) {
            System.out.println("There was an error reading the FXML file, please try again");
        }
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
