/**
 * LetterStat.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.database.records;

public class LetterStat {

    private final String letter;
    private final int timesUsed;

    public LetterStat(String letter, int timesUsed) {
        this.letter = letter;
        this.timesUsed = timesUsed;
    }

    public String getLetter() {
        return letter;
    }

    public int getTimesUsed() {
        return timesUsed;
    }

    @Override
    public String toString() {
        return letter + " : " + timesUsed;
    }
}
