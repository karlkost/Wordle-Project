/**
 * AdminStats.java
 *
 * @author Michael Wood
 * Created: 4/8/2025
 */
package wordle.database;

import java.util.List;

public class AdminStats {
    private final List<WordStat> words;
    private final List<LetterStat> letters;
    private final List<GuessStat> guesses;
    private final List<UserStat> users;

    public AdminStats(List<WordStat> words, List<LetterStat> letters, List<GuessStat> guesses, List<UserStat> users) {
        this.words = words;
        this.letters = letters;
        this.guesses = guesses;
        this.users = users;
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

    public List<UserStat> getUsers() {
        return users;
    }
}
