package wordle.gui.controller;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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

        // shows the box when sign up is clicked
        requirementsBox.visibleProperty().bind(signUpMode);
        requirementsBox.managedProperty().bind(signUpMode);

        // live–validate on each text change
        passwordField.textProperty().addListener((obs, oldPw, newPw) -> {
            updateRequirements(newPw);
        });
    }

    private void updateRequirements(String password) {
        setValidRequirement(lengthReq, verifyPasswordLength(password));
        setValidRequirement(letterReq, verifyCharacterPresence(password));
        setValidRequirement(specialCharReq, verifyCharacterPassword(password));
        setValidRequirement(numberReq, verifyNumericalPassword(password));
        setValidRequirement(noSpaceReq, noSemiColonSpaceCheck(password));
    }
    /**
     * set the label to show a checkmark or cross
     * @param requirement label for the corresponding requirement
     * @param valid true if the requirement has been fulfilled
     */
    private void setValidRequirement(Label requirement, boolean valid) {
        String base = (String)requirement.getUserData();
        requirement.setText((valid ? "✓ " : "✗ ") + base);
        requirement.setTextFill(valid ? Color.GREEN : Color.RED);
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
    private void validateLogin() {
        signUpMode.set(false);

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (DatabaseManager.validateLogin(username, password)) {
            loginStage.close();
            wordleController.login(username);
        } else {
            errorField.setText("Invalid username or password");
        }
    }

    @FXML
    private void validateSignUp() {
        signUpMode.set(true);

        String username = usernameField.getText();
        String password = passwordField.getText();

        // colors the requirements box if sign up is pressed with nothing in the password field
        if (password.isEmpty()) {
            updateRequirements(password);
        }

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

    private boolean verifyPasswordLength(String password) {
        return password.length() >= 8 && password.length() <= 255;
    }

    private boolean verifyUsernameLength(String username) {
        return username.length() >= 3 && username.length() <= 50;
    }

    private boolean noSemiColonSpaceCheck(String password) {
        return !password.contains(";") && !password.contains(" ");
    }

    private boolean verifyCharacterPassword(String password) {
        return password.matches(".*[^a-zA-Z0-9].*");
    }

    private boolean verifyNumericalPassword(String password) {
        int count = 0;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                count++;
            }
        }
        return count >= 3;
    }

    private boolean verifyCharacterPresence(String password) {
        int count = 0;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                count++;
            }
        }
        return count >= 2;
    }
}
