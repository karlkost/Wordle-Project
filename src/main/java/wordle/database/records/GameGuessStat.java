/**
 * GameGuessStat.java
 *
 * @author Michael Wood
 * Created: 4/8/2025
 */
package wordle.database.records;

import java.sql.Timestamp;

public class GameGuessStat {

    private final String guess;
    private final int guessPosition;
    private final Timestamp timestamp;

    public GameGuessStat(String guess, int guessPosition, Timestamp timestamp) {
        this.guess = guess;
        this.guessPosition = guessPosition;
        this.timestamp = timestamp;
    }

    public String getGuess() {
        return guess;
    }

    public int getGuessPosition() {
        return guessPosition;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Guess: " + guess + " (Position: " + guessPosition + ", Time: " + timestamp + ")";
    }
}
