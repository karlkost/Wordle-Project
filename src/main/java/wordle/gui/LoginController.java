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
import wordle.database.DatabaseManager;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;
    @FXML
    private Label errorField;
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
        if (!mode.equals(this.mode)) {
            this.mode = mode;
            loginButton.setText(mode);
            loginStage.setTitle(mode);
        }
    }

    @FXML
    private void onEnter(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            if (keyEvent.getSource() == usernameField) {
                passwordField.requestFocus();
            } else if (keyEvent.getSource() == passwordField) {
                validateLogin();
            }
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
                wordleController.login(username);
            } else {
                errorField.setText("Invalid username or password");
            }
        } else if (mode.equals("Sign Up")) {
            // TODO MAKE SURE USER DOESN'T EXIST ALREADY
            DatabaseManager.insertUser(username, password);
            loginStage.close();
            wordleController.login(username);
//            if (FileStorage.savePassword(username, password)) {
//                loginStage.close();
//                wordleController.login(username);
//            } else {
//                errorField.setText("Account with that username already exists");
//            }
        }
    }

}
