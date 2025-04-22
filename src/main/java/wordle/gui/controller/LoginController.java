package wordle.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import wordle.database.DatabaseManager;

/**
 * the login controller class
 */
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

    @SuppressWarnings("exports")
    public void setLoginStage(Stage loginStage) {
        this.loginStage = loginStage;
    }

    /**
     * method for responding to mouse events
     *
     * @param mouseEvent the mouse event
     */
    @FXML
    @SuppressWarnings("unused")
    private void switchMode(MouseEvent mouseEvent) {
        String mode = ((Label) mouseEvent.getSource()).getText();
        if (!mode.equals(this.mode)) {
            this.mode = mode;
            loginButton.setText(mode);
            loginStage.setTitle(mode);
        }
    }

    /**
     * method for entering the password and username
     *
     * @param keyEvent
     */
    @FXML
    @SuppressWarnings("unused")
    private void onEnter(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            if (keyEvent.getSource() == usernameField) {
                passwordField.requestFocus();
            } else if (keyEvent.getSource() == passwordField) {
                validateLogin();
            }
        }
    }

    /**
     * checking if the login details are valid
     */
    @FXML
    @SuppressWarnings("unused")
    private void onLoginClicked() {
        validateLogin();
    }

    /**
     * method for validating the log in
     */
    private void validateLogin() {

        // TODO PASSWORD FIELD IN LOGIN MENU
        // retrieving the password and the username
        String username = usernameField.getText();
        String password = passwordField.getText();

        // checking if the password meets the requirements
        boolean confirmLength = verifyPasswordLength(password);
        boolean confirmCharacter = verifyCharacterPassword(password);
        boolean confirmNumerical = verifyNumericalPassword(password);
        boolean confirmUsername = verifyUsernameLength(username);
        boolean confirmNoSpaceSemiColon = noSemiColonSpaceCheck(password);
        boolean confirmCharacterPresence = verifyCharacterPresence(password);

        if (mode.equals("Login")) {
            if (DatabaseManager.validateLogin(username, password)) {
                loginStage.close();
                wordleController.login(username);
            } else {
                errorField.setText("Invalid username or password");
            }
        } else if (mode.equals("Sign Up")) {

            // checks if there are atleast more than 2 characters
            if(!confirmCharacterPresence) {
                errorField.setText("Password needs to atleast 2 characters");
                return;
            }

            // checks if the password is the correct length
            if (!confirmLength) {
                errorField.setText("Password has to be 8 to 255 characters");
                return;
            }

            // checks if the password has the right characters
            if (!confirmCharacter) {
                errorField.setText("Password needs to have special characters");
                return;
            }

            // checks if password has the right number of numbers
            if (!confirmNumerical) {
                errorField.setText("Password needs to have 1 to 3 numbers");
                return;
            }

            // checks if username has the right amount of characters
            if (!confirmUsername) {
                errorField.setText("Username needs to have 1 to 255 characters");
                return;
            }

            // checks if password has no semicolon or spaces
            if (!confirmNoSpaceSemiColon) {
                errorField.setText("Password can't have any ; or spaces");
                return;
            }

            if (DatabaseManager.insertUser(username, password)) {
                loginStage.close();
                wordleController.login(username);
            } else {
                errorField.setText("Account with that username already exists");
            }
        }
    }

    /**
     * method for checking length of password
     *
     * @param password the user's password
     * @return a boolean value
     */
    public static boolean verifyPasswordLength(String password) {

        // checking if password is between 8 to 255 characters
        boolean isValid = false;
        if (password.length() >= 8 && password.length() <= 255) {
            isValid = true;
        }

        // return the boolean decision
        return isValid;
    }


    /**
     * method for checking if the username is correct
     *
     * @param username the user's username
     * @return a boolean value
     */
    public static boolean verifyUsernameLength(String username) {

        // checking if username is upto 255 characters
        boolean isValid = false;
        if (username.length() >= 3 && username.length() <= 50) {
            isValid = true;
        }

        // reutrning the boolean decision
        return isValid;

    }


    /**
     * method for checking for any ; and any spaces
     *
     * @param password the password entered by the user
     * @return the boolean decision
     */
    private static boolean noSemiColonSpaceCheck(String password) {

        // checking if password had no ; or space
        boolean isValid = false;
        if (!password.contains(";") && !password.contains(" ")) {
            isValid = true;
        }

        // return the boolean decision
        return isValid;
    }

    /**
     * method for checking special characters in a password
     *
     * @param password the user's password
     * @return a boolean value
     */
    public static boolean verifyCharacterPassword(String password) {

        // checking if password contains any special characters
        boolean isValid = false;
        if (password.matches(".*[^a-zA-Z0-9].*")) {
            isValid = true;
        }

        // return the boolean decision
        return isValid;

    }

    /**
     * method for verifying if the numerical requirements are met
     *
     * @param password the password from the user
     * @return a boolean value
     */
    public static boolean verifyNumericalPassword(String password) {

        // checking number of numerical characters
        boolean isValid = false;
        int numCount = 0;

        // using a for loop to count for number of numerical characters
        for (int i = 0; i < password.length(); i++) {
            if (Character.isDigit(password.charAt(i))) {
                numCount++;
            }
        }

        // checking if number of numerical characters is between 1 to 3
        if (numCount >= 3) {
            isValid = true;
        }

        // return the boolean decision
        return isValid;
    }


    /**
     * method for verifying if there are two or more characters in 
     * 
     * @param password the password being entered
     * @return the boolean decision
     */
    public static boolean verifyCharacterPresence(String password) {

        boolean isValid = false;
        int numCount = 0;

        for(int i =0; i < password.length(); i++) {
            if(Character.isLetter(password.charAt(i))) {
                numCount++;
            }
        }

        if(numCount >= 2) {
            isValid = true;
        }

        // return the boolean
        return isValid;

    }

}
