package wordle.gui.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;

/**
 * the login controller class
 */
public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    private Stage loginStage;
    @FXML
    private Label errorField;
    private WordleController wordleController;
    private String mode = "Login";
    @FXML
    private VBox requirementsBox;
    @FXML
    private Label lengthReq, letterReq, specialCharReq, numberReq, noSpaceReq;
    private final BooleanProperty signUpMode = new SimpleBooleanProperty(false);


    public void setWordleController(WordleController wordleController) {
        this.wordleController = wordleController;
    }

    public void setLoginStage(Stage loginStage) {
        this.loginStage = loginStage;
    }

    @FXML
    private void initialize() {
        Label[] allRequirements = {lengthReq, letterReq, specialCharReq, numberReq, noSpaceReq};
        for (Label requirement : allRequirements) {
            requirement.setUserData(requirement.getText());
        }

        // show/hide the box when password is/is not clicked on
        requirementsBox.visibleProperty().bind(passwordField.focusedProperty().and(signUpMode));
        requirementsBox.managedProperty().bind(passwordField.focusedProperty().and(signUpMode));

        // live–validate on each text change
        passwordField.textProperty().addListener((obs, oldPw, newPw) -> {
            setValidRequirement(lengthReq, verifyPasswordLength(newPw));
            setValidRequirement(letterReq, verifyCharacterPresence(newPw));
            setValidRequirement(specialCharReq, verifyCharacterPassword(newPw));
            setValidRequirement(numberReq, verifyNumericalPassword(newPw));
            setValidRequirement(noSpaceReq, noSemiColonSpaceCheck(newPw));
        });
    }

    /**
     * set the label to show a checkmark or cross
     * @param requirement label for the corresponding requirement
     * @param valid true if the requirement has been fulfilled
     */
    private void setValidRequirement(Label requirement, boolean valid) {
        String base = (String)requirement.getUserData();
        requirement.setText((valid ? "\u2713 " : "\u2717 ") + base);
        requirement.setTextFill(valid ? Color.GREEN : Color.RED);
    }

    /**
     * switches between login/signup
     * @param mouseEvent the mouse event
     */
    @FXML
    private void switchMode(MouseEvent mouseEvent) {
        String clicked = ((Labeled) mouseEvent.getSource()).getText();
        if (!clicked.equals(this.mode)) {
            this.mode = clicked;
        }
        // makes the password requirements show up after the first sign-up click
        signUpMode.set("Sign Up".equals(this.mode));
        onLoginClicked();
    }

    /**
     * close the login window
     * @param keyEvent the mouse event
     */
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

    /** button click or Enter from password */
    @FXML
    private void onLoginClicked() {
        validateLogin();
    }

    /**
     * validates the login/signup
     */
    private void validateLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (mode.equals("Login")) {
            if (DatabaseManager.validateLogin(username, password)) {
                loginStage.close();
                wordleController.login(username);
            } else {
                errorField.setText("Invalid username or password");
            }
        } else if (mode.equals("Sign Up")){
            if (!verifyUsernameLength(username)) {
                errorField.setText("Your username must be 3-50 letters long.");
            } else if (!verifyPasswordLength(password) || !verifyCharacterPassword(password) || !verifyNumericalPassword(password)
                    || !noSemiColonSpaceCheck(password) || !verifyCharacterPresence(password)) {
                errorField.setText("Your password does not meet the requirements");
            } else {
                if (DatabaseManager.insertUser(username, password)) {
                    loginStage.close();
                    wordleController.login(username);
                } else {
                    errorField.setText("Account with that username already exists");
                }
            }
        }
    }

    public static boolean verifyPasswordLength(String password) {
        return password.length() >= 8 && password.length() <= 255;
    }
    public static boolean verifyUsernameLength(String username) {
        return username.length() >= 3 && username.length() <= 50;
    }
    private static boolean noSemiColonSpaceCheck(String password) {
        return !password.contains(";") && !password.contains(" ");
    }
    public static boolean verifyCharacterPassword(String password) {
        return password.matches(".*[^a-zA-Z0-9].*");
    }
    public static boolean verifyNumericalPassword(String password) {
        int count = 0;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                count++;
            }
        }
        return count >= 3;
    }
    public static boolean verifyCharacterPresence(String password) {
        int count = 0;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                count++;
            }
        }
        return count >= 2;
    }
}
