/**
 * GuessStat.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.database.records;

public class GuessStat {

    private final String guess;
    private final int timesUsed;
    private final double averagePosition;

    public GuessStat(String guess, int timesUsed, double averagePosition) {
        this.guess = guess;
        this.timesUsed = timesUsed;
        this.averagePosition = averagePosition;
    }

    public String getGuess() {
        return guess;
    }

    public int getTimesUsed() {
        return timesUsed;
    }

    public double getAveragePosition() {
        return averagePosition;
    }

    @Override
    public String toString() {
        return guess + " : " + timesUsed + " : " + averagePosition;
    }
}
