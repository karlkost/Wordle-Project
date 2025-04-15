/**
 * BasicUserStats.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.database.records;

public class BasicUserStats {
    // TODO STREAK
    private final int totalGames;
    private final int totalGuesses;
    private final double averageGuesses;
    private final double percentGamesWon;

    public BasicUserStats(int totalGames, double averageGuesses, int totalGuesses, double percentGamesWon) {
        this.totalGames = totalGames;
        this.averageGuesses = averageGuesses;
        this.totalGuesses = totalGuesses;
        this.percentGamesWon = percentGamesWon;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public int getTotalGuesses() {
        return totalGuesses;
    }

    public double getAverageGuesses() {
        return averageGuesses;
    }

    public double getPercentGamesWon() {
        return percentGamesWon;
    }
}
