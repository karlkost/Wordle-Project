/**
 * WordStat.java
 *
 * @author Michael Wood
 * Created: 4/7/2025
 */
package wordle.database.records;

public class WordStat {

    private final String word;
    private final int timesPlayed;

    public WordStat(String word, int timesPlayed) {
        this.word = word;
        this.timesPlayed = timesPlayed;
    }

    public String getWord() {
        return word;
    }

    public int getTimesPlayed() {
        return timesPlayed;
    }

    @Override
    public String toString() {
        return word + " : " + timesPlayed;
    }
}
