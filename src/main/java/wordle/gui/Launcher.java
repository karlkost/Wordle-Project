package wordle.gui;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        try {
<<<<<<< HEAD
            Parent pane = FXMLLoader.load(getClass().getResource("/layout.fxml"));
=======
            Parent pane = FXMLLoader.load(getClass().getResource("/wordle/gui/layout.fxml"));
>>>>>>> test
            stage.setScene(new Scene(pane));
            stage.setTitle("Wordle");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            System.out.println("There was an error reading the FXML file, please try again");
        }
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
