/**
 * UserStats.java
 *
 * @author Michael Wood
 * Created: 4/14/2025
 */
package wordle.database.records;

import java.util.List;

public class UserStats {
    private final List<WordStat> words;
    private final List<LetterStat> letters;
    private final List<GuessStat> guesses;
    private final List<GameStat> games;

    public UserStats(List<WordStat> words, List<LetterStat> letters, List<GuessStat> guesses, List<GameStat> games) {
        this.words = words;
        this.letters = letters;
        this.guesses = guesses;
        this.games = games;
    }

    public List<WordStat> getWords() {
        return words;
    }

    public List<LetterStat> getLetters() {
        return letters;
    }

    public List<GuessStat> getGuesses() {
        return guesses;
    }

    public List<GameStat> getGames() {
        return games;
    }
}
