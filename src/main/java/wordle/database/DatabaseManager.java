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

    /**
     * Inserts a new word into the database
     * @param word the word to insert
     * @return the word ID of the inserted word
     */
    private static int insertWord(String word) {
        int id = getWordId(word);
        try (Connection connection = connect()) {
            if (id == -1) {
                String insertQuery = "INSERT INTO words (word) VALUES (?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setString(1, word);
                preparedInsertStatement.executeUpdate();

                id = getWordId(word);
            }

            String updateQuery = "UPDATE words SET times_played = times_played + 1 WHERE word_id = ?";
            var preparedUpdateStatement = connection.prepareStatement(updateQuery);
            preparedUpdateStatement.setInt(1, id);
            preparedUpdateStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the word: " + e.getMessage());
        }
        return id;
    }

    /**
     * Gets the word ID of the given word
     * @param word the word to get the ID of
     * @return the word ID of the given word, or -1 if it doesn't exist
     */
    private static int getWordId(String word) {
        int id = -1;
        try (Connection connection = connect()) {
            String query = "SELECT word_id FROM words WHERE word = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, word);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                id = resultSet.getInt("word_id");
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the word ID: " + e.getMessage());
        }
        return id;
    }

}
