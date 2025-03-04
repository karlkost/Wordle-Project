module wordle {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires jargon2.api;

    opens wordle.gui to javafx.fxml, javafx.graphics; //For FXML controllers in wordle.gui and used directly in code
    opens wordle to javafx.fxml; //If you have fxml files that use classes in the wordle package you will need to add this line
}