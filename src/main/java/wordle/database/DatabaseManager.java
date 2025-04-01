/**
 * DatabaseManager.java
 * @author Michael Wood
 * Created: 3/31/2025
 */
package wordle.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://db.michaelrwood.com:3306/wordle";
    private static final String USER = "wordle_user";
    private static final String PASSWORD = "wordle_password";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void insertUser(String username, String password) {
        // TODO MAKE SURE USER DOESN'T EXIST FIRST
        try (Connection connection = connect()) {
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, username);
                preparedStatement.setString(2, password);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("There was an error saving the user to the database: " + e.getMessage());
        }
    }

}
