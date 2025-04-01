package wordle.gui;

import java.io.IOException;
import java.net.URL;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        try {

            URL fxmlLocation = getClass().getResource("/wordle/gui/admin.fxml");
            System.out.println("FXML Location: " + fxmlLocation); 

            if (fxmlLocation == null) {
                System.err.println("ERROR: admin.fxml not found! Check the path.");
                return;
            }

            
            Parent pane = FXMLLoader.load(Launcher.class.getResource("/wordle/gui/main_layout.fxml"));
            stage.setScene(new Scene(pane));
            stage.setTitle("Wordle");
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            System.out.println("There was an error reading the FXML file, please try again");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
