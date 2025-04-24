/**
 * BasicUserStats.java
 *
 * @author Michael Wood
 * Created: 4/15/2025
 */
package wordle.database.records;

public class BasicUserStats {
    
    private final int totalGames;
    private final int totalGuesses;
    private final double averageGuesses;
    private final double percentGamesWon;
    private final int currentStreak;
    private final int bestStreak;

    public BasicUserStats(int totalGuesses, double averageGuesses, int totalGames, double percentGamesWon, int currentStreak, int bestStreak) {
        this.totalGames = totalGames;
        this.averageGuesses = averageGuesses;
        this.totalGuesses = totalGuesses;
        this.percentGamesWon = percentGamesWon;
        this.currentStreak = currentStreak;
        this.bestStreak = bestStreak;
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

    public int getCurrentStreak() {
        return currentStreak;
    }

    public int getBestStreak() {
        return bestStreak;
    }
}
