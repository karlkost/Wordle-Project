/**
 * DatabaseManager.java
 * @author Michael Wood
 * Created: 3/31/2025
 */
package wordle.database;

import java.sql.*;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://db.michaelrwood.com:3306/wordle";
    private static final String USER = "wordle_user";
    private static final String PASSWORD = "wordle_password";

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Inserts a new user into the database
     * @param username the username of the new user
     * @param password the password of the new user
     * @return true if the user was inserted successfully, false if the username already exists
     */
    public static boolean insertUser(String username, String password) {
        if (getUserId(username) != -1) {
            return false; // username already exists
        } else {
            try (Connection connection = connect()) {
                String query = "INSERT INTO users (username, password) VALUES (?, ?)";
                var preparedStatement = connection.prepareStatement(query);
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, password);
                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                System.out.println("There was an error saving the user to the database: " + e.getMessage());
            }
            return true;
        }
    }

    /**
     * Gets the user ID of the given username
     * @param username the username to get the ID of
     * @return the user ID of the given username, or -1 if it doesn't exist
     */
    private static int getUserId(String username) {
        int id = -1;
        try (Connection connection = connect()) {
            String query = "SELECT user_id FROM users WHERE username = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                id = resultSet.getInt("user_id");
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the user ID: " + e.getMessage());
        }
        return id;
    }

    /**
     * Validates the login credentials of a user
     * @param username the username to validate
     * @param password the password to validate
     * @return true if the credentials are valid, false otherwise
     */
    public static boolean validateLogin(String username, String password) {
        try (Connection connection = connect()) {
            String query = "SELECT password FROM users WHERE username = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, username);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                String storedPassword = resultSet.getString("password");
                return storedPassword.equals(password);
            }
        } catch (SQLException e) {
            System.out.println("There was an error validating the login: " + e.getMessage());
        }
        return false;
    }

}
