package wordle.database.records;

import java.sql.Timestamp;

public class KeyLog {

    private final String inputKey;
    private final Timestamp timestamp;

    public KeyLog(String inputKey, Timestamp timestamp) {
        this.inputKey = inputKey;
        this.timestamp = timestamp;
    }

    public String getInputKey() {
        return inputKey;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return inputKey + " : " + timestamp;
    }
}
