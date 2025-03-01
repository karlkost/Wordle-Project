package wordle.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import wordle.FileStorage;
import wordle.HashUtil;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;
    @FXML
    private Button loginButton;

    private Stage loginStage;
    private WordleController wordleController;

    private String mode = "Login";

    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setLoginStage(Stage loginStage) {
        this.loginStage = loginStage;
    }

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
            if(HashUtil.verifyPassword(password, FileStorage.loadPassword(username))) {
                loginStage.close();
                wordleController.login();
            }
        } else {
            FileStorage.savePassword(username, password);
        }
    }

}
