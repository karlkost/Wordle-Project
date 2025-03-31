package wordle.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://db.michaelrwood.com:3306/wordle";
    private static final String USER = "wordle_user";
    private static final String PASSWORD = "wordle_user";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


}
