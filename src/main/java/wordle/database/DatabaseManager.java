/**
 * DatabaseManager.java
 *
 * @author Michael Wood
 * Created: 3/31/2025
 */
package wordle.database;

import wordle.database.records.*;
import wordle.game.mode.GameMode;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * DatabaseManager is a utility class for managing database connections and operations.
 * It provides methods to connect to the database, save user statistics, and manage user accounts.
 */
public class DatabaseManager {

    private static final String URL = "jdbc:mysql://db.michaelrwood.com:3306/wordle";
    private static final String USER = "wordle_user";
    private static final String PASSWORD = "wordle_password";

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(5);
    // Todo possible error with 2 threads saving 2 stats at same time same primary key

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Closes the database connection and shuts down the executor service.
     */
    public static void shutdown() {
        EXECUTOR.shutdown(); // Stop accepting new tasks
        try {
            if (!EXECUTOR.awaitTermination(60, TimeUnit.SECONDS)) {
                EXECUTOR.shutdownNow(); // Force shutdown if tasks are taking too long
            }
        } catch (InterruptedException e) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt(); // Preserve interruption status
        }
    }

    public static void main(String[] args) {
        // Test the database connection
        try (Connection connection = connect()) {
            System.out.println("Connected to the database!");
        } catch (SQLException e) {
            System.out.println("Failed to connect to the database: " + e.getMessage());
        }
    }

    /**
     * Saves the game statistics to the database
     *
     * @param username the username of the user
     * @param word     the word that was guessed
     * @param guesses  the guesses made by the user
     * @param gameModes the game modes played
     * @param keyEvents the key events that occurred during the game
     */
    public static void saveStats(String username, String word, String[] guesses, List<GameMode> gameModes, List<Object[]> keyEvents, long elapsedTime) {
        EXECUTOR.submit(() -> { // todo could update to async in between saves
            try (Connection connection = connect()) {
                int userId = getUserId(connection, username);

                if (userId == -1) {
                    userId = 1; // User ID for guest
                }

                int guessesMade = 0;
                for (String guess : guesses) {
                    if (guess != null && !guess.isEmpty()) {
                        guessesMade++;
                    }
                }
                updateUserStats(connection, userId, guessesMade, guesses[guessesMade - 1].equals(word));

                int wordId = insertWord(connection, word);

                insertUserWord(connection, userId, wordId);

                int gameId = insertGame(connection, userId, wordId, word, guesses, gameModes);

                for (int guessPosition = 0; guessPosition < guessesMade; guessPosition++) {
                    String guess = guesses[guessPosition];
                    insertGuess(connection, gameId, userId, wordId, guess, guessPosition + 1);
                }

                for (int guessPosition = 0; guessPosition < guessesMade; guessPosition++) {
                    for (char letter : guesses[guessPosition].toCharArray()) {
                        int letterId = insertLetter(connection, String.valueOf(letter));
                        insertUserLetter(connection, userId, letterId);
                        insertWordLetter(connection, wordId, letterId);
                    }
                }

                saveKeyEvents(connection, gameId, keyEvents);

                if (elapsedTime > 0) {
                    saveElapsedTime(connection, gameId, elapsedTime);
                }
            } catch (SQLException e) {
                System.out.println("Failed to connect to the database: " + e.getMessage());
            }
        });
    }

    /**
     * Inserts a new user into the database
     *
     * @param username the username of the new user
     * @param password the password of the new user
     * @return true if the user was inserted successfully, false if the username already exists
     */
    public static boolean insertUser(String username, String password) {
        try (Connection connection = connect()) {
            if (getUserId(connection, username) != -1) {
                return false; // username already exists
            }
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

    /**
     * Gets the user ID of the given username
     *
     * @param connection the database connection
     * @param username   the username to get the ID of
     * @return the user ID of the given username, or -1 if it doesn't exist
     */
    private static int getUserId(Connection connection, String username) {
        int id = -1;
        try {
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
     * Updates the user statistics in the database
     *
     * @param connection   the database connection
     * @param userId       the ID of the user
     * @param totalGuesses the total number of guesses made by the user
     * @param gameWon      whether the game was won or not
     */
    private static void updateUserStats(Connection connection, int userId, int totalGuesses, boolean gameWon) {
        try {
            int[] streakStats = getUserStreakStats(connection, userId);
            int currentStreak = streakStats[0];
            int bestStreak = streakStats[1];

            String query = "UPDATE users SET total_games_played = total_games_played + 1, total_guesses_made = total_guesses_made + ?, total_wins = total_wins + ?, current_streak = ?, best_streak = ? WHERE user_id = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, totalGuesses);
            preparedStatement.setInt(2, gameWon ? 1 : 0);
            preparedStatement.setInt(3, gameWon ? currentStreak + 1 : 0);
            preparedStatement.setInt(4, gameWon ? Math.max(currentStreak + 1, bestStreak) : bestStreak);
            preparedStatement.setInt(5, userId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error updating the user stats: " + e.getMessage());
        }
    }

    /**
     * Gets the user streak statistics from the database
     *
     * @param connection the database connection
     * @param userId     the ID of the user
     * @return an array containing the current streak and best streak
     */
    private static int[] getUserStreakStats(Connection connection, int userId) {
        int[] streakStats = new int[2];
        try {
            String query = "SELECT current_streak, best_streak FROM users WHERE user_id = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, userId);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                streakStats[0] = resultSet.getInt("current_streak");
                streakStats[1] = resultSet.getInt("best_streak");
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the user streak stats: " + e.getMessage());
        }
        return streakStats;
    }

    /**
     * Validates the login credentials of a user
     *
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
     * Checks if the user is an admin
     *
     * @param username the username to check
     * @return true if the user is an admin, false otherwise
     */
    public static boolean isAdmin(String username) {
        try (Connection connection = connect()) {
            String query = "SELECT account_type FROM users WHERE username = ?";
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setString(1, username);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String accountType = rs.getString("account_type");
                        return "admin".equalsIgnoreCase(accountType);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving admin status: " + e.getMessage());
        }
        return false;
    }

    /**
     * Inserts a new word into the database
     *
     * @param connection the database connection
     * @param word       the word to insert
     * @return the word ID of the inserted word
     */
    private static int insertWord(Connection connection, String word) {
        int id = getWordId(connection, word);
        try {
            if (id == -1) {
                String insertQuery = "INSERT INTO words (word) VALUES (?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setString(1, word);
                preparedInsertStatement.executeUpdate();

                id = getWordId(connection, word);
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
     *
     * @param connection the database connection
     * @param word       the word to get the ID of
     * @return the word ID of the given word, or -1 if it doesn't exist
     */
    private static int getWordId(Connection connection, String word) {
        int id = -1;
        try {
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

    /**
     * Inserts a new user-word pair into the database
     *
     * @param connection the database connection
     * @param userId     the ID of the user
     * @param wordId     the ID of the word
     */
    private static void insertUserWord(Connection connection, int userId, int wordId) {
        try {
            String selectQuery = "SELECT * FROM user_words WHERE user_id = ? AND word_id = ?";
            var preparedSelectStatement = connection.prepareStatement(selectQuery);
            preparedSelectStatement.setInt(1, userId);
            preparedSelectStatement.setInt(2, wordId);
            var resultSet = preparedSelectStatement.executeQuery();

            if (!resultSet.next()) { // Make sure the user-word pair doesn't already exist
                String insertQuery = "INSERT INTO user_words (user_id, word_id) VALUES (?, ?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setInt(1, userId);
                preparedInsertStatement.setInt(2, wordId);
                preparedInsertStatement.executeUpdate();
            }

            String updateQuery = "UPDATE user_words SET times_played = times_played + 1 WHERE user_id = ? AND word_id = ?";
            var preparedUpdateStatement = connection.prepareStatement(updateQuery);
            preparedUpdateStatement.setInt(1, userId);
            preparedUpdateStatement.setInt(2, wordId);
            preparedUpdateStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the user word: " + e.getMessage());
        }
    }

    /**
     * Inserts a new game into the database
     *
     * @param connection the database connection
     * @param userId     the ID of the user
     * @param wordId     the ID of the word
     * @param word       the word to guess
     * @param guesses    the guesses made by the user
     * @param gameModes  the game modes played
     * @return the game ID of the inserted game
     */
    private static int insertGame(Connection connection, int userId, int wordId, String word, String[] guesses, List<GameMode> gameModes) {
        int gameId = -1;
        try {
            String insertQuery = "INSERT INTO games (user_id, word_id, game_mode, word_length, max_guesses, guesses_made, game_won) VALUES (?, ?, ?, ?, ?, ?, ?)";
            var preparedStatement = connection.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, userId);
            preparedStatement.setInt(2, wordId);
            StringBuilder gameModesString = new StringBuilder();
            for (int i = 0; i < gameModes.size(); i++) {
                gameModesString.append(gameModes.get(i).toString());
                if (i != gameModes.size() - 1) {
                    gameModesString.append(", ");
                }
            }
            preparedStatement.setString(3, gameModesString.toString());
            preparedStatement.setInt(4, guesses[0].length());
            preparedStatement.setInt(5, guesses.length);

            int guessesMade = 0;
            for (String guess : guesses) {
                if (guess != null && !guess.isEmpty()) {
                    guessesMade++;
                }
            }
            preparedStatement.setInt(6, guessesMade);
            preparedStatement.setBoolean(7, guesses[guessesMade - 1].equals(word));
            preparedStatement.executeUpdate();

            var resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                gameId = resultSet.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("There was an error inserting the game: " + e.getMessage());
        }
        return gameId;
    }

    /**
     * Inserts a new guess into the database
     *
     * @param connection    the database connection
     * @param gameId        the ID of the game
     * @param userId        the ID of the user
     * @param wordId        the ID of the word
     * @param guess         the guess made by the user
     * @param guessPosition the position of the guess in the game
     */
    private static void insertGuess(Connection connection, int gameId, int userId, int wordId, String guess, int guessPosition) {
        try { // TODO FIX TIMESTAMP TO BE WHEN GUESS WAS MADE
            String insertQuery = "INSERT INTO guesses (game_id, user_id, word_id, guess, guess_position) VALUES (?, ?, ?, ?, ?)";
            var preparedStatement = connection.prepareStatement(insertQuery);
            preparedStatement.setInt(1, gameId);
            preparedStatement.setInt(2, userId);
            preparedStatement.setInt(3, wordId);
            preparedStatement.setString(4, guess);
            preparedStatement.setInt(5, guessPosition);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the guess: " + e.getMessage());
        }
    }

    /**
     * Inserts a new letter into the database
     *
     * @param connection the database connection
     * @param letter     the letter to insert
     * @return the letter ID of the inserted letter
     */
    private static int insertLetter(Connection connection, String letter) {
        int id = getLetterId(connection, letter);
        try {
            if (id == -1) {
                String insertQuery = "INSERT INTO letters (letter) VALUES (?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setString(1, letter);
                preparedInsertStatement.executeUpdate();

                id = getLetterId(connection, letter);
            }

            String updateQuery = "UPDATE letters SET times_used = times_used + 1 WHERE letter_id = ?";
            var preparedUpdateStatement = connection.prepareStatement(updateQuery);
            preparedUpdateStatement.setInt(1, id);
            preparedUpdateStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the letter: " + e.getMessage());
        }
        return id;
    }

    /**
     * Gets the letter ID of the given letter
     *
     * @param connection the database connection
     * @param letter     the letter to get the ID of
     * @return the letter ID of the given letter, or -1 if it doesn't exist
     */
    private static int getLetterId(Connection connection, String letter) {
        int id = -1;
        try {
            String query = "SELECT letter_id FROM letters WHERE letter = ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, letter);
            var resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                id = resultSet.getInt("letter_id");
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the letter ID: " + e.getMessage());
        }
        return id;
    }

    /**
     * Inserts a new user-letter pair into the database
     *
     * @param connection the database connection
     * @param userId     the ID of the user
     * @param letterId   the ID of the letter
     */
    private static void insertUserLetter(Connection connection, int userId, int letterId) {
        try {
            String selectQuery = "SELECT * FROM user_letters WHERE user_id = ? AND letter_id = ?";
            var preparedSelectStatement = connection.prepareStatement(selectQuery);
            preparedSelectStatement.setInt(1, userId);
            preparedSelectStatement.setInt(2, letterId);
            var resultSet = preparedSelectStatement.executeQuery();

            if (!resultSet.next()) { // Make sure the user-letter pair doesn't already exist
                String insertQuery = "INSERT INTO user_letters (user_id, letter_id) VALUES (?, ?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setInt(1, userId);
                preparedInsertStatement.setInt(2, letterId);
                preparedInsertStatement.executeUpdate();
            }

            String updateQuery = "UPDATE user_letters SET times_used = times_used + 1 WHERE user_id = ? AND letter_id = ?";
            var preparedUpdateStatement = connection.prepareStatement(updateQuery);
            preparedUpdateStatement.setInt(1, userId);
            preparedUpdateStatement.setInt(2, letterId);
            preparedUpdateStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the user letter: " + e.getMessage());
        }
    }

    /**
     * Inserts a new word-letter pair into the database
     *
     * @param connection the database connection
     * @param wordId     the ID of the word
     * @param letterId   the ID of the letter
     */
    private static void insertWordLetter(Connection connection, int wordId, int letterId) {
        try {
            String selectQuery = "SELECT * FROM word_letters WHERE word_id = ? AND letter_id = ?";
            var preparedSelectStatement = connection.prepareStatement(selectQuery);
            preparedSelectStatement.setInt(1, wordId);
            preparedSelectStatement.setInt(2, letterId);
            var resultSet = preparedSelectStatement.executeQuery();

            if (!resultSet.next()) { // Make sure the word-letter pair doesn't already exist
                String insertQuery = "INSERT INTO word_letters (word_id, letter_id) VALUES (?, ?)";
                var preparedInsertStatement = connection.prepareStatement(insertQuery);
                preparedInsertStatement.setInt(1, wordId);
                preparedInsertStatement.setInt(2, letterId);
                preparedInsertStatement.executeUpdate();
            }

            String updateQuery = "UPDATE word_letters SET times_used = times_used + 1 WHERE word_id = ? AND letter_id = ?";
            var preparedUpdateStatement = connection.prepareStatement(updateQuery);
            preparedUpdateStatement.setInt(1, wordId);
            preparedUpdateStatement.setInt(2, letterId);
            preparedUpdateStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("There was an error inserting the word letter: " + e.getMessage());
        }
    }

    /**
     * Retrieves the admin statistics from the database
     *
     * @param limit the limit for the number of results to retrieve
     * @return an AdminStats object containing the statistics
     */
    public static AdminStats getAdminStats(int limit) {
        AdminStats adminStats = null;

        try (Connection connection = connect()) {
            CompletableFuture<List<WordStat>> wordsFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonWords(connection, limit), EXECUTOR);
            CompletableFuture<List<LetterStat>> lettersFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonLetters(connection, limit), EXECUTOR);
            CompletableFuture<List<GuessStat>> guessesFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonGuesses(connection, limit), EXECUTOR);
            CompletableFuture<List<GameStat>> gamesFuture =
                    CompletableFuture.supplyAsync(() -> getRecentGames(connection, limit), EXECUTOR);
            CompletableFuture<List<UserStat>> usersFuture =
                    CompletableFuture.supplyAsync(() -> getTopUsers(connection, limit), EXECUTOR);


            // Wait for all tasks to complete
            CompletableFuture.allOf(wordsFuture, lettersFuture, guessesFuture, gamesFuture, usersFuture).join();

            adminStats = new AdminStats(
                    wordsFuture.get(),
                    lettersFuture.get(),
                    guessesFuture.get(),
                    gamesFuture.get(),
                    usersFuture.get()
            );

        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error retrieving admin stats: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error connecting to the database: " + e.getMessage());
        }

        return adminStats;
    }

    /**
     * Retrieves the most common words from the database
     *
     * @param connection the database connection
     * @param limit      the limit for the number of results to retrieve
     * @return a list of WordStat objects containing the most common words
     */
    private static List<WordStat> getMostCommonWords(Connection connection, int limit) {
        List<WordStat> words = new ArrayList<>();
        try {
            String query = "SELECT word, times_played FROM words ORDER BY times_played DESC LIMIT ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, limit);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                words.add(new WordStat(resultSet.getString("word"), resultSet.getInt("times_played")));
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the most common words: " + e.getMessage());
        }
        return words;
    }

    /**
     * Retrieves the most common letters from the database
     *
     * @param connection the database connection
     * @param limit      the limit for the number of results to retrieve
     * @return a list of LetterStat objects containing the most common letters
     */
    private static List<LetterStat> getMostCommonLetters(Connection connection, int limit) {
        List<LetterStat> letters = new ArrayList<>();
        try {
            String query = "SELECT letter, times_used FROM letters ORDER BY times_used DESC LIMIT ?";
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, limit);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                letters.add(new LetterStat(resultSet.getString("letter"), resultSet.getInt("times_used")));
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the most common letters: " + e.getMessage());
        }
        return letters;
    }

    /**
     * Retrieves the most common guesses from the database
     *
     * @param connection the database connection
     * @param limit      the limit for the number of results to retrieve
     * @return a list of GuessStat objects containing the most common guesses
     */
    private static List<GuessStat> getMostCommonGuesses(Connection connection, int limit) {
        List<GuessStat> guessStats = new ArrayList<>();
        String query = "SELECT guess, COUNT(*) AS timesUsed, AVG(guess_position) AS avgPosition " +
                "FROM guesses GROUP BY guess ORDER BY timesUsed DESC LIMIT ?";
        try {
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, limit);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String guess = resultSet.getString("guess");
                int timesUsed = resultSet.getInt("timesUsed");
                double avgPosition = resultSet.getDouble("avgPosition");
                guessStats.add(new GuessStat(guess, timesUsed, avgPosition));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving most common guesses: " + e.getMessage());
        }
        return guessStats;
    }

    /**
     * Retrieves the top users from the database
     *
     * @param connection the database connection
     * @param limit      the limit for the number of results to retrieve
     * @return a list of UserStat objects containing the top users
     */
    private static List<UserStat> getTopUsers(Connection connection, int limit) {
        List<UserStat> topUsers = new ArrayList<>();
        String query = "SELECT username, total_games_played, total_guesses_made, total_wins " +
                "FROM users " +
                "ORDER BY total_games_played DESC, total_wins DESC LIMIT ?";
        try {
            var preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, limit);
            var resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String username = resultSet.getString("username");
                int totalGames = resultSet.getInt("total_games_played");
                int totalGuesses = resultSet.getInt("total_guesses_made");
                int totalWins = resultSet.getInt("total_wins");
                topUsers.add(new UserStat(username, totalGames, totalGuesses, totalWins));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving top users: " + e.getMessage());
        }
        return topUsers;
    }

    /**
     * Retrieves the recent games from the database
     *
     * @param connection the database connection
     * @param limit      the limit for the number of results to retrieve
     * @return a list of GameStat objects containing the recent games
     */
    private static List<GameStat> getRecentGames(Connection connection, int limit) {
        List<GameStat> games = new ArrayList<>();
        String sql = "SELECT g.game_id, u.username, w.word, g.game_mode, g.word_length, g.max_guesses, g.guesses_made, g.game_won, g.elapsed_time, g.game_date " +
                "FROM games g " +
                "JOIN users u ON g.user_id = u.user_id " +
                "JOIN words w ON g.word_id = w.word_id " +
                "ORDER BY g.game_id DESC LIMIT ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int gameId = rs.getInt("game_id");
                String username = rs.getString("username");
                String word = rs.getString("word");
                String gameMode = rs.getString("game_mode");
                int wordLength = rs.getInt("word_length");
                int maxGuesses = rs.getInt("max_guesses");
                int guessesMade = rs.getInt("guesses_made");
                boolean gameWon = rs.getBoolean("game_won");
                double elapsedTime = rs.getDouble("elapsed_time");
                Timestamp gameDate = rs.getTimestamp("game_date");

                List<GameGuessStat> guesses = getGuessesForGame(connection, gameId);

                games.add(new GameStat(gameId, username, word, gameMode, wordLength, maxGuesses, guessesMade, gameWon, elapsedTime, gameDate, guesses));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving recent games: " + e.getMessage());
        }
        return games;
    }

    /**
     * Retrieves the guesses for a specific game from the database
     *
     * @param connection the database connection
     * @param gameId     the ID of the game
     * @return a list of GameGuessStat objects containing the guesses for the game
     */
    private static List<GameGuessStat> getGuessesForGame(Connection connection, int gameId) {
        List<GameGuessStat> guesses = new ArrayList<>();
        String sql = "SELECT guess, guess_position, timestamp FROM guesses WHERE game_id = ? ORDER BY guess_position ASC";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, gameId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String guess = rs.getString("guess");
                int guessPosition = rs.getInt("guess_position");
                Timestamp timestamp = rs.getTimestamp("timestamp");
                guesses.add(new GameGuessStat(guess, guessPosition, timestamp));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving guesses for game " + gameId + ": " + e.getMessage());
        }
        return guesses;
    }

    /**
     * Fills the words table with the given words
     *
     * @param tableName the name of the table to fill
     * @param words     the list of words to insert
     */
    public static void insertAdminWords(String tableName, List<String> words) {
        try (Connection connection = connect()) {
            String query = "INSERT INTO " + tableName + " (word, word_length) VALUES (?, ?) " +
                    "ON DUPLICATE KEY UPDATE word = word";
            PreparedStatement stmt = connection.prepareStatement(query);
            for (String word : words) {
                stmt.setString(1, word);
                stmt.setInt(2, word.length());
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            System.out.println("Error updating allowed words: " + e.getMessage());
        }
    }

    /**
     * Retrieves the admin words from the database
     *
     * @param wordLength the length of the words to retrieve
     * @return an array of lists containing the additional and excluded words
     */
     public static List<String>[] getAdminWords(int wordLength) {
        List<String>[] words = new List[2];
        try (Connection connection = connect()) {
            words[0] = getWordsTable(connection, "additional_words", wordLength);
            words[1] = getWordsTable(connection, "excluded_words", wordLength);
        } catch (SQLException e) {
            System.out.println("Error retrieving admin words: " + e.getMessage());
        }
        return words;
    }

    /**
     * Retrieves the admin words from the database without filtering by word length
     *
     * @return an array of lists containing the additional and excluded words
     */
    public static List<String>[] getAdminWords() {
        List<String>[] words = new List[2];
        try (Connection connection = connect()) {
            List<String> additionalWords = new ArrayList<>();

            String query = "SELECT word FROM additional_words";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                additionalWords.add(rs.getString("word"));
            }
            words[0] = additionalWords;

            List<String> excludedWords = new ArrayList<>();

            query = "SELECT word FROM excluded_words";
            stmt = connection.prepareStatement(query);
            rs = stmt.executeQuery();
            while (rs.next()) {
                excludedWords.add(rs.getString("word"));
            }
            words[1] = excludedWords;
        } catch (SQLException e) {
            System.out.println("Error retrieving admin words: " + e.getMessage());
        }
        return words;
    }

    /**
     * Retrieves words from the specified table with the given word length
     *
     * @param tableName  the name of the table to retrieve words from
     * @param wordLength the length of the words to retrieve
     * @return a list of words from the specified table with the given word length
     */
    private static List<String> getWordsTable(Connection connection, String tableName, int wordLength) {
        List<String> words = new ArrayList<>();
        try {
            String query = "SELECT word FROM " + tableName + " WHERE word_length = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, wordLength);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                words.add(rs.getString("word"));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving words from table: " + e.getMessage());
        }
        return words;
    }

    /**
     * Deletes the specified words from the given table
     *
     * @param tableName the name of the table to delete words from
     * @param words     the list of words to delete
     */
    public static void deleteAdminWords(String tableName, List<String> words) {
        try (Connection connection = connect()) {
            String query = "DELETE FROM " + tableName + " WHERE word = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            for (String word : words) {
                stmt.setString(1, word);
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            System.out.println("Error deleting admin words: " + e.getMessage());
        }
    }

    /**
     * Deletes all words from the specified table
     *
     * @param tableName the name of the table to delete words from
     */
    public static void deleteAdminWords(String tableName) {
        try (Connection connection = connect()) {
            String query = "DELETE FROM " + tableName;
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error deleting admin words: " + e.getMessage());
        }
    }

    /**
     * Retrieves user statistics from the database
     *
     * @param username the username for which the statistics are retrieved
     * @param limit    the maximum number of results to retrieve
     * @return a UserStats object containing the user's statistics
     */
    public static UserStats getUserStats(String username, int limit) {
        UserStats userStats = null;

        try (Connection connection = connect()) {
            CompletableFuture<List<WordStat>> wordsFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonWords(connection, username, limit), EXECUTOR);
            CompletableFuture<List<LetterStat>> lettersFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonLetters(connection, username, limit), EXECUTOR);
            CompletableFuture<List<GuessStat>> guessesFuture =
                    CompletableFuture.supplyAsync(() -> getMostCommonGuesses(connection, username, limit), EXECUTOR);
            CompletableFuture<List<GameStat>> gamesFuture =
                    CompletableFuture.supplyAsync(() -> getRecentGames(connection, username, limit), EXECUTOR);

            // Wait for all tasks to complete
            CompletableFuture.allOf(wordsFuture, lettersFuture, guessesFuture, gamesFuture).join();

            userStats = new UserStats(
                    wordsFuture.get(),
                    lettersFuture.get(),
                    guessesFuture.get(),
                    gamesFuture.get()
            );

        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error retrieving admin stats: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error connecting to the database: " + e.getMessage());
        }

        return userStats;
    }

    /**
     * Retrieves the most common words for a given username.
     *
     * @param connection an active database connection
     * @param username   the username for which the statistics are retrieved
     * @param limit      the maximum number of WordStat objects to return
     * @return a list of WordStat objects containing the common words and their counts
     */
    private static List<WordStat> getMostCommonWords(Connection connection, String username, int limit) {
        List<WordStat> words = new ArrayList<>();
        String query = "SELECT w.word, uw.times_played " +
                "FROM words w " +
                "JOIN user_words uw ON w.word_id = uw.word_id " +
                "JOIN users u ON uw.user_id = u.user_id " +
                "WHERE u.username = ? " +
                "ORDER BY uw.times_played DESC " +
                "LIMIT ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, limit);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String word = resultSet.getString("word");
                int timesPlayed = resultSet.getInt("times_played");
                words.add(new WordStat(word, timesPlayed));
            }
        } catch (SQLException e) {
            System.out.println("There was an error getting the most common words for user: " + e.getMessage());
        }
        return words;
    }

    /**
     * Retrieves the most common letters for a given username.
     *
     * @param connection an active database connection
     * @param username   the username for which the statistics are retrieved
     * @param limit      the maximum number of LetterStat objects to return
     * @return a list of LetterStat objects containing the common letters and their counts
     */
    private static List<LetterStat> getMostCommonLetters(Connection connection, String username, int limit) {
        List<LetterStat> letters = new ArrayList<>();
        String query = "SELECT l.letter, ul.times_used " +
                "FROM letters l " +
                "JOIN user_letters ul ON l.letter_id = ul.letter_id " +
                "JOIN users u ON ul.user_id = u.user_id " +
                "WHERE u.username = ? " +
                "ORDER BY ul.times_used DESC " +
                "LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                letters.add(new LetterStat(rs.getString("letter"), rs.getInt("times_used")));
            }
        } catch (SQLException e) {
            System.out.println("Error getting most common letters for user: " + e.getMessage());
        }
        return letters;
    }

    /**
     * Retrieves the most common guesses for a given username.
     *
     * @param connection an active database connection
     * @param username   the username for which the statistics are retrieved
     * @param limit      the maximum number of GuessStat objects to return
     * @return a list of GuessStat objects containing the common guesses and their counts
     */
    private static List<GuessStat> getMostCommonGuesses(Connection connection, String username, int limit) {
        List<GuessStat> guessStats = new ArrayList<>();
        String query = "SELECT g.guess, COUNT(*) AS timesUsed, AVG(g.guess_position) AS avgPosition " +
                "FROM guesses g " +
                "JOIN users u ON g.user_id = u.user_id " +
                "WHERE u.username = ? " +
                "GROUP BY g.guess " +
                "ORDER BY timesUsed DESC " +
                "LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                guessStats.add(new GuessStat(rs.getString("guess"), rs.getInt("timesUsed"), rs.getDouble("avgPosition")));
            }
        } catch (SQLException e) {
            System.out.println("Error getting most common guesses for user: " + e.getMessage());
        }
        return guessStats;
    }

    /**
     * Retrieves the recent games for a given username.
     *
     * @param connection an active database connection
     * @param username   the username for which the statistics are retrieved
     * @param limit      the maximum number of GameStat objects to return
     * @return a list of GameStat objects containing the recent games
     */
    private static List<GameStat> getRecentGames(Connection connection, String username, int limit) {
        List<GameStat> games = new ArrayList<>();
        String query = "SELECT g.game_id, u.username, w.word, g.game_mode, g.word_length, g.max_guesses, g.guesses_made, g.game_won, g.elapsed_time, g.game_date " +
                "FROM games g " +
                "JOIN users u ON g.user_id = u.user_id " +
                "JOIN words w ON g.word_id = w.word_id " +
                "WHERE u.username = ? " +
                "ORDER BY g.game_id DESC " +
                "LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int gameId = rs.getInt("game_id");
                String gameUsername = rs.getString("username");
                String word = rs.getString("word");
                String gameMode = rs.getString("game_mode");
                int wordLength = rs.getInt("word_length");
                int maxGuesses = rs.getInt("max_guesses");
                int guessesMade = rs.getInt("guesses_made");
                boolean gameWon = rs.getBoolean("game_won");
                double elapsedTime = rs.getDouble("elapsed_time");
                Timestamp gameDate = rs.getTimestamp("game_date");
                List<GameGuessStat> guesses = getGuessesForGame(connection, gameId);
                games.add(new GameStat(gameId, gameUsername, word, gameMode, wordLength, maxGuesses, guessesMade, gameWon, elapsedTime, gameDate, guesses));
            }
        } catch (SQLException e) {
            System.out.println("Error getting recent games for user: " + e.getMessage());
        }
        return games;
    }

    /**
     * Retrieves basic user statistics from the database
     *
     * @param username the username for which the statistics are retrieved
     * @return a BasicUserStats object containing the user's basic statistics
     */
    public static BasicUserStats getBasicUserStats(String username) {
        int totalGuesses = 0;
        int totalGames = 0;
        int gamesWon = 0;
        int currentStreak = 0;
        int bestStreak = 0;

        try (Connection connection = connect()) {
            // Query to count total guesses
            String guessesQuery = "SELECT COUNT(*) AS total_guesses " +
                    "FROM guesses g " +
                    "JOIN users u ON g.user_id = u.user_id " +
                    "WHERE u.username = ?";
            try (PreparedStatement ps = connection.prepareStatement(guessesQuery)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalGuesses = rs.getInt("total_guesses");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving total guesses: " + e.getMessage());
            }

            // Query to count total games played
            String gamesQuery = "SELECT COUNT(*) AS total_games " +
                    "FROM games g " +
                    "JOIN users u ON g.user_id = u.user_id " +
                    "WHERE u.username = ?";
            try (PreparedStatement ps = connection.prepareStatement(gamesQuery)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalGames = rs.getInt("total_games");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving total games: " + e.getMessage());
            }

            // Query to count games won
            String winsQuery = "SELECT COUNT(*) AS games_won " +
                    "FROM games g " +
                    "JOIN users u ON g.user_id = u.user_id " +
                    "WHERE u.username = ? AND g.game_won = TRUE";
            try (PreparedStatement ps = connection.prepareStatement(winsQuery)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gamesWon = rs.getInt("games_won");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving games won: " + e.getMessage());
            }

            String streakQuery = "SELECT current_streak, best_streak FROM users where username = ?";
            try (PreparedStatement ps = connection.prepareStatement(streakQuery)) {
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    currentStreak = rs.getInt("current_streak");
                    bestStreak = rs.getInt("best_streak");
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving streaks: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Could not connect to the server to retrieve user stats: " + e.getMessage());
        }

        double averageGuesses = totalGames > 0 ? (double) totalGuesses / totalGames : 0;
        double percentGamesWon = totalGames > 0 ? ((double) gamesWon / totalGames) * 100 : 0;

        return new BasicUserStats(totalGuesses, averageGuesses, totalGames, percentGamesWon, currentStreak, bestStreak);
    }

    /**
     * Saves key events to the database
     *
     * @param connection the database connection
     * @param gameId     the ID of the game
     * @param keyEvents  the list of key events to save
     */
    private static void saveKeyEvents(Connection connection, int gameId, List<Object[]> keyEvents) {
        String insertKeylogSQL = "INSERT INTO keylog (input_key, timestamp) VALUES (?, ?)";
        String insertGameKeylogSQL = "INSERT INTO game_keylog (game_id, key_id) VALUES (?, ?)";

        try (PreparedStatement keylogStmt = connection.prepareStatement(insertKeylogSQL, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement gameKeylogStmt = connection.prepareStatement(insertGameKeylogSQL)) {

            for (Object[] entry : keyEvents) {
                // Insert the key event into keylog table
                keylogStmt.setString(1, (String) entry[0]);
                keylogStmt.setTimestamp(2, (Timestamp) entry[1]);
                keylogStmt.executeUpdate();

                ResultSet generatedKeys = keylogStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int keyId = generatedKeys.getInt(1);
                    // Insert the association in game_keylog table
                    gameKeylogStmt.setInt(1, gameId);
                    gameKeylogStmt.setInt(2, keyId);
                    gameKeylogStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving key events: " + e.getMessage());
        }
    }

    /**
     * Retrieves key logs for a specific game from the database
     *
     * @param gameId the ID of the game
     * @return a list of KeyLog objects containing the key logs for the game
     */
    public static List<KeyLog> getKeyLogs(int gameId) {
        List<KeyLog> keyLogs = new ArrayList<>();
        try (Connection connection = connect()) {
            String query = "SELECT k.input_key, k.timestamp " +
                    "FROM keylog k " +
                    "JOIN game_keylog gk ON k.key_id = gk.key_id " +
                    "WHERE gk.game_id = ? " +
                    "ORDER BY k.timestamp";

            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String inputKey = rs.getString("input_key");
                Timestamp timestamp = rs.getTimestamp("timestamp");
                keyLogs.add(new KeyLog(inputKey, timestamp));
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving key logs: " + e.getMessage());
        }
        return keyLogs;
    }

    private static void saveElapsedTime(Connection connection, int gameId, long elapsedTime) {
        String insertElapsedTimeSQL = "UPDATE games SET elapsed_time = ? WHERE game_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(insertElapsedTimeSQL)) {
            stmt.setDouble(1, elapsedTime / 1000.0); // Convert milliseconds to seconds
            stmt.setInt(2, gameId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error saving elapsed time: " + e.getMessage());
        }
    }
}