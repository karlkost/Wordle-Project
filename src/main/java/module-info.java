module wordle {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires java.net.http;  
    requires com.fasterxml.jackson.databind;
    requires org.controlsfx.controls;

    exports wordle.gui;
    exports wordle.gui.controller to javafx.fxml; 
    
    opens wordle.gui to javafx.fxml, javafx.graphics;
    opens wordle.gui.controller to javafx.fxml;
}
