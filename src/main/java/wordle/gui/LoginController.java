package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;
    @FXML
    private Button loginButton;

    private String mode = "Login";

    @FXML
    private void switchMode(MouseEvent mouseEvent) {
        String mode = ((Label) mouseEvent.getSource()).getText();
        System.out.println(mode);
        if (!mode.equals(this.mode)) {
            this.mode = mode;
            loginButton.setText(mode);
        }
    }

    @FXML
    private void onPasswordEnter(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            validateLogin();
        }
    }

    @FXML
    private void onLoginClicked() {
        validateLogin();
    }

    private void validateLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (mode.equals("Login")) {

        } else {

        }
    }

}
