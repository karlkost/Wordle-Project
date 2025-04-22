/**
 * GameStat.java
 *
 * @author Michael Wood
 * Created: 4/8/2025
 */
package wordle.database.records;

import java.sql.Timestamp;
import java.util.List;

public class GameStat {

    private final int gameId;
    private final String username;
    private final String word;
    private final String gameMode;
    private final int wordLength;
    private final int maxGuesses;
    private final Boolean gameWon;
    private final Timestamp gameDate;
    private final List<GameGuessStat> guesses;

    public GameStat(int gameId, String username, String word, String gameMode, int wordLength, int maxGuesses, Boolean gameWon, Timestamp gameDate, List<GameGuessStat> guesses) {
        this.gameId = gameId;
        this.username = username;
        this.word = word;
        this.gameMode = gameMode;
        this.wordLength = wordLength;
        this.maxGuesses = maxGuesses;
        this.gameWon = gameWon;
        this.gameDate = gameDate;
        this.guesses = guesses;
    }

    public int getGameId() {
        return gameId;
    }

    public String getUsername() {
        return username;
    }

    public String getWord() {
        return word;
    }

    public String getGameMode() {
        return gameMode;
    }

    public int getWordLength() {
        return wordLength;
    }

    public int getMaxGuesses() {
        return maxGuesses;
    }

    public Boolean getGameWon() {
        return gameWon;
    }

    public Timestamp getGameDate() {
        return gameDate;
    }

    public List<GameGuessStat> getGuesses() {
        return guesses;
    }

    @Override
    public String toString() {
        return username + " : " + word + " : " + gameMode + " : " + wordLength + " : " + maxGuesses + " : " + gameWon + " : " + gameDate;
    }
}
