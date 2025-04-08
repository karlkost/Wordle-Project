/**
 * UserStat.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.database.records;

public class UserStat {

    private final String username;
    private final int totalGamesPlayed;
    private final int totalGuessesMade;
    private final int totalWins;

    public UserStat(String username, int totalGamesPlayed, int totalGuessesMade, int totalWins) {
        this.username = username;
        this.totalGamesPlayed = totalGamesPlayed;
        this.totalGuessesMade = totalGuessesMade;
        this.totalWins = totalWins;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalGamesPlayed() {
        return totalGamesPlayed;
    }

    public int getTotalGuessesMade() {
        return totalGuessesMade;
    }

    public int getTotalWins() {
        return totalWins;
    }

    @Override
    public String toString() {
        return username + " : " + totalGamesPlayed + " : " + totalWins + " : " + totalGuessesMade;
    }
}
