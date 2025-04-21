/**
 * AdminStats.java
 *
 * @author Michael Wood
 * Created: 4/8/2025
 */
package wordle.database.records;

import java.util.List;

public class AdminStats extends UserStats {

    private final List<UserStat> users;

    public AdminStats(List<WordStat> words, List<LetterStat> letters, List<GuessStat> guesses, List<GameStat> games, List<UserStat> users) {
        super(words, letters, guesses, games);
        this.users = users;
    }

    public List<UserStat> getUsers() {
        return users;
    }
}
