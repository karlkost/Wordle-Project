module wordle {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires jargon2.api;

    opens wordle.gui to javafx.fxml, javafx.graphics; 
    opens wordle to javafx.fxml; 
}